package dev.nova.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/** Tiny 2D helper built only on DrawContext.fill so it works without custom shaders. */
public final class Render {
    /** Multiplied into every colour drawn (used for fade-in). */
    public static float globalAlpha = 1f;

    public static int alpha(int argb, float mul) {
        int a = (int) (((argb >>> 24) & 255) * mul * globalAlpha);
        a = Math.max(0, Math.min(255, a));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    public static int argb(int rgb, float a) {
        int v = (int) (Math.max(0f, Math.min(1f, a)) * 255f);
        return (v << 24) | (rgb & 0xFFFFFF);
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 255, ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24) & 255, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    public static void rounded(DrawContext c, int x, int y, int w, int h, int r, int color) {
        color = alpha(color, 1f);
        if (((color >>> 24) & 255) == 0) return;
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) { c.fill(x, y, x + w, y + h, color); return; }
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * (double) r - dy * dy));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void text(DrawContext c, String s, int x, int y, int color) {
        int col = alpha(color, 1f);
        if (((col >>> 24) & 255) < 8) return; // tiny alpha is treated as opaque by the font renderer
        c.drawText(MinecraftClient.getInstance().textRenderer, s, x, y, col, false);
    }

    public static void textScaled(DrawContext c, String s, int x, int y, float scale, int color) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate((float) x, (float) y, 0f);
        m.scale(scale, scale, 1f);
        text(c, s, 0, 0, color);
        m.pop();
    }

    public static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(s); }

    public static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private Render() {}
}
