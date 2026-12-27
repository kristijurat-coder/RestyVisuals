package com.restyvisuals;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.restyvisuals.module.Module;
import com.restyvisuals.module.ModuleManager;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("restyvisuals.json");
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.get().all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("key", m.key);
            o.addProperty("x", m.x);
            o.addProperty("y", m.y);
            for (Module.Setting s : m.settings) o.addProperty("s:" + s.name, s.save());
            root.add(m.name, o);
        }
        try {
            Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(root), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("[RestyVisuals] config not saved: " + e);
        }
    }

    public static void load() {
        if (!Files.exists(file())) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file(), StandardCharsets.UTF_8)).getAsJsonObject();
            for (Module m : ModuleManager.get().all()) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
                if (o.has("key")) m.key = o.get("key").getAsInt();
                if (o.has("x")) m.x = o.get("x").getAsInt();
                if (o.has("y")) m.y = o.get("y").getAsInt();
                for (Module.Setting s : m.settings) {
                    if (o.has("s:" + s.name)) s.load(o.get("s:" + s.name).getAsString());
                }
            }
        } catch (Exception e) {
            System.err.println("[RestyVisuals] config not loaded: " + e);
        }
    }
}
