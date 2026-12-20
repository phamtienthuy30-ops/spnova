package com.example.simpleesp.esp;

import com.example.simpleesp.config.ModConfig;
import com.example.simpleesp.render.Shapes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferBuilder;
import org.joml.Matrix4fc;

public final class Tracer {
   public Tracer() {
   }

   public boolean isEnabled() {
      return ModConfig.get().tracer.enabled;
   }

   public void draw(BufferBuilder b, Matrix4fc m, Vec3d look, float tx, float ty, float tz, int targetRgb) {
      ModConfig.TracerCfg c = ModConfig.get().tracer;
      float lx = (float)look.x;
      float ly = (float)look.y;
      float lz = (float)look.z;
      float dx = tx - lx;
      float dy = ty - ly;
      float dz = tz - lz;
      float ux = dy * lz - dz * ly;
      float uy = dz * lx - dx * lz;
      float uz = dx * ly - dy * lx;
      float len = (float)Math.sqrt(ux * ux + uy * uy + uz * uz);
      if (!(len < 1.0E-4F)) {
         ux /= len;
         uy /= len;
         uz /= len;
         float dist = (float)Math.sqrt(tx * tx + ty * ty + tz * tz);
         float k = c.width * 0.001F;
         float ws = k * 1.0F;
         float we = k * Math.max(dist, 1.0F);
         int rgb = c.useTargetColor ? targetRgb : c.color;
         float r = (rgb >> 16 & 0xFF) / 255.0F;
         float g = (rgb >> 8 & 0xFF) / 255.0F;
         float bl = (rgb & 0xFF) / 255.0F;
         Shapes.ribbon(m, b, lx, ly, lz, ws, tx, ty, tz, we, ux, uy, uz, r, g, bl, c.alpha);
      }
   }
}
