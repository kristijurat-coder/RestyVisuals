package com.restyvisuals.module;

import com.restyvisuals.gui.Ui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

public class Crosshair extends Module {
    private final Mode type = add(new Mode("Тип", "Крест", "Круг", "Точка"));
    private final Num size = add(new Num("Размер", 4, 1, 20, 1));
    private final Num thickness = add(new Num("Толщина", 1, 1, 5, 1));
    private final Num gap = add(new Num("Отступ", 2, 0, 15, 1));
    private final Bool outline = add(new Bool("Обводка", true));
    private final Bool targetColor = add(new Bool("Цвет при наводке", true));

    Crosshair() {
        super("Crosshair", "Свой прицел", Category.VISUALS);
    }

    public void draw(DrawContext c, MinecraftClient mc) {
        int cx = c.getScaledWindowWidth() / 2;
        int cy = c.getScaledWindowHeight() / 2;
        int s = (int) size.value, t = (int) thickness.value, g = (int) gap.value;
        int color = targetColor.value && mc.targetedEntity instanceof LivingEntity ? 0xFFFF4040 : Ui.ORANGE;
        int half = t / 2;
        switch (type.value) {
            case "Крест" -> {
                rect(c, cx - half, cy - g - s, t, s, color);
                rect(c, cx - half, cy + g + 1, t, s, color);
                rect(c, cx - g - s, cy - half, s, t, color);
                rect(c, cx + g + 1, cy - half, s, t, color);
            }
            case "Круг" -> {
                int radius = s + g;
                for (int a = 0; a < 360; a += 6) {
                    double rad = Math.toRadians(a);
                    c.fill(cx + (int) Math.round(Math.cos(rad) * radius), cy + (int) Math.round(Math.sin(rad) * radius),
                            cx + (int) Math.round(Math.cos(rad) * radius) + t, cy + (int) Math.round(Math.sin(rad) * radius) + t, color);
                }
            }
            default -> rect(c, cx - s / 2, cy - s / 2, Math.max(1, s), Math.max(1, s), color);
        }
    }

    private void rect(DrawContext c, int x, int y, int w, int h, int color) {
        if (outline.value) c.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xC0000000);
        c.fill(x, y, x + w, y + h, color);
    }
}
