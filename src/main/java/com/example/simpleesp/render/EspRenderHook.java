package com.example.simpleesp.render;

import com.example.simpleesp.SimpleESP;
import com.example.simpleesp.config.ModConfig;
import com.example.simpleesp.esp.ChunkMark;
import com.example.simpleesp.esp.EspScanner;
import com.example.simpleesp.esp.Snapshot;
import com.example.simpleesp.esp.Style;
import com.example.simpleesp.esp.Target;
import com.example.simpleesp.esp.Tracer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4fc;

public final class EspRenderHook {
   private static final float EPS = 0.004F;
   private final EspScanner scanner;
   private final EspRenderer renderer;
   private final Tracer tracer;
   private boolean errorLogged;

   public EspRenderHook(EspScanner scanner, EspRenderer renderer, Tracer tracer) {
      this.scanner = scanner;
      this.renderer = renderer;
      this.tracer = tracer;
   }

   public void onWorldRender(WorldRenderContext context) {
      ModConfig cfg = ModConfig.get();
      if (cfg.enabled) {
         Snapshot snap = this.scanner.snapshot();
         if (!snap.isEmpty()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && mc.world != null) {
               try {
                  Vec3d cam = context.worldState().cameraRenderState.pos;
                  Matrix4fc m = context.matrices().peek().getPositionMatrix();
                  Vec3d look = mc.player.getRotationVec(1.0F);
                  boolean tracers = this.tracer.isEnabled();

                  for (Target t : snap.targets()) {
                     BufferBuilder b = this.renderer.buf();
                     Style st = t.style();
                     float r = (st.rgb() >> 16 & 0xFF) / 255.0F;
                     float g = (st.rgb() >> 8 & 0xFF) / 255.0F;
                     float bl = (st.rgb() & 0xFF) / 255.0F;
                     float x0 = (float)(t.x() - cam.x) - 0.004F;
                     float y0 = (float)(t.y() - cam.y) - 0.004F;
                     float z0 = (float)(t.z() - cam.z) - 0.004F;
                     float x1 = x0 + 1.0F + 0.008F;
                     float y1 = y0 + 1.0F + 0.008F;
                     float z1 = z0 + 1.0F + 0.008F;
                     if (st.fillAlpha() > 0.001F) {
                        Shapes.box(m, b, x0, y0, z0, x1, y1, z1, r, g, bl, st.fillAlpha());
                     }

                     if (st.outline()) {
                        Shapes.edges(m, b, x0, y0, z0, x1, y1, z1, cfg.lineThickness, r, g, bl, 1.0F);
                     }

                     if (tracers) {
                        this.tracer.draw(b, m, look, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (z0 + z1) / 2.0F, st.rgb());
                     }
                  }

                  float time = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F * cfg.chunks.rainbowSpeed;

                  for (ChunkMark c : snap.marks()) {
                     this.drawMark(m, cam, c, cfg, time);
                  }

                  this.renderer.flush(mc);
               } catch (Throwable var22) {
                  this.renderer.discard();
                  if (!this.errorLogged) {
                     this.errorLogged = true;
                     SimpleESP.LOGGER.warn("ESP render failed (further errors suppressed)", var22);
                  }
               }
            }
         }
      }
   }

   private void drawMark(Matrix4fc m, Vec3d cam, ChunkMark c, ModConfig cfg, float time) {
      BufferBuilder b = this.renderer.buf();
      ModConfig.ChunkCfg k = cfg.chunks;
      float x0 = (float)(c.minX() - cam.x);
      float z0 = (float)(c.minZ() - cam.z);
      float y0 = (float)(c.minY() - cam.y);
      float y1 = (float)(c.maxY() + 1 - cam.y);
      if (k.rainbow) {
         Shapes.rainbowEdges(m, b, x0, y0, z0, x0 + 16.0F, y1, z0 + 16.0F, k.thickness, cam.x, cam.y, cam.z, time, 0.95F);
      } else {
         float r = (c.rgb() >> 16 & 0xFF) / 255.0F;
         float g = (c.rgb() >> 8 & 0xFF) / 255.0F;
         float bl = (c.rgb() & 0xFF) / 255.0F;
         Shapes.edges(m, b, x0, y0, z0, x0 + 16.0F, y1, z0 + 16.0F, k.thickness, r, g, bl, 0.9F);
      }

      float sy = (float)(c.surfaceY() - cam.y);
      if (k.slab) {
         Shapes.rainbowSlab(m, b, x0, sy + 0.1F, z0, cam.x, cam.y, cam.z, time, 0.4F, k.rainbow, c.rgb());
      }

      if (k.beam) {
         Shapes.rainbowBeam(m, b, x0 + 8.0F, sy, z0 + 8.0F, k.beamHeight, cam.x, cam.y, cam.z, time, 0.55F, k.rainbow, c.rgb());
      }
   }
}
