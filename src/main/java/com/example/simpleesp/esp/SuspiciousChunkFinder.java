package com.example.simpleesp.esp;

import com.example.simpleesp.config.ModConfig;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.Heightmap;

public final class SuspiciousChunkFinder {
   public SuspiciousChunkFinder() {
   }

   public boolean isEnabled() {
      return ModConfig.get().chunks.enabled;
   }

   public ChunkMark evaluate(int chunkX, int chunkZ, ClientWorld level, SuspiciousChunkFinder.Tally t) {
      ModConfig.ChunkCfg c = ModConfig.get().chunks;
      boolean suspicious = t.containers >= c.minContainers || t.spawners >= c.minSpawners || t.trialSpawners >= c.minTrialSpawners;
      if (!suspicious) {
         return null;
      }

      int surface = level.getTopY(Heightmap.Type.WORLD_SURFACE, (chunkX << 4) + 8, (chunkZ << 4) + 8);
      return new ChunkMark(chunkX, chunkZ, chunkX << 4, chunkZ << 4, t.minY - 2, t.maxY + 3, surface, c.color, t.containers, t.spawners + t.trialSpawners);
   }

   public static final class Tally {
      int containers;
      int spawners;
      int trialSpawners;
      int minY = Integer.MAX_VALUE;
      int maxY = Integer.MIN_VALUE;

      public Tally() {
      }

      public void add(String id, int y) {
         boolean storage = BlockIds.isStorage(id);
         boolean spawner = BlockIds.isSpawner(id);
         boolean trial = BlockIds.isTrialSpawner(id);
         if (storage || spawner || trial) {
            if (storage) {
               this.containers++;
            }

            if (spawner) {
               this.spawners++;
            }

            if (trial) {
               this.trialSpawners++;
            }

            this.minY = Math.min(this.minY, y);
            this.maxY = Math.max(this.maxY, y);
         }
      }
   }
}
