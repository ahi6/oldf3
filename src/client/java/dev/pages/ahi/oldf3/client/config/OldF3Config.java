package dev.pages.ahi.oldf3.client.config;

import eu.midnightdust.lib.config.MidnightConfig;

public final class OldF3Config extends MidnightConfig {
    private static final int DEFAULT_BACKGROUND_RGB = 0x505050;
    private static final int DEFAULT_TEXT_RGB = 0xE0E0E0;

    @Entry(min = 0, max = 8, isSlider = true)
    public static int margin = 2;

    @Entry(min = 0.25, max = 4.0, isSlider = true)
    public static float textSize = 1.0f;

    @Entry(width = 7, min = 7, isColor = true)
    public static String backgroundColor = "#505050";

    @Entry(min = 0, max = 255, isSlider = true)
    public static int backgroundOpacity = 0x90;

    @Entry(width = 7, min = 7, isColor = true)
    public static String textColor = "#E0E0E0";

    @Entry
    public static boolean dropShadow = false;

    public static int backgroundColorArgb() {
        int alpha = Math.clamp(backgroundOpacity, 0, 255);
        return (alpha << 24) | parseRgb(backgroundColor, DEFAULT_BACKGROUND_RGB);
    }

    public static int textColorArgb() {
        return 0xFF000000 | parseRgb(textColor, DEFAULT_TEXT_RGB);
    }

    private static int parseRgb(String hex, int fallback) {
        if (hex == null) {
            return fallback;
        }
        String trimmed = hex.startsWith("#") ? hex.substring(1) : hex;
        if (trimmed.length() != 6) {
            return fallback;
        }
        try {
            return Integer.parseInt(trimmed, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
