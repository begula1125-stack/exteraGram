package com.exteragram.messenger.md3;

import android.graphics.drawable.Drawable;
import android.os.Build;

import androidx.annotation.ColorInt;
import androidx.core.graphics.ColorUtils;

import com.exteragram.messenger.utils.ui.MonetUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

/**
 * Central Material Design 3 design system for ExteraMD3.
 *
 * <p>Every surface in the app that is touched by the MD3 rework pulls its colors, corner
 * radii, type sizes and elevation from here, so a single edit re-themes the whole product.
 * The palette follows the active Theme accent; on Android 12+ and with a Monet theme the
 * roles resolve to the system palette (Material You dynamic color).
 *
 * <p>There is intentionally no blur, no translucency and no glass anywhere in this class:
 * ExteraMD3 is an opaque MD3 surface client.
 */
public final class Md3Design {

    private Md3Design() {
    }

    /* ---------------------------------------------------------------- shapes */

    /** MD3 shape scale, in dp. */
    public static final float SHAPE_EXTRA_SMALL = 4f;
    public static final float SHAPE_SMALL = 8f;
    public static final float SHAPE_MEDIUM = 12f;
    public static final float SHAPE_LARGE = 16f;
    public static final float SHAPE_EXTRA_LARGE = 28f;
    /** Full pill / FAB radius. */
    public static final float SHAPE_FULL = 999f;

    /* ------------------------------------------------------------ elevation */

    /** MD3 elevation levels, in dp. Only tonal surface tint changes are used, no shadows. */
    public static final float ELEVATION_0 = 0f;
    public static final float ELEVATION_1 = 1f;
    public static final float ELEVATION_2 = 3f;
    public static final float ELEVATION_3 = 6f;
    public static final float ELEVATION_4 = 8f;
    public static final float ELEVATION_5 = 12f;

    /* ------------------------------------------------------------ typography */

    public static float typeDisplayLarge() { return 57f; }
    public static float typeDisplayMedium() { return 45f; }
    public static float typeDisplaySmall() { return 36f; }
    public static float typeHeadlineLarge() { return 32f; }
    public static float typeHeadlineMedium() { return 28f; }
    public static float typeHeadlineSmall() { return 24f; }
    public static float typeTitleLarge() { return 22f; }
    public static float typeTitleMedium() { return 16f; }
    public static float typeTitleSmall() { return 14f; }
    public static float typeBodyLarge() { return 16f; }
    public static float typeBodyMedium() { return 14f; }
    public static float typeBodySmall() { return 12f; }
    public static float typeLabelLarge() { return 14f; }
    public static float typeLabelMedium() { return 12f; }
    public static float typeLabelSmall() { return 11f; }

    /* --------------------------------------------------------- color roles */

    public static boolean isDark() {
        return Theme.isCurrentThemeDark();
    }

