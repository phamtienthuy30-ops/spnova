package com.example.simpleesp.module;

import com.example.simpleesp.SimpleESP;
import com.example.simpleesp.config.ModConfig;
import com.example.simpleesp.module.Module.Category;
import com.example.simpleesp.module.combat.AutoTotem;
import com.example.simpleesp.module.combat.CrystalAura;
import com.example.simpleesp.module.movement.Freelook;
import com.example.simpleesp.module.render.Freecam;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

public final class Modules {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<Module> ALL = new ArrayList<>();

    public static AutoTotem AUTO_TOTEM;
    public static CrystalAura CRYSTAL_AURA;
    public static Freecam FREECAM;
    public static Freelook FREELOOK;

    private Modules() {}

    /** A module whose on/off state and settings live in the existing ModConfig. */
    private static final class Cfg extends Module {
        private final BooleanSupplier get;
        private final Consumer<Boolean> set;

        Cfg(String name, String desc, Category c, BooleanSupplier get, Consumer<Boolean> set) {
            super(name, desc, c);
            this.get = get;
            this.set = set;
            this.persistEnabled = false;
            this.persistSettings = false;
        }

        @Override
        protected boolean getState() {
            return get.getAsBoolean();
        }

        @Override
        protected void setState(boolean v) {
            set.accept(v);
        }
    }

    public static void init() {
        ALL.clear();

        // ---- Combat ----
        AUTO_TOTEM = new AutoTotem();
        CRYSTAL_AURA = new CrystalAura();
        ALL.add(AUTO_TOTEM);
        ALL.add(CRYSTAL_AURA);

        // ---- Movement ----
        FREELOOK = new Freelook();
        ALL.add(FREELOOK);

        // ---- Render ----
        Cfg core = new Cfg("ESP Core", "Master switch, range and line thickness for all ESP modules.", Category.RENDER,
                () -> ModConfig.get().enabled, v -> ModConfig.get().enabled = v);
        core.num("Max distance", 16, 256, true, () -> ModConfig.get().maxDistance, v -> ModConfig.get().maxDistance = (float) v);
        core.num("Line thickness", 0.01, 0.1, false, () -> ModConfig.get().lineThickness, v -> ModConfig.get().lineThickness = (float) v);
        ALL.add(core);

        Cfg chest = new Cfg("Chest ESP", "Highlights chests, trapped chests, barrels and ender chests through walls.", Category.RENDER,
                () -> ModConfig.get().chest.enabled, v -> ModConfig.get().chest.enabled = v);
        espSettings(chest, () -> ModConfig.get().chest, true);
        ALL.add(chest);

        Cfg shulker = new Cfg("Shulker ESP", "Highlights shulker boxes (optionally in their dye colour).", Category.RENDER,
                () -> ModConfig.get().shulker.enabled, v -> ModConfig.get().shulker.enabled = v);
        espSettings(shulker, () -> ModConfig.get().shulker, false);
        shulker.bool("Dye colors", () -> ModConfig.get().shulker.useDyeColors, v -> ModConfig.get().shulker.useDyeColors = v);
        shulker.color(() -> ModConfig.get().shulker.color, v -> ModConfig.get().shulker.color = v);
        ALL.add(shulker);

        Cfg storage = new Cfg("Storage ESP", "Highlights hoppers and dispensers.", Category.RENDER,
                () -> ModConfig.get().storage.enabled, v -> ModConfig.get().storage.enabled = v);
        espSettings(storage, () -> ModConfig.get().storage, true);
        ALL.add(storage);

        Cfg tracers = new Cfg("Tracers", "Draws a line from your crosshair to every highlighted block.", Category.RENDER,
                () -> ModConfig.get().tracer.enabled, v -> ModConfig.get().tracer.enabled = v);
        tracers.num("Line width", 0.5, 5, false, () -> ModConfig.get().tracer.width, v -> ModConfig.get().tracer.width = (float) v);
        tracers.num("Opacity", 0.1, 1, false, () -> ModConfig.get().tracer.alpha, v -> ModConfig.get().tracer.alpha = (float) v);
        tracers.bool("Use target color", () -> ModConfig.get().tracer.useTargetColor, v -> ModConfig.get().tracer.useTargetColor = v);
        tracers.color(() -> ModConfig.get().tracer.color, v -> ModConfig.get().tracer.color = v);
        ALL.add(tracers);

        Cfg chunks = new Cfg("Chunk Finder",
                "Finds chunks with lots of storage/spawners (likely bases). Shows a rainbow zone above them - dig down to find the base.",
                Category.RENDER, () -> ModConfig.get().chunks.enabled, v -> ModConfig.get().chunks.enabled = v);
        chunks.num("Min containers", 1, 64, true, () -> ModConfig.get().chunks.minContainers, v -> ModConfig.get().chunks.minContainers = (int) v);
        chunks.num("Min spawners", 1, 16, true, () -> ModConfig.get().chunks.minSpawners, v -> ModConfig.get().chunks.minSpawners = (int) v);
        chunks.num("Min trial spawners", 1, 16, true, () -> ModConfig.get().chunks.minTrialSpawners, v -> ModConfig.get().chunks.minTrialSpawners = (int) v);
        chunks.bool("Rainbow", () -> ModConfig.get().chunks.rainbow, v -> ModConfig.get().chunks.rainbow = v);
        chunks.num("Rainbow speed", 0.05, 1.0, false, () -> ModConfig.get().chunks.rainbowSpeed, v -> ModConfig.get().chunks.rainbowSpeed = (float) v);
        chunks.bool("Surface zone", () -> ModConfig.get().chunks.slab, v -> ModConfig.get().chunks.slab = v);
        chunks.bool("Sky beam", () -> ModConfig.get().chunks.beam, v -> ModConfig.get().chunks.beam = v);
        chunks.num("Beam height", 16, 128, true, () -> ModConfig.get().chunks.beamHeight, v -> ModConfig.get().chunks.beamHeight = (int) v);
        chunks.bool("Chat alert", () -> ModConfig.get().chunks.notify, v -> ModConfig.get().chunks.notify = v);
        chunks.num("Outline thickness", 0.05, 0.5, false, () -> ModConfig.get().chunks.thickness, v -> ModConfig.get().chunks.thickness = (float) v);
        chunks.color(() -> ModConfig.get().chunks.color, v -> ModConfig.get().chunks.color = v);
        ALL.add(chunks);

        FREECAM = new Freecam();
        ALL.add(FREECAM);
    }

