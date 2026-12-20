package com.example.simpleesp.config;

import com.example.simpleesp.SimpleESP;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class ModConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static ModConfig instance = new ModConfig();
   public boolean enabled = true;
   public float maxDistance = 128.0F;
   public float lineThickness = 0.03F;
   public ModConfig.EspCfg chest = new ModConfig.EspCfg(true, 16755200, 0.3F);
   public ModConfig.ShulkerCfg shulker = new ModConfig.ShulkerCfg();
   public ModConfig.EspCfg storage = new ModConfig.EspCfg(false, 4251856, 0.25F);
   public ModConfig.TracerCfg tracer = new ModConfig.TracerCfg();
   public ModConfig.ChunkCfg chunks = new ModConfig.ChunkCfg();

   public ModConfig() {
   }

   public static ModConfig get() {
      return instance;
   }

   private static Path path() {
      return FabricLoader.getInstance().getConfigDir().resolve("simpleesp.json");
   }

   public static void load() {
      Path p = path();
      if (Files.exists(p)) {
         try (Reader r = Files.newBufferedReader(p)) {
            ModConfig loaded = (ModConfig)GSON.fromJson(r, ModConfig.class);
            if (loaded != null) {
               instance = loaded;
            }
         } catch (Exception var6) {
            SimpleESP.LOGGER.warn("Could not read config, using defaults", var6);
            instance = new ModConfig();
         }
      }

      instance.sanitize();
      save();
   }

   public static void save() {
      instance.sanitize();

      try (Writer w = Files.newBufferedWriter(path())) {
         GSON.toJson(instance, w);
      } catch (IOException var5) {
         SimpleESP.LOGGER.warn("Could not save config", var5);
      }
   }

   public static void reset() {
      instance = new ModConfig();
      save();
   }

   private void sanitize() {
      if (this.chest == null) {
         this.chest = new ModConfig.EspCfg(true, 16755200, 0.3F);
      }

      if (this.shulker == null) {
         this.shulker = new ModConfig.ShulkerCfg();
      }

      if (this.storage == null) {
         this.storage = new ModConfig.EspCfg(false, 4251856, 0.25F);
      }

      if (this.tracer == null) {
         this.tracer = new ModConfig.TracerCfg();
      }

      if (this.chunks == null) {
         this.chunks = new ModConfig.ChunkCfg();
      }

      this.maxDistance = clamp(this.maxDistance, 16.0F, 256.0F);
      this.lineThickness = clamp(this.lineThickness, 0.005F, 0.2F);

      for (ModConfig.EspCfg c : new ModConfig.EspCfg[]{this.chest, this.shulker, this.storage}) {
         c.fillAlpha = clamp(c.fillAlpha, 0.0F, 1.0F);
         c.color &= 16777215;
      }

      this.tracer.width = clamp(this.tracer.width, 0.2F, 8.0F);
      this.tracer.alpha = clamp(this.tracer.alpha, 0.05F, 1.0F);
      this.tracer.color &= 16777215;
      this.chunks.minContainers = Math.max(1, Math.min(this.chunks.minContainers, 200));
      this.chunks.minSpawners = Math.max(1, Math.min(this.chunks.minSpawners, 50));
      this.chunks.minTrialSpawners = Math.max(1, Math.min(this.chunks.minTrialSpawners, 50));
      this.chunks.thickness = clamp(this.chunks.thickness, 0.02F, 1.0F);
      this.chunks.rainbowSpeed = clamp(this.chunks.rainbowSpeed, 0.02F, 2.0F);
      this.chunks.beamHeight = Math.max(8, Math.min(this.chunks.beamHeight, 256));
      this.chunks.color &= 16777215;
   }

   private static float clamp(float v, float lo, float hi) {
      return Math.max(lo, Math.min(hi, v));
   }

   public static class ChunkCfg {
      public boolean enabled = false;
      public int minContainers = 12;
      public int minSpawners = 2;
      public int minTrialSpawners = 3;
      public float thickness = 0.15F;
      public int color = 16724016;
      public boolean rainbow = true;
      public float rainbowSpeed = 0.25F;
      public boolean slab = true;
      public boolean beam = true;
      public int beamHeight = 48;
      public boolean notify = true;

      public ChunkCfg() {
      }
   }

   public static class EspCfg {
      public boolean enabled = true;
      public boolean outline = true;
      public float fillAlpha = 0.3F;
      public int color = 16777215;

      public EspCfg() {
      }

      public EspCfg(boolean enabled, int color, float fillAlpha) {
         this.enabled = enabled;
         this.color = color;
         this.fillAlpha = fillAlpha;
      }
   }

   public static class ShulkerCfg extends ModConfig.EspCfg {
      public boolean useDyeColors = true;

      public ShulkerCfg() {
         super(true, 11563263, 0.35F);
      }
   }

   public static class TracerCfg {
      public boolean enabled = true;
      public float width = 1.5F;
      public float alpha = 0.85F;
      public boolean useTargetColor = true;
      public int color = 16777215;

      public TracerCfg() {
      }
   }
}
