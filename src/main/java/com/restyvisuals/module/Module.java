package com.restyvisuals.module;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class Module {
    public final String name;
    public final String description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public int key;
    public boolean keyWasDown;
    /** Position and last drawn size for movable HUD modules. */
    public int x, y, width, height;
    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public boolean isMovable() {
        return false;
    }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}
    /** preview = true inside the HUD editor, where empty elements show sample content. */
    public void onRenderHud(DrawContext context, MinecraftClient mc, boolean preview) {}

    public abstract static class Setting {
        public final String name;

        protected Setting(String name) {
            this.name = name;
        }

        public abstract String save();
        public abstract void load(String text);
    }

    public static class Bool extends Setting {
        public boolean value;

        public Bool(String name, boolean value) {
            super(name);
            this.value = value;
        }

        public String save() { return Boolean.toString(value); }
        public void load(String text) { value = Boolean.parseBoolean(text); }
    }

    public static class Num extends Setting {
        public double value;
        public final double min, max, step;

        public Num(String name, double value, double min, double max, double step) {
            super(name);
            this.value = value;
            this.min = min;
            this.max = max;
            this.step = step;
        }

        public void set(double v) {
            value = Math.max(min, Math.min(max, Math.round(v / step) * step));
        }

        public String save() { return Double.toString(value); }
        public void load(String text) { set(Double.parseDouble(text)); }
    }

    public static class Mode extends Setting {
        public final String[] modes;
        public String value;

        public Mode(String name, String... modes) {
            super(name);
            this.modes = modes;
            this.value = modes[0];
        }

        public void next() {
            for (int i = 0; i < modes.length; i++) {
                if (modes[i].equals(value)) {
                    value = modes[(i + 1) % modes.length];
                    return;
                }
            }
            value = modes[0];
        }

        public String save() { return value; }
        public void load(String text) {
            for (String m : modes) if (m.equals(text)) value = m;
        }
    }

    public static class Key extends Setting {
        public int code;

        public Key(String name, int code) {
            super(name);
            this.code = code;
        }

        public String save() { return Integer.toString(code); }
        public void load(String text) { code = Integer.parseInt(text); }
    }
}