    public static boolean isDynamicColor() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return false;
        }
        final Theme.ThemeInfo theme = Theme.getActiveTheme();
        return theme != null && (theme.name.startsWith("Monet") || theme.name.startsWith("System"));
    }

    @ColorInt
    private static int monet(String light, String dark) {
        return MonetUtils.getColor(isDark() ? dark : light);
    }

    /** Primary role, used for the FAB, filled buttons and active controls. */
    @ColorInt
    public static int primary() {
        if (isDynamicColor()) {
            return monet("a1_600", "a1_200");
        }
        return 0xFF88511E;
    }

    @ColorInt
    public static int onPrimary() {
        if (isDynamicColor()) {
            return monet("a1_100", "a1_900");
        }
        return 0xFFFFFFFF;
    }

    /** Primary container, used for tonal buttons and selected chips. */
    @ColorInt
    public static int primaryContainer() {
        if (isDynamicColor()) {
            return monet("a1_100", "a1_800");
        }
        return isDark() ? 0xFF4D2600 : 0xFFFFDCC3;
    }

    @ColorInt
    public static int onPrimaryContainer() {
        if (isDynamicColor()) {
            return monet("a1_900", "a1_100");
        }
        return isDark() ? 0xFFFFDCC3 : 0xFF2E1500;
    }

    @ColorInt
    public static int secondaryContainer() {
        if (isDynamicColor()) {
            return MonetUtils.getSecondaryContainerColor(isDark());
        }
        return isDark() ? 0xFF3A2E25 : 0xFFFEEEE4;
    }

    @ColorInt
    public static int onSecondaryContainer() {
        if (isDynamicColor()) {
            return MonetUtils.getOnSecondaryContainerColor(isDark());
        }
        return isDark() ? 0xFFFFDCC3 : 0xFF221A14;
    }

    /** Base background. */
    @ColorInt
    public static int surface() {
        if (isDynamicColor()) {
            return monet("n1_10", "n1_900");
        }
        final Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (theme != null && "M3 AMOLED".equals(theme.name)) {
            return 0xFF000000;
        }
        return isDark() ? 0xFF221A14 : 0xFFFFFBFF;
    }

    /** Surface container: cards, sheets, menus (elevation 1-2). */
    @ColorInt
    public static int surfaceContainer() {
        if (isDynamicColor()) {
            return monet("n1_50", "n1_800");
        }
        final Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (theme != null && "M3 AMOLED".equals(theme.name)) {
            return 0xFF0D0D0D;
        }
        return isDark() ? 0xFF2E2620 : 0xFFF7F1EC;
    }

    /** Higher surface container: dialogs, focused inputs (elevation 3-4). */
    @ColorInt
    public static int surfaceContainerHigh() {
        if (isDynamicColor()) {
            return monet("n1_50", "n1_800");
        }
        final Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (theme != null && "M3 AMOLED".equals(theme.name)) {
            return 0xFF141414;
        }
        return isDark() ? 0xFF382F28 : 0xFFF1E8E1;
    }

    @ColorInt
    public static int onSurface() {
        if (isDynamicColor()) {
            return monet("n1_900", "n1_100");
        }
        return isDark() ? 0xFFFEEEE4 : 0xFF221A14;
    }

    @ColorInt
    public static int onSurfaceVariant() {
        return isDark() ? 0xFF9B8E86 : 0xFF675C55;
    }

    @ColorInt
    public static int outline() {
        return isDark() ? 0xFF6A5C51 : 0xFF9B8E86;
    }

    @ColorInt
    public static int outlineVariant() {
        return isDark() ? 0x336A5C51 : 0x339B8E86;
    }

    @ColorInt
    public static int error() {
        return isDark() ? 0xFFFFB4AB : 0xFFBA1A1A;
    }

    /* ---------------------------------------------------------- components */

    /** Rounded, fully opaque background for cards and grouped settings. */
    public static Drawable cardBackground() {
        return Theme.createRoundRectDrawable(AndroidUtilities.dp(SHAPE_LARGE), surfaceContainer());
    }

    public static Drawable cardBackground(float radiusDp) {
        return Theme.createRoundRectDrawable(AndroidUtilities.dp(radiusDp), surfaceContainer());
    }

    /** Filled button background (primary role). */
    public static Drawable filledButtonBackground() {
        return Theme.createSimpleSelectorRoundRectDrawable(
                AndroidUtilities.dp(SHAPE_FULL), primary(), withAlpha(primary(), 0x1F));
    }

    /** Tonal button background (secondary container). */
    public static Drawable tonalButtonBackground() {
        return Theme.createSimpleSelectorRoundRectDrawable(
                AndroidUtilities.dp(SHAPE_FULL), secondaryContainer(), withAlpha(onSecondaryContainer(), 0x1F));
    }

    /** Navigation bar / bottom bar surface: opaque, no blur. */
    public static Drawable navigationBarBackground() {
        return Theme.createRoundRectDrawable(0, surfaceContainer());
    }

    /** MD3 search bar surface. */
    public static Drawable searchBarBackground() {
        return Theme.createRoundRectDrawable(
                AndroidUtilities.dp(SHAPE_FULL), surfaceContainerHigh());
    }

    /** MD3 large FAB surface: primary container fill, tonal pressed state. */
    public static Drawable fabBackground(int sizeDp, float radiusDp) {
        return Theme.createSimpleSelectorRoundRectDrawable(
                AndroidUtilities.dp(radiusDp), primaryContainer(), pressed(primaryContainer(), onPrimaryContainer()));
    }

    public static boolean blurAllowed() {
        return false;
    }

    public static boolean glassAllowed() {
        return false;
    }

    /** Standard MD3 pressed state layer: content blended 12% over container. */
    @ColorInt
    public static int pressed(@ColorInt int container, @ColorInt int content) {
        return ColorUtils.blendARGB(container, content, 0.12f);
    }

    @ColorInt
    public static int withAlpha(@ColorInt int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }
}
