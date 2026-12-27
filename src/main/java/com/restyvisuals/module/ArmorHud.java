package com.restyvisuals.module;

import com.restyvisuals.gui.Ui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ArmorHud extends Module {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    ArmorHud() {
        super("Armor HUD", "Прочность брони", Category.HUD);
        x = 6;
        y = 30;
    }

    @Override
    public boolean isMovable() { return true; }

    @Override
    public void onRenderHud(DrawContext context, MinecraftClient mc, boolean preview) {
        width = 4 * 30 + 6;
        height = 32;
        boolean any = false;
        for (EquipmentSlot slot : SLOTS) any |= !mc.player.getEquippedStack(slot).isEmpty();
        if (!any && !preview) return;
        Ui.card(context, x, y, width, height);
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = mc.player.getEquippedStack(SLOTS[i]);
            if (stack.isEmpty() && preview) stack = new ItemStack(Items.DIAMOND_CHESTPLATE);
            if (stack.isEmpty()) continue;
            int left = x + 3 + i * 30;
            context.drawItem(stack, left + 7, y + 3);
            int max = stack.getMaxDamage();
            int percent = max > 0 ? Math.round((max - stack.getDamage()) * 100f / max) : 100;
            String text = percent + "%";
            context.drawText(mc.textRenderer, text, left + 15 - mc.textRenderer.getWidth(text) / 2, y + 21,
                    percent > 25 ? Ui.WHITE : 0xFFFF5F50, true);
        }
    }
}
