package com.restyvisuals.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Uses a hidden client-side night vision effect: the gamma option can no longer go above 100%. */
public class FullBright extends Module {
    FullBright() {
        super("Full Bright", "Яркость в темноте", Category.VISUALS);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        StatusEffectInstance current = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (current == null || (!current.shouldShowIcon() && current.getDuration() < 300)) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200, 0, false, false, false));
        }
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        StatusEffectInstance current = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (current != null && !current.shouldShowIcon()) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }
}
