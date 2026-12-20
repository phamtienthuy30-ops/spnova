package com.example.simpleesp.module;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.client.MinecraftClient;

public abstract class Module {
    public enum Category {
        COMBAT("Combat"),
        MOVEMENT("Movement"),
        RENDER("Render");

        public final String label;

        Category(String label) {
            this.label = label;
        }
    }

    public final String name;
    public final String description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();

    /** GLFW key code, -1 = unbound. */
    public int bind = -1;
    /** GUI state: settings panel open (right-click). */
    public boolean expanded;
    boolean bindDown;
    /** false = "enabled" is not saved (Freecam/Freelook must never come back ON after a restart). */
    protected boolean persistEnabled = true;
    /** false = settings are stored elsewhere (ModConfig). */
    protected boolean persistSettings = true;
    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public boolean isEnabled() {
        return getState();
    }

    public final void setEnabled(boolean v) {
        if (v == getState()) return;
        setState(v);
        if (v) onEnable();
        else onDisable();
    }

    public final void toggle() {
        setEnabled(!isEnabled());
    }

    protected boolean getState() {
        return enabled;
    }

    protected void setState(boolean v) {
        enabled = v;
    }

    protected void onEnable() {}

    protected void onDisable() {}

    /** Start of the client tick (before input is processed). */
    public void preTick(MinecraftClient mc) {}

    /** End of the client tick. */
    public void tick(MinecraftClient mc) {}

    // ---- setting helpers -------------------------------------------------------------------------------------

    protected Setting.Bool bool(String name, BooleanSupplier get, Consumer<Boolean> set) {
        Setting.Bool s = new Setting.Bool(name, get, set);
        settings.add(s);
        return s;
    }

    protected Setting.Num num(String name, double min, double max, boolean integer, DoubleSupplier get, DoubleConsumer set) {
        Setting.Num s = new Setting.Num(name, min, max, integer, get, set);
        settings.add(s);
        return s;
    }

    protected Setting.Mode mode(String name, String[] modes, IntSupplier get, IntConsumer set) {
        Setting.Mode s = new Setting.Mode(name, modes, get, set);
        settings.add(s);
        return s;
    }

    /** Adds three R/G/B sliders for a 0xRRGGBB int. */
    protected void color(IntSupplier get, IntConsumer set) {
        String[] names = {"Color R", "Color G", "Color B"};
        for (int i = 0; i < 3; i++) {
            final int shift = 16 - 8 * i;
            num(names[i], 0, 255, true,
                    () -> (get.getAsInt() >> shift) & 0xFF,
                    v -> set.accept((get.getAsInt() & ~(0xFF << shift)) | ((int) v << shift)));
        }
    }
}