    private static void espSettings(Module m, Supplier<ModConfig.EspCfg> cfg, boolean withColor) {
        m.bool("Outline", () -> cfg.get().outline, v -> cfg.get().outline = v);
        m.num("Fill opacity", 0, 1, false, () -> cfg.get().fillAlpha, v -> cfg.get().fillAlpha = (float) v);
        if (withColor) m.color(() -> cfg.get().color, v -> cfg.get().color = v);
    }

    public static List<Module> all() {
        return ALL;
    }

    public static List<Module> in(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : ALL) if (m.category == c) out.add(m);
        return out;
    }

    public static void preTick(MinecraftClient mc) {
        for (Module m : ALL) if (m.isEnabled()) m.preTick(mc);
    }

    public static void tick(MinecraftClient mc) {
        for (Module m : ALL) {
            if (m.bind != -1 && mc.currentScreen == null) {
                boolean down = InputUtil.isKeyPressed(mc.getWindow(), m.bind);
                if (down && !m.bindDown) m.toggle();
                m.bindDown = down;
            } else {
                m.bindDown = false;
            }
            if (m.isEnabled()) m.tick(mc);
        }
    }

    // ---- persistence ------------------------------------------------------------------------------------------

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("simpleesp_modules.json");
    }

    public static void load() {
        Path p = path();
        if (!Files.exists(p)) return;
        try (Reader r = Files.newBufferedReader(p)) {
            JsonObject root = GSON.fromJson(r, JsonObject.class);
            if (root == null) return;
            for (Module m : ALL) {
                JsonElement el = root.get(m.name);
                if (el == null || !el.isJsonObject()) continue;
                JsonObject o = el.getAsJsonObject();
                if (o.has("bind") && o.get("bind").isJsonPrimitive()) m.bind = o.get("bind").getAsInt();
                if (m.persistSettings && o.has("settings") && o.get("settings").isJsonObject()) {
                    JsonObject s = o.getAsJsonObject("settings");
                    for (Setting st : m.settings) if (s.has(st.name)) st.load(s.get(st.name));
                }
                if (m.persistEnabled && o.has("enabled") && o.get("enabled").getAsBoolean()) m.setEnabled(true);
            }
        } catch (Exception e) {
            SimpleESP.LOGGER.warn("Could not read simpleesp_modules.json", e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ALL) {
            JsonObject o = new JsonObject();
            if (m.persistEnabled) o.addProperty("enabled", m.isEnabled());
            o.addProperty("bind", m.bind);
            if (m.persistSettings) {
                JsonObject s = new JsonObject();
                for (Setting st : m.settings) s.add(st.name, st.save());
                o.add("settings", s);
            }
            root.add(m.name, o);
        }
        try (Writer w = Files.newBufferedWriter(path())) {
            GSON.toJson(root, w);
        } catch (Exception e) {
            SimpleESP.LOGGER.warn("Could not save simpleesp_modules.json", e);
        }
    }
}
