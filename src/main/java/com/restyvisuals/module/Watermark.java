package com.restyvisuals.module;

import com.restyvisuals.gui.Ui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class Watermark extends Module {
    Watermark() {
        super("Watermark", "Название клиента, FPS и пинг", Category.HUD);
        x = 6;
        y = 6;
        setEnabled(true);
    }

    @Override
    public boolean isMovable() { return true; }

    @Override
    public void onRenderHud(DrawContext context, MinecraftClient mc, boolean preview) {
        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = Math.max(0, entry.getLatency());
        }
        String title = "RestyVisuals";
        String info = "  " + mc.getCurrentFps() + " FPS  " + ping + " ms";
        int titleWidth = mc.textRenderer.getWidth(title);
        width = titleWidth + mc.textRenderer.getWidth(info) + 12;
        height = 18;
        Ui.card(context, x, y, width, height);
        context.drawText(mc.textRenderer, title, x + 6, y + 5, Ui.ORANGE, true);
        context.drawText(mc.textRenderer, info, x + 6 + titleWidth, y + 5, Ui.WHITE, true);
    }
}
