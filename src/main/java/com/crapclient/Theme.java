package com.crapclient;

import java.awt.Color;

/**
 * Central visual theme shared by the ClickGUI and all HUD elements, so a single
 * accent (and one animated rainbow) recolors the whole client consistently.
 */
public final class Theme {

    private Theme() {}

    public static final int BACKGROUND = 0xE0121218;
    public static final int PANEL = 0xF01A1A22;
    public static final int ROW = 0xC0202029;
    public static final int ROW_HOVER = 0xD02A2A36;
    public static final int TEXT = 0xFFE8E8EE;
    public static final int TEXT_DIM = 0xFF8C8C99;

    private static int accent = 0xFF8A6CFF; // violet
    private static boolean rainbowAccent = false;

    /** Current accent. When the rainbow theme is on this is computed live, so it animates per frame. */
    public static int getAccent() {
        return rainbowAccent ? rainbow(0) : accent;
    }

    /** Accent with a per-element offset, so rainbow mode forms a flowing gradient. */
    public static int getAccent(long offsetMs) {
        return rainbowAccent ? rainbow(offsetMs) : accent;
    }

    public static void setAccent(int argb) {
        accent = argb;
        rainbowAccent = false;
    }

    public static void setRainbowAccent() {
        rainbowAccent = true;
    }

    public static int rainbow(long offsetMs, float saturation, float brightness) {
        float hue = ((System.currentTimeMillis() + offsetMs) % 4000L) / 4000.0f;
        return 0xFF000000 | (Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF);
    }

    public static int rainbow(long offsetMs) {
        return rainbow(offsetMs, 0.55f, 1.0f);
    }

    /** Linear blend between two ARGB colors; t in [0,1]. */
    public static int lerpColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int na = (int) (aa + (ba - aa) * t);
        int nr = (int) (ar + (br - ar) * t);
        int ng = (int) (ag + (bg - ag) * t);
        int nb = (int) (ab + (bb - ab) * t);
        return (na << 24) | (nr << 16) | (ng << 8) | nb;
    }

    /** Apply an alpha (0..255) to an existing color's RGB. */
    public static int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF);
    }

    /** Multiply a color's existing alpha by {@code factor} (0..1), for fades. */
    public static int fade(int argb, float factor) {
        int a = (int) (((argb >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, factor)));
        return withAlpha(argb, a);
    }
}
