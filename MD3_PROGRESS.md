# ExteraMD3 — Progress

Last updated: 2026-12-17

## Goal

ExteraMD3 = exteraGram 13.2.2 source, rebranded and re-themed to Material Design 3
Expressive with **no Liquid Glass**, package `org.exteramd3.kataqiwi`, label `ExteraMD3`.

## Environment facts (verified in this session)

| Item | Value |
| --- | --- |
| Host | Android 16 userspace, aarch64, 7.5 GB RAM, 45 GB free |
| JDK | 17.0.21 (`/usr/lib/jvm/java-17-openjdk-arm64`) |
| Android SDK | platforms 34/35, build-tools 34/35 (project wants 37 / 36.0.0) |
| NDK | **not installed, and no aarch64 host NDK exists** (Google NDK ships linux-x86_64 hosts only) |
| Gradle | wrapper bumped 9.4.1; runs here after JDK truststore fix (below) |
| Git submodules (td, tgcalls, ffmpeg, media, jlatexmath, …) | **not checked out** |
| Telegram API_ID / APP_HASH | none in `API_KEYS` |

Gradle on this host needed a truststore: Debian's JDK package shipped an empty
`lib/security/cacerts`. Fixed locally by importing the 120 certs from
`/etc/ssl/certs/ca-certificates.crt` into `/etc/ssl/certs/java/cacerts` and running
Gradle with `JAVA_OPTS="-Djavax.net.ssl.trustStore=/etc/ssl/certs/java/cacerts
-Djavax.net.ssl.trustStorePassword=changeit"`.

NDK workaround (aarch64 host, verified): NDK 29 ships only an x86_64 host
toolchain. Instead of emulating it, the NDK `bin/` compiler shims are replaced with
wrappers around the **native aarch64 LLVM 20** (`clang-20`, `lld-20`,
`libc++-20-dev` from Ubuntu noble):

- `bin/clang`, `bin/clang++` → `/usr/lib/llvm-20/bin/*` with
  `-resource-dir=$NDK/toolchains/llvm/prebuilt/linux-x86_64/lib/clang/21
  -rtlib=compiler-rt`.
- `bin/llvm-ar/ranlib/strip/objcopy/nm/...` and `bin/ld.lld` → native LLVM 20 tools.
- Upstream clang with `--target=aarch64-linux-android23 --sysroot=…/sysroot`
  picks up the NDK libc++ headers (`sysroot/usr/include/c++/v1`) and links
  LTO bitcode (`-flto=full`) with native `lld-20`; verified by building and linking
  `breakpad_getcontext.S` and a C++20 hello, and by the JNI ninja build.
- `qemu-x86_64-static` remains only for `cmake`/`ninja` wrappers; the compiler
  itself no longer runs under emulation (qemu-user cannot fork+exec a nested
  x86_64 child under proot → `Illegal instruction` on clang `.S` stages).

Earlier blocked state (kept for history): submodules and NDK were missing; both are
now in place, so the JNI build runs on this host.

## Done (verified in tree)

- [x] Identity: `APP_PACKAGE=org.exteramd3.kataqiwi` (`gradle.properties`), display name
      `ExteraMD3` (`values/extera.xml`, `values-ru/extera.xml`, README, CI names),
      APK output `ExteraMD3.apk` for lite/arm64/release (`TMessagesProj/build.gradle`).
- [x] `M3 Light` / `M3 Dark` `.attheme` assets (prior commit) + new `M3 AMOLED`
      (`assets/m3_amoled.attheme`, all 801 keys, black/raised-black surfaces) registered
      in `Theme.java` and added to the dark-name detection list.
- [x] Liquid Glass neutralised globally: `GlassEngine.checkGlassSettings()` forces
      `isBlurEnabled=false` and `isLiquidGlassEnabled=false` (every drawable falls back
      to the opaque static source); `LiteMode.preprocessFlag()` masks
      `FLAG_LIQUID_GLASS | FLAG_CHAT_BLUR`; the two settings rows and their device
      sanity-count logic were removed from `LiteModeSettingsActivity`.
- [x] Central MD3 design system `com.exteragram.messenger.md3.Md3Design`: color roles
      (light/dark + Material You dynamic roles via `MonetUtils`), type scale, shape scale,
      elevation levels, card/button/search-bar/navigation-bar drawable helpers,
      `blurAllowed()`/`glassAllowed()` hardwired to false.
- [x] `Md3Design` wired into exteraGram settings: `BasePreferencesActivity` content
      background, header fade and `updateColors()` now use opaque MD3 surface roles
      instead of `windowBackgroundGray` + glass fade drawable.
