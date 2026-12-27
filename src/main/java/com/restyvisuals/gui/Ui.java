package com.restyvisuals.gui;

import net.minecraft.client.gui.DrawContext;

public final class Ui {
    public static final int ORANGE = 0xFFFF7A00, AMBER = 0xFFFFB02E, BG = 0xF0121116, CARD = 0xF01E1C24,
            CARD2 = 0xFF2A2732, WHITE = 0xFFF4F2F6, GRAY = 0xFF928D9C;

    /** Rounded rectangle drawn row by row, so it needs no custom shaders. */
    public static void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    public static void card(DrawContext c, int x, int y, int w, int h) {
        round(c, x, y, w, h, 6, BG);
        c.fill(x + 6, y, x + w - 6, y + 1, ORANGE);
    }
}
