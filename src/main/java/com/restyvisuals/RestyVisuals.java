package com.restyvisuals;

import com.restyvisuals.gui.ClickGui;
import com.restyvisuals.module.Module;
import com.restyvisuals.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class RestyVisuals implements ClientModInitializer {
    public static final String ID = "restyvisuals";
    private KeyBinding openGui;

    @Override
    public void onInitializeClient() {
        ModuleManager modules = ModuleManager.get();
        Config.load();

        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.restyvisuals.open_gui",
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.create(Identifier.of(ID, "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                client.setScreen(new ClickGui());
            }
            for (Module m : modules.all()) {
                boolean down = m.key > 0 && client.currentScreen == null
                        && InputUtil.isKeyPressed(client.getWindow(), m.key);
                if (down && !m.keyWasDown) m.toggle();
                m.keyWasDown = down;
                if (m.isEnabled() && client.player != null) m.onTick(client);
            }
        });

        HudElementRegistry.addLast(Identifier.of(ID, "hud"), (context, tickCounter) -> renderHud(context));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (context, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (modules.crosshair.isEnabled() && mc.options.getPerspective().isFirstPerson()) {
                modules.crosshair.draw(context, mc);
            } else {
                original.render(context, tickCounter);
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());
    }

    private void renderHud(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        for (Module m : ModuleManager.get().all()) {
            if (m.isEnabled()) m.onRenderHud(context, mc, false);
        }
    }
}