- [x] `org.gradle.jvmargs` lowered from `-Xmx8192M` to `-Xmx3g` so the daemon fits
      this device (and ordinary CI runners).

- [x] MD3 surfaces switched on permanently (the pre-existing exteraGram MD3 render paths are
      now the only paths; the toggles were removed from Appearance):
      `ChatHeaderUiHelper.isMaterial3ChatHeaderStyle()`, `MainTabsUiHelper.isMaterial3NavigationBar()`,
      `FabUiHelper.isMaterial3Fab()`, `ProfileUiHelper.isMaterial3Style()` all return `true`.
      `ActionBar`/`FeedActivity` now read the same predicate instead of the raw preference, so
      header metrics stay consistent.
- [x] MD3 FAB: `FragmentFloatingButton` main button paints `Md3Design.primaryContainer()` with
      `onPrimaryContainer` icon/progress, pressed state = 12% content blend, shape from
      `FabUiHelper.getFabCornerRadiusDp()` (56 dp, 16 dp corner). `LoginActivity` FAB matches.
- [x] Appearance screen: removed the now-forced MD3 toggles (chat header, nav bar, FAB, profile
      actions) and the whole dead "Blur options" section (glass outline, glass message menu,
      header blur) since glass/blur can no longer be enabled.

## Not done / next

- [ ] Screen-by-screen MD3 polish (chat list top bar, composer, settings rows) — additive,
      each screen its own patch; see queue below.
- [ ] Wire `Md3Design` into `DialogsActivity` toolbar and `ChatActivity` composer. Profile
      actions already render through the forced MD3 `ProfileActionsView` path.
- [ ] Build verification on x86_64 (GitHub Actions workflow `.github/workflows/build-m3.yml`
      already updated to `ExteraMD3`; needs repo secrets `APP_ID`, `APP_HASH`, `MAPS_V2_API`).

## UI work queue (low risk first)

1. `DialogsActivity` — toolbar surface, folder tabs underline (FAB done, folder tabs via forced MD3 nav bar).
2. `ChatActivity` — composer pill + send FAB, reply panel, emoji panel background.
3. Settings fragments using the classic Telegram cell stack — row cards.
4. ~~`ProfileActivity` — MD3 profile buttons~~ (done: `ProfileUiHelper.isMaterial3Style()` forced on).
5. `ActionBar` popup menus — MD3 menu surface (menu color already comes from MD3 attheme keys; corner radius still legacy nine-patch).

## Local aarch64 build result (2026-12-18)

- **APK built and signed**: `TMessagesProj/build/outputs/apk/liteArm64/release/ExteraMD3.apk`
  (72.9 MB), copied to `/root/ExteraMD3.apk` and `/sdcard/Download/ExteraMD3.apk`.
- Package `org.exteramd3.kataqiwi`, versionName `13.2.2`, label `ExteraMD3`, native `arm64-v8a`.
- Signer: new key `config/exteraGram.jks`, alias `extera`,
  SHA-256 `D6:C8:CE:49:B5:3B:5D:D7:6F:12:10:D5:9F:93:0B:60:6A:4D:FF:21:EB:13:B0:59:1E:28:29:6A:E5:DE:AD:33`
  (credentials live in `API_KEYS`, not `local.properties`; old keystore backed up as `*.orig`/`*.bak`).
- Build host is proot aarch64: aapt2 runs via qemu-x86_64 wrapper
  (`android.aapt2FromMavenOverride=/root/tools/aapt2/aapt2`), and AGP's 10-min aapt2
  `link` timeout was raised to 60 min in the cached `builder-9.1.1.jar` (backup `*.orig`;
  requires `--offline` unless the jar is re-patched). Resource link alone takes ~15–25 min.
- **R8 (minify) was disabled** for release in `TMessagesProj/build.gradle` (`minifyEnabled false`,
  `shrinkResources false`): full-mode R8 thrashed GC for 3 h at 3.2 GB heap on this device and never
  finished. D8-only dexing completes in ~25 min; APK is larger but fully functional.
- Heavy tasks must run sequentially with `--max-workers=1`; KSP needs >2.2 GB heap (used 3.2 GB).
- Build command used:
  `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64 ./gradlew --no-daemon -Dorg.gradle.jvmargs="-Xmx3200m -XX:+UseSerialGC" --max-workers=1 :TMessagesProj:assembleLiteArm64Release`

## Build recipe (x86_64)

```bash
git clone --recursive <this-repo> exteraGram-m3 && cd exteraGram-m3
# API_KEYS with APP_ID/APP_HASH/MAPS_V2_API + keystore (see README)
./gradlew :TMessagesProj:assembleLiteArm64Release
# APK: TMessagesProj/build/outputs/apk/lite/arm64/release/ExteraMD3.apk
```
