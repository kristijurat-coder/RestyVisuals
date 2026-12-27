package com.restyvisuals.module;

import com.restyvisuals.gui.Ui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;

public class TargetHud extends Module {
    private float shownHealth;

    TargetHud() {
        super("Target HUD", "Информация о цели под прицелом", Category.HUD);
        x = 150;
        y = 30;
    }

    @Override
    public boolean isMovable() { return true; }

    @Override
    public void onRenderHud(DrawContext context, MinecraftClient mc, boolean preview) {
        width = 130;
        height = 38;
        LivingEntity target = mc.targetedEntity instanceof LivingEntity living && living.isAlive() ? living : null;
        if (target == null && preview) target = mc.player;
        if (target == null) return;
        float max = Math.max(1, target.getMaxHealth());
        float health = Math.max(0, Math.min(target.getHealth(), max));
        shownHealth += (health - shownHealth) * 0.2f;
        Ui.card(context, x, y, width, height);
        int textLeft = x + 6;
        if (target instanceof AbstractClientPlayerEntity player) {
            PlayerSkinDrawer.draw(context, player.getSkin(), x + 5, y + 5, 28);
            textLeft = x + 39;
        }
        int room = x + width - 6 - textLeft;
        context.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(target.getName().getString(), room), textLeft, y + 7, Ui.WHITE, true);
        context.drawText(mc.textRenderer, String.format("%.1f HP", health), textLeft, y + 18, Ui.GRAY, true);
        Ui.round(context, textLeft, y + 29, room, 4, 2, Ui.CARD2);
        Ui.round(context, textLeft, y + 29, Math.round(room * Math.min(1, shownHealth / max)), 4, 2, Ui.ORANGE);
    }
}
