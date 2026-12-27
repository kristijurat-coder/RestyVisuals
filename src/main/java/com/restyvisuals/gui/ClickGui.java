package com.restyvisuals.gui;

import com.restyvisuals.Config;
import com.restyvisuals.module.Category;
import com.restyvisuals.module.Module;
import com.restyvisuals.module.ModuleManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Left click: toggle. Right click: settings. Middle click: bind a key. */
public class ClickGui extends Screen {
    private static final int W = 340, H = 220;
    private static Category category = Category.VISUALS;

    private record Area(int x, int y, int w, int h, java.util.function.IntConsumer click) {
        boolean has(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final List<Area> areas = new ArrayList<>();
    private Module expanded;
    private Module binding;
    private Module.Key bindingSetting;
    private int scroll;

    public ClickGui() {
        super(Text.literal("RestyVisuals"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        areas.clear();
        int left = (width - W) / 2, top = (height - H) / 2;
        Ui.round(c, left, top, W, H, 10, Ui.BG);
        Ui.round(c, left, top, 90, H, 10, Ui.CARD);
        c.drawText(textRenderer, "RestyVisuals", left + 12, top + 12, Ui.ORANGE, true);

        int y = top + 34;
        for (Category cat : Category.values()) {
            boolean selected = cat == category;
            if (selected) Ui.round(c, left + 8, y, 74, 18, 5, Ui.CARD2);
            c.drawText(textRenderer, cat.title, left + 16, y + 5, selected ? Ui.AMBER : Ui.GRAY, true);
            areas.add(new Area(left + 8, y, 74, 18, b -> {
                category = cat;
                expanded = null;
                scroll = 0;
            }));
            y += 22;
        }
        Ui.round(c, left + 8, top + H - 26, 74, 18, 5, Ui.ORANGE);
        c.drawText(textRenderer, "Позиции HUD", left + 14, top + H - 21, Ui.WHITE, true);
        areas.add(new Area(left + 8, top + H - 26, 74, 18, b -> client.setScreen(new HudEditorScreen(this))));

        int listLeft = left + 98, listWidth = W - 106;
        c.enableScissor(listLeft, top + 8, listLeft + listWidth, top + H - 8);
        int row = top + 8 - scroll;
        for (Module m : ModuleManager.get().byCategory(category)) {
            Ui.round(c, listLeft, row, listWidth, 30, 6, Ui.CARD);
            c.drawText(textRenderer, m.name, listLeft + 8, row + 6, m.isEnabled() ? Ui.ORANGE : Ui.WHITE, true);
            String sub = binding == m ? "Нажми клавишу (Delete - убрать)" : m.description;
            c.drawText(textRenderer, sub, listLeft + 8, row + 18, Ui.GRAY, false);
            Ui.round(c, listLeft + listWidth - 30, row + 9, 22, 12, 6, m.isEnabled() ? Ui.ORANGE : Ui.CARD2);
            Ui.round(c, listLeft + listWidth - (m.isEnabled() ? 18 : 28), row + 11, 8, 8, 4, Ui.WHITE);
            area(listLeft, row, listWidth, 30, top, b -> {
                if (b == 1) expanded = expanded == m ? null : m;
                else if (b == 2) binding = m;
                else m.toggle();
            });
            row += 33;
            if (expanded != m) continue;
            for (Module.Setting s : m.settings) {
                Ui.round(c, listLeft + 8, row, listWidth - 8, 16, 4, Ui.CARD2);
                c.drawText(textRenderer, s.name, listLeft + 14, row + 4, Ui.WHITE, false);
                int right = listLeft + listWidth - 6;
                if (s instanceof Module.Bool bool) {
                    value(c, bool.value ? "Да" : "Нет", right, row);
                    area(listLeft + 8, row, listWidth - 8, 16, top, b -> bool.value = !bool.value);
                } else if (s instanceof Module.Mode mode) {
                    value(c, mode.value, right, row);
                    area(listLeft + 8, row, listWidth - 8, 16, top, b -> mode.next());
                } else if (s instanceof Module.Num num) {
                    value(c, "- " + String.format("%.1f", num.value) + " +", right, row);
                    // left click raises the value, right click lowers it
                    area(listLeft + 8, row, listWidth - 8, 16, top, b -> num.set(num.value + (b == 1 ? -num.step : num.step)));
                } else if (s instanceof Module.Key key) {
                    String name = bindingSetting == key ? "..." : key.code > 0
                            ? InputUtil.Type.KEYSYM.createFromCode(key.code).getLocalizedText().getString() : "Нет";
                    value(c, name, right, row);
                    area(listLeft + 8, row, listWidth - 8, 16, top, b -> bindingSetting = key);
                }
                row += 18;
            }
        }
        c.disableScissor();
    }

    private void value(DrawContext c, String text, int right, int row) {
        c.drawText(textRenderer, text, right - textRenderer.getWidth(text), row + 4, Ui.AMBER, false);
    }

    /** Registers a list row only for the part that is visible inside the panel. */
    private void area(int x, int y, int w, int h, int top, java.util.function.IntConsumer click) {
        int from = Math.max(y, top + 8), to = Math.min(y + h, top + H - 8);
        if (to > from) areas.add(new Area(x, from, w, to - from, click));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Area a : areas) {
            if (a.has(click.x(), click.y())) {
                a.click().accept(click.button());
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(400, scroll - (int) (vertical * 18)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int code = input.key();
        if (binding != null || bindingSetting != null) {
            int value = code == GLFW.GLFW_KEY_DELETE || code == GLFW.GLFW_KEY_ESCAPE ? 0 : code;
            if (binding != null) binding.key = value;
            else bindingSetting.code = value;
            binding = null;
            bindingSetting = null;
            return true;
        }
        if (code == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        Config.save();
    }
}
