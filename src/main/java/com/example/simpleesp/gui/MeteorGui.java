package com.example.simpleesp.gui;

import com.example.simpleesp.config.ModConfig;
import com.example.simpleesp.module.Module;
import com.example.simpleesp.module.Module.Category;
import com.example.simpleesp.module.Modules;
import com.example.simpleesp.module.Setting;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Meteor-style menu: one draggable panel per category.
 *  - left click on a module  = toggle it
 *  - right click on a module = open / close its settings
 *  - settings: click bool, drag slider, click mode (right click = previous), click "Bind" then press a key
 */
public final class MeteorGui extends Screen {
    private static final int PW = 128;
    private static final int HEADER = 16;
    private static final int ROW = 14;
    private static final int SROW = 13;
    private static final int ACCENT = 0xFF7C5CFF;

    private static final Map<Category, int[]> POS = new EnumMap<>(Category.class);
    private static int scroll;

    static {
        int x = 24;
        for (Category c : Category.values()) {
            POS.put(c, new int[]{x, 24});
            x += PW + 10;
        }
    }

    private enum Kind { HEADER, MODULE, BOOL, NUM, MODE, BIND }

    private static final class Item {
        Kind kind;
        Category cat;
        Module mod;
        Setting set;
        int x, y, w, h;
    }

    private final List<Item> items = new ArrayList<>();
    private final Map<Category, int[]> bounds = new EnumMap<>(Category.class);
    private int mx, my;
    private int contentBottom;
    private Category dragPanel;
    private Setting.Num sliding;
    private Item slidingItem;
    private Module binding;

    public MeteorGui() {
        super(Text.literal("SimpleESP"));
    }

    private static Item item(Kind k, Category c, Module m, Setting s, int x, int y, int w, int h) {
        Item i = new Item();
        i.kind = k;
        i.cat = c;
        i.mod = m;
        i.set = s;
        i.x = x;
        i.y = y;
        i.w = w;
        i.h = h;
        return i;
    }

    private void layout() {
        items.clear();
        int maxBottom = 0;
        for (Category c : Category.values()) {
            int[] p = POS.get(c);
            int x = p[0];
            int y = p[1] + scroll;
            int top = y;
            items.add(item(Kind.HEADER, c, null, null, x, y, PW, HEADER));
            y += HEADER;
            for (Module m : Modules.in(c)) {
                items.add(item(Kind.MODULE, c, m, null, x, y, PW, ROW));
                y += ROW;
                if (m.expanded) {
                    for (Setting s : m.settings) {
                        Kind k = s instanceof Setting.Bool ? Kind.BOOL : s instanceof Setting.Num ? Kind.NUM : Kind.MODE;
                        items.add(item(k, c, m, s, x, y, PW, SROW));
                        y += SROW;
                    }
                    items.add(item(Kind.BIND, c, m, null, x, y, PW, SROW));
                    y += SROW;
                }
            }
            bounds.put(c, new int[]{x, top, PW, y - top});
            maxBottom = Math.max(maxBottom, y - scroll);
        }
        contentBottom = maxBottom;
    }

    private boolean inside(Item i) {
        return mx >= i.x && mx < i.x + i.w && my >= i.y && my < i.y + i.h;
    }

    private Item hit() {
        for (int k = items.size() - 1; k >= 0; k--) {
            if (inside(items.get(k))) return items.get(k);
        }
        return null;
    }

    // ---- rendering ---------------------------------------------------------------------------------------------

    private int textY(Item i) {
        return i.y + (i.h - 8) / 2;
    }

    private void left(DrawContext g, Item i, String s, int color) {
        g.drawTextWithShadow(this.textRenderer, s, i.x + 6, textY(i), color);
    }

