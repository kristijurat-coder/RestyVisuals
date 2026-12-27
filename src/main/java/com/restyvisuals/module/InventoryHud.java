package com.restyvisuals.module;

import com.restyvisuals.gui.Ui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class InventoryHud extends Module {
    private final Bool slots = add(new Bool("Подложка слотов", true));

    InventoryHud() {
        super("Inventory HUD", "Инвентарь на экране", Category.HUD);
        x = 6;
        y = 66;
    }

    @Override
    public boolean isMovable() { return true; }

    @Override
    public void onRenderHud(DrawContext context, MinecraftClient mc, boolean preview) {
        width = 9 * 19 + 7;
        height = 3 * 19 + 7;
        Ui.card(context, x, y, width, height);
        for (int i = 0; i < 27; i++) {
            int left = x + 4 + i % 9 * 19;
            int top = y + 4 + i / 9 * 19;
            if (slots.value) Ui.round(context, left, top, 18, 18, 3, Ui.CARD2);
            ItemStack stack = mc.player.getInventory().getStack(9 + i);
            if (stack.isEmpty()) continue;
            context.drawItem(stack, left + 1, top + 1);
            context.drawStackOverlay(mc.textRenderer, stack, left + 1, top + 1);
        }
    }
}
