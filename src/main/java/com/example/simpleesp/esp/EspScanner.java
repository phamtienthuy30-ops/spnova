package com.example.simpleesp.esp;

import com.example.simpleesp.SimpleESP;
import com.example.simpleesp.config.ModConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.text.Text;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;

public final class EspScanner {
   private static final int INTERVAL_TICKS = 5;
   private final List<BlockEsp> blockModules;
   private final SuspiciousChunkFinder chunkFinder;
   private volatile Snapshot snapshot = Snapshot.EMPTY;
   private int counter;
   private boolean errorLogged;
   private final Set<Long> notified = new HashSet<>();
   private Object lastWorld;

   public EspScanner(List<BlockEsp> blockModules, SuspiciousChunkFinder chunkFinder) {
      this.blockModules = blockModules;
      this.chunkFinder = chunkFinder;
   }

   public Snapshot snapshot() {
      return this.snapshot;
   }

   public void tick(MinecraftClient mc) {
      ModConfig cfg = ModConfig.get();
      if (cfg.enabled && mc.world != null && mc.player != null) {
         if (this.counter++ % 5 == 0) {
            try {
               this.snapshot = this.scan(mc, cfg);
            } catch (RuntimeException var4) {
               if (!this.errorLogged) {
                  this.errorLogged = true;
                  SimpleESP.LOGGER.warn("ESP scan failed (further errors suppressed)", var4);
               }
            }
         }
      } else {
         this.snapshot = Snapshot.EMPTY;
      }
   }

   private Snapshot scan(MinecraftClient mc, ModConfig cfg) {
      ClientWorld level = mc.world;
      Vec3d pp = mc.player.getEntityPos();
      double maxSq = (double)cfg.maxDistance * cfg.maxDistance;
      int radius = Math.min((Integer)mc.options.getViewDistance().getValue(), (int)Math.ceil(cfg.maxDistance / 16.0) + 1);
      int pcx = mc.player.getBlockPos().getX() >> 4;
      int pcz = mc.player.getBlockPos().getZ() >> 4;
      boolean chunkOn = this.chunkFinder.isEnabled();
      if (this.lastWorld != level || !chunkOn) {
         this.notified.clear();
         this.lastWorld = level;
      }
      List<Target> targets = new ArrayList<>();
      List<ChunkMark> marks = new ArrayList<>();

      for (int cx = pcx - radius; cx <= pcx + radius; cx++) {
         for (int cz = pcz - radius; cz <= pcz + radius; cz++) {
            WorldChunk chunk = level.getChunkManager().getWorldChunk(cx, cz);
            if (chunk != null) {
               SuspiciousChunkFinder.Tally tally = chunkOn ? new SuspiciousChunkFinder.Tally() : null;

               for (BlockEntity be : new ArrayList(chunk.getBlockEntities().values())) {
                  BlockPos p = be.getPos();
                  String id = Registries.BLOCK.getId(be.getCachedState().getBlock()).getPath();
                  if (tally != null) {
                     tally.add(id, p.getY());
                  }

                  double dx = p.getX() + 0.5 - pp.x;
                  double dy = p.getY() + 0.5 - pp.y;
                  double dz = p.getZ() + 0.5 - pp.z;
                  if (!(dx * dx + dy * dy + dz * dz > maxSq)) {
                     for (BlockEsp module : this.blockModules) {
                        if (module.isEnabled()) {
                           Style style = module.match(id);
                           if (style != null) {
                              targets.add(new Target(p.getX(), p.getY(), p.getZ(), style));
                              break;
                           }
                        }
                     }
                  }
               }

               if (tally != null) {
                  ChunkMark mark = this.chunkFinder.evaluate(cx, cz, level, tally);
                  if (mark != null) {
                     marks.add(mark);
                     if (cfg.chunks.notify && this.notified.add(ChunkPos.toLong(cx, cz))) {
                        announce(mc, mark);
                     }
                  }
               }
            }
         }
      }

      return new Snapshot(List.copyOf(targets), List.copyOf(marks));
   }

   private static void announce(MinecraftClient mc, ChunkMark m) {
      int depth = Math.max(0, m.surfaceY() - m.maxY());
      mc.player.sendMessage(
         Text.literal(
            "\u00a7d[SimpleESP] \u00a7fSuspicious chunk \u00a7e" + (m.minX() + 8) + ", " + (m.minZ() + 8)
               + " \u00a7f- dig down: base around \u00a7eY " + m.minY() + " to " + m.maxY()
               + " \u00a7f(~" + depth + " blocks below the surface), " + m.containers() + " containers, " + m.spawners() + " spawners"
         ),
         false
      );
   }
}
