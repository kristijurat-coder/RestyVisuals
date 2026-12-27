package com.restyvisuals.module;

import java.util.List;

public final class ModuleManager {
    private static ModuleManager instance;

    public final Crosshair crosshair = new Crosshair();
    public final Zoom zoom = new Zoom();
    private final List<Module> modules = List.of(
            crosshair, new FullBright(),
            new Watermark(), new ArmorHud(), new InventoryHud(), new PotionsHud(), new TargetHud(),
            new Sprint(), zoom);

    public static ModuleManager get() {
        if (instance == null) instance = new ModuleManager();
        return instance;
    }

    public List<Module> all() {
        return modules;
    }

    public List<Module> byCategory(Category category) {
        return modules.stream().filter(m -> m.category == category).toList();
    }
}
