package com.crapclient.Visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;

/**
 * 2D drawing helpers for HUD and GUI. Every call leaves the GL color at white:
 * Gui.drawRect leaves its own color bound, which otherwise tints whatever the
 * game draws next (hotbar, chat).
 */
public final class Render2D {

    private Render2D() {}

    public static void rect(int left, int top, int right, int bottom, int argb) {
        if ((argb >>> 24) == 0) return;
        Gui.drawRect(left, top, right, bottom, argb);
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    public static void rect(float left, float top, float right, float bottom, int argb) {
        rect(Math.round(left), Math.round(top), Math.round(right), Math.round(bottom), argb);
    }

    public static void outline(int left, int top, int right, int bottom, int argb) {
        rect(left, top, right, top + 1, argb);
        rect(left, bottom - 1, right, bottom, argb);
        rect(left, top + 1, left + 1, bottom - 1, argb);
        rect(right - 1, top + 1, right, bottom - 1, argb);
    }

    /** Text with shadow. Colors with alpha under ~4% are skipped (FontRenderer would treat them as opaque). */
    public static void text(String s, float x, float y, int argb) {
        if (((argb >>> 24) & 0xFF) < 10) return;
        FontRenderer fr = Minecraft.getMinecraft().fontRendererObj;
        GlStateManager.enableBlend();
        fr.drawStringWithShadow(s, x, y, argb);
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    public static int width(String s) {
        return Minecraft.getMinecraft().fontRendererObj.getStringWidth(s);
    }

    /** Frame-rate independent exponential approach of {@code current} toward {@code target}. */
    public static float approach(float current, float target, float speed, float deltaSeconds) {
        float t = 1f - (float) Math.exp(-speed * deltaSeconds);
        float next = current + (target - current) * t;
        return Math.abs(next - target) < 0.002f ? target : next;
    }
}
