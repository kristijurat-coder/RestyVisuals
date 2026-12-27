package com.restyvisuals.module;

public enum Category {
    VISUALS("Визуалы"), HUD("HUD"), UTILITIES("Утилиты");

    public final String title;

    Category(String title) {
        this.title = title;
    }
}