    private void right(DrawContext g, Item i, String s, int color) {
        g.drawTextWithShadow(this.textRenderer, s, i.x + i.w - 6 - this.textRenderer.getWidth(s), textY(i), color);
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float delta) {
        mx = mouseX;
        my = mouseY;
        layout();
        super.render(g, mouseX, mouseY, delta);

        for (Category c : Category.values()) {
            int[] b = bounds.get(c);
            g.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], 0xC0101018);
        }

        Item hovered = null;
        for (Item i : items) {
            boolean hov = inside(i);
            if (hov) hovered = i;
            switch (i.kind) {
                case HEADER -> {
                    g.fill(i.x, i.y, i.x + i.w, i.y + i.h, 0xF0181826);
                    g.fill(i.x, i.y + i.h - 1, i.x + i.w, i.y + i.h, ACCENT);
                    String t = i.cat.label;
                    g.drawTextWithShadow(this.textRenderer, t, i.x + (i.w - this.textRenderer.getWidth(t)) / 2, textY(i), 0xFFFFFFFF);
                }
                case MODULE -> {
                    boolean on = i.mod.isEnabled();
                    if (on) g.fill(i.x, i.y, i.x + i.w, i.y + i.h, 0x557C5CFF);
                    if (hov) g.fill(i.x, i.y, i.x + i.w, i.y + i.h, 0x22FFFFFF);
                    if (on) g.fill(i.x, i.y, i.x + 2, i.y + i.h, ACCENT);
                    left(g, i, i.mod.name, on ? 0xFFFFFFFF : 0xFFAAAAAA);
                    right(g, i, i.mod.expanded ? "-" : "+", 0xFF777777);
                }
                case BOOL -> {
                    Setting.Bool s = (Setting.Bool) i.set;
                    g.fill(i.x, i.y, i.x + i.w, i.y + i.h, hov ? 0x40FFFFFF : 0x30000000);
                    left(g, i, "  " + s.name, 0xFFCCCCCC);
                    right(g, i, s.value() ? "ON" : "OFF", s.value() ? 0xFF55FF55 : 0xFFFF5555);
                }
                case NUM -> {
                    Setting.Num s = (Setting.Num) i.set;
                    g.fill(i.x, i.y, i.x + i.w, i.y + i.h, 0x30000000);
                    int barColor = s.name.equals("Color R") ? 0xAAD04040 : s.name.equals("Color G") ? 0xAA40B040 : s.name.equals("Color B") ? 0xAA4070E0 : 0x997C5CFF;
                    g.fill(i.x + 3, i.y + 1, i.x + 3 + (int) ((i.w - 6) * s.fraction()), i.y + i.h - 1, barColor);
                    if (hov) g.fill(i.x, i.y, i.x + i.w, i.y + i.h, 0x20FFFFFF);
                    left(g, i, s.name, 0xFFEEEEEE);
                    right(g, i, s.display(), 0xFFFFFFFF);
                }
                case MODE -> {
                    Setting.Mode s = (Setting.Mode) i.set;
                    g.fill(i.x, i.y, i.x + i.w, i.y + i.h, hov ? 0x40FFFFFF : 0x30000000);
                    left(g, i, "  " + s.name, 0xFFCCCCCC);
                    right(g, i, s.label(), 0xFFB9A8FF);
                }
                case BIND -> {
                    g.fill(i.x, i.y, i.x + i.w, i.y + i.h, hov ? 0x40FFFFFF : 0x30000000);
                    left(g, i, "  Bind", 0xFFCCCCCC);
                    right(g, i, binding == i.mod ? "press a key..." : keyName(i.mod.bind), binding == i.mod ? 0xFFFFD84D : 0xFFB9A8FF);
                }
            }
        }

        // tooltip + help line
        String help = "Left click: toggle   |   Right click: settings   |   Drag title: move   |   Scroll: scroll   |   ESC: close";
        g.drawTextWithShadow(this.textRenderer, help, 6, this.height - 12, 0xFF888888);
        if (hovered != null && hovered.kind == Kind.MODULE) {
            String d = hovered.mod.description;
            int w = this.textRenderer.getWidth(d);
            int tx = Math.max(4, Math.min(mouseX + 8, this.width - w - 10));
            int ty = Math.min(mouseY + 12, this.height - 26);
            g.fill(tx - 3, ty - 3, tx + w + 3, ty + 11, 0xEE000000);
            g.drawTextWithShadow(this.textRenderer, d, tx, ty, 0xFFFFFFFF);
        }
    }

    // ---- input -------------------------------------------------------------------------------------------------

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int btn = click.button();
        Item it = hit();
        if (it == null) {
            binding = null;
            return super.mouseClicked(click, doubled);
        }
        if (it.kind != Kind.BIND) binding = null;

        switch (it.kind) {
            case HEADER -> {
                if (btn == 0) dragPanel = it.cat;
            }
            case MODULE -> {
                if (btn == 0) it.mod.toggle();
                else if (btn == 1) it.mod.expanded = !it.mod.expanded;
            }
            case BOOL -> ((Setting.Bool) it.set).toggle();
            case NUM -> {
                if (btn == 0) {
                    sliding = (Setting.Num) it.set;
                    slidingItem = it;
                    applySlide();
                }
            }
            case MODE -> {
                Setting.Mode s = (Setting.Mode) it.set;
                if (btn == 1) s.prev();
                else s.next();
            }
            case BIND -> {
                if (btn == 0) binding = it.mod;
                else if (btn == 1) {
                    it.mod.bind = -1;
                    binding = null;
                }
            }
        }
        return true;
    }

    private void applySlide() {
        if (sliding == null || slidingItem == null) return;
        double f = Math.max(0, Math.min(1, (mx - slidingItem.x - 3) / (double) (slidingItem.w - 6)));
        sliding.set(sliding.min + f * (sliding.max - sliding.min));
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        mx += (int) Math.round(dx);
        my += (int) Math.round(dy);
        if (dragPanel != null) {
            int[] p = POS.get(dragPanel);
            p[0] += (int) Math.round(dx);
            p[1] += (int) Math.round(dy);
            return true;
        }
        if (sliding != null) {
            applySlide();
            return true;
        }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragPanel = null;
        sliding = null;
        slidingItem = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll += (int) (vertical * 18);
        int min = Math.min(0, this.height - contentBottom - 30);
        scroll = Math.max(min, Math.min(0, scroll));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding != null) {
            binding.bind = input.isEscape() ? -1 : input.getKeycode();
            binding = null;
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        Modules.save();
        ModConfig.save();
        super.removed();
    }

    private static String keyName(int k) {
        if (k < 0) return "None";
        String n = GLFW.glfwGetKeyName(k, 0);
        if (n != null) return n.toUpperCase(Locale.ROOT);
        return switch (k) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "L-SHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "R-SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "L-CTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "R-CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "L-ALT";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "R-ALT";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            case GLFW.GLFW_KEY_ENTER -> "ENTER";
            case GLFW.GLFW_KEY_UP -> "UP";
            case GLFW.GLFW_KEY_DOWN -> "DOWN";
            case GLFW.GLFW_KEY_LEFT -> "LEFT";
            case GLFW.GLFW_KEY_RIGHT -> "RIGHT";
            case GLFW.GLFW_KEY_CAPS_LOCK -> "CAPS";
            default -> (k >= GLFW.GLFW_KEY_F1 && k <= GLFW.GLFW_KEY_F12) ? "F" + (k - GLFW.GLFW_KEY_F1 + 1) : "KEY " + k;
        };
    }
}
