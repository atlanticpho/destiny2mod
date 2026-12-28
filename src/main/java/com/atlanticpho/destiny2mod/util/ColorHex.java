package com.atlanticpho.destiny2mod.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 与 TACZ com.tacz.guns.util.ColorHex 逐字一致。 */
public final class ColorHex {
    private static final Pattern COLOR_HEX = Pattern.compile("^#([0-9A-Fa-f]{6})$");

    public static float[] colorTextToRbgFloatArray(String colorText) {
        int colorHex = ColorHex.colorTextToRbgInt(colorText);
        float r = (float) (colorHex >> 16 & 0xFF) / 255.0f;
        float g = (float) (colorHex >> 8 & 0xFF) / 255.0f;
        float b = (float) (colorHex & 0xFF) / 255.0f;
        return new float[]{r, g, b};
    }

    public static int colorTextToRbgInt(String colorText) {
        Matcher matcher = COLOR_HEX.matcher(colorText);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Expected #RRGGBB: " + colorText);
        }
        return Integer.parseInt(matcher.group(1), 16);
    }
}
