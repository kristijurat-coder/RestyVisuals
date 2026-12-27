package com.restyvisuals.module;

import com.restyvisuals.gui.Ui;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.effect.StatusEffectInstance;

public class PotionsHud extends Module {
    PotionsHud() {
        super("Potions", "Активные эффекты зелий", Category.HUD);
        x = 6;
        y = 136;
    }

    @Override
    public boolean isMovable() { return true; }

    @Override
    public void onRenderHud(DrawContext context, MinecraftClient mc, boolean preview) {
        List<StatusEffectInstance> effects = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            if (e.shouldShowIcon()) effects.add(e);
        }
        width = 130;
        height = 20 + Math.max(effects.size(), preview ? 1 : 0) * 14;
        if (effects.isEmpty() && !preview) return;
        Ui.card(context, x, y, width, height);
        context.drawText(mc.textRenderer, "Зелья", x + 6, y + 6, Ui.ORANGE, true);
        int row = y + 19;
        for (StatusEffectInstance e : effects) {
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, InGameHud.getEffectTexture(e.getEffectType()), x + 6, row, 10, 10);
            String name = e.getEffectType().value().getName().getString();
            if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
            String time = e.isInfinite() ? "∞" : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
            int timeWidth = mc.textRenderer.getWidth(time);
            context.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(name, width - timeWidth - 28), x + 20, row + 1, Ui.WHITE, true);
            context.drawText(mc.textRenderer, time, x + width - 6 - timeWidth, row + 1, Ui.GRAY, true);
            row += 14;
        }
    }
}
