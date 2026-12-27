package com.restyvisuals.module;

import net.minecraft.client.MinecraftClient;

public class Sprint extends Module {
    Sprint() {
        super("Sprint", "Автоматический бег", Category.UTILITIES);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.currentScreen == null && mc.player.input.hasForwardMovement() && !mc.player.isSneaking()
                && !mc.player.horizontalCollision && !mc.player.isUsingItem()) {
            mc.player.setSprinting(true);
        }
    }
}
