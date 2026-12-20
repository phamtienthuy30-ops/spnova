package com.example.simpleesp.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** A single option of a module. Values live in the module (or ModConfig) and are accessed through lambdas. */
public abstract class Setting {
    public final String name;

    protected Setting(String name) {
        this.name = name;
    }

    public abstract JsonElement save();

    public abstract void load(JsonElement e);

    public static final class Bool extends Setting {
        private final BooleanSupplier get;
        private final Consumer<Boolean> set;

        public Bool(String name, BooleanSupplier get, Consumer<Boolean> set) {
            super(name);
            this.get = get;
            this.set = set;
        }

        public boolean value() {
            return get.getAsBoolean();
        }

        public void toggle() {
            set.accept(!value());
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(value());
        }

        @Override
        public void load(JsonElement e) {
            if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()) set.accept(e.getAsBoolean());
        }
    }

    public static final class Num extends Setting {
        public final double min;
        public final double max;
        public final boolean integer;
        private final DoubleSupplier get;
        private final DoubleConsumer set;

        public Num(String name, double min, double max, boolean integer, DoubleSupplier get, DoubleConsumer set) {
            super(name);
            this.min = min;
            this.max = max;
            this.integer = integer;
            this.get = get;
            this.set = set;
        }

        public double value() {
            return get.getAsDouble();
        }

        public void set(double v) {
            v = Math.max(min, Math.min(max, v));
            if (integer) v = Math.round(v);
            set.accept(v);
        }

        public double fraction() {
            return Math.max(0, Math.min(1, (value() - min) / (max - min)));
        }

        public String display() {
            double v = value();
            return integer ? String.valueOf((int) Math.round(v)) : String.format(Locale.ROOT, "%.2f", v);
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(value());
        }

        @Override
        public void load(JsonElement e) {
            if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) set(e.getAsDouble());
        }
    }

    public static final class Mode extends Setting {
        private final String[] modes;
        private final IntSupplier get;
        private final IntConsumer set;

        public Mode(String name, String[] modes, IntSupplier get, IntConsumer set) {
            super(name);
            this.modes = modes;
            this.get = get;
            this.set = set;
        }

        public String label() {
            return modes[Math.floorMod(get.getAsInt(), modes.length)];
        }

        public void next() {
            set.accept((get.getAsInt() + 1) % modes.length);
        }

        public void prev() {
            set.accept(Math.floorMod(get.getAsInt() - 1, modes.length));
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(get.getAsInt());
        }

        @Override
        public void load(JsonElement e) {
            if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
                set.accept(Math.floorMod(e.getAsInt(), modes.length));
            }
        }
    }
}
