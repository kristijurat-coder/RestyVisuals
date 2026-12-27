package com.restyvisuals.gui;

import com.restyvisuals.Config;
import com.restyvisuals.module.Module;
import com.restyvisuals.module.ModuleManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Drag enabled HUD elements with the mouse. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private Module dragged;
    private int offsetX, offsetY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD"));
        this.parent = parent;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** No blur or darkening, so elements look the way they do in game. */
    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        if (dragged != null) {
            dragged.x = Math.max(0, Math.min(width - dragged.width, mouseX - offsetX));
            dragged.y = Math.max(0, Math.min(height - dragged.height, mouseY - offsetY));
        }
        c.drawCenteredTextWithShadow(textRenderer, "Перетаскивай элементы мышью. Esc - назад", width / 2, height / 2 + 30, Ui.WHITE);
        if (client.player == null) return;
        for (Module m : ModuleManager.get().all()) {
            if (m.isEnabled() && m.isMovable()) m.onRenderHud(c, client, true);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Module m : ModuleManager.get().all()) {
            if (m.isEnabled() && m.isMovable() && click.x() >= m.x && click.x() < m.x + m.width
                    && click.y() >= m.y && click.y() < m.y + m.height) {
                dragged = m;
                offsetX = (int) click.x() - m.x;
                offsetY = (int) click.y() - m.y;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return true;
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }
}
