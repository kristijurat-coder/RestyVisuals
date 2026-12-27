package com.restyvisuals.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Zoom extends Module {
    private final Key button = add(new Key("Кнопка зума", GLFW.GLFW_KEY_C));
    private final Num strength = add(new Num("Увеличение", 3, 1.5, 10, 0.5));
    private float current = 1;
    private long last = System.nanoTime();

    Zoom() {
        super("Zoom", "Плавное приближение", Category.UTILITIES);
    }

    /** Called from the FOV mixin every frame. */
    public float apply(float fov) {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean held = isEnabled() && mc.currentScreen == null && button.code > 0
                && InputUtil.isKeyPressed(mc.getWindow(), button.code);
        long now = System.nanoTime();
        float step = Math.min(1f, (now - last) / 80_000_000f);
        last = now;
        current += ((held ? (float) strength.value : 1f) - current) * step;
        return fov / Math.max(1f, current);
    }
}
