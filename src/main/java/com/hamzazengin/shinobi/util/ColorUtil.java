package com.hamzazengin.shinobi.util;

/**
 * Minimal clean-room ARGB color packing utility for rendering tint values.
 */
public final class ColorUtil {

    private ColorUtil() {}

    /**
     * Packs normalized {@code [0.0F, 1.0F]} alpha, red, green, and blue channels into a 32-bit {@code 0xAARRGGBB} integer.
     */
    public static int argb(float alpha, float red, float green, float blue) {
        int a = toByteChannel(alpha);
        int r = toByteChannel(red);
        int g = toByteChannel(green);
        int b = toByteChannel(blue);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int toByteChannel(float value) {
        if (Float.isNaN(value) || value <= 0.0F) {
            return 0;
        }
        if (value >= 1.0F) {
            return 255;
        }
        return Math.round(value * 255.0F);
    }
}
