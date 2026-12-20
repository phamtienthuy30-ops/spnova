package com.example.simpleesp.render;

import net.minecraft.client.render.BufferBuilder;
import org.joml.Matrix4fc;

public final class Shapes {
   private Shapes() {
   }

   public static void box(Matrix4fc m, BufferBuilder b, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float r, float g, float bl, float a) {
      b.vertex(m, minX, minY, maxZ).color(r, g, bl, a);
      b.vertex(m, maxX, minY, maxZ).color(r, g, bl, a);
      b.vertex(m, maxX, maxY, maxZ).color(r, g, bl, a);
      b.vertex(m, minX, maxY, maxZ).color(r, g, bl, a);
      b.vertex(m, maxX, minY, minZ).color(r, g, bl, a);
      b.vertex(m, minX, minY, minZ).color(r, g, bl, a);
      b.vertex(m, minX, maxY, minZ).color(r, g, bl, a);
      b.vertex(m, maxX, maxY, minZ).color(r, g, bl, a);
      b.vertex(m, minX, minY, minZ).color(r, g, bl, a);
      b.vertex(m, minX, minY, maxZ).color(r, g, bl, a);
      b.vertex(m, minX, maxY, maxZ).color(r, g, bl, a);
      b.vertex(m, minX, maxY, minZ).color(r, g, bl, a);
      b.vertex(m, maxX, minY, maxZ).color(r, g, bl, a);
      b.vertex(m, maxX, minY, minZ).color(r, g, bl, a);
      b.vertex(m, maxX, maxY, minZ).color(r, g, bl, a);
      b.vertex(m, maxX, maxY, maxZ).color(r, g, bl, a);
      b.vertex(m, minX, maxY, maxZ).color(r, g, bl, a);
      b.vertex(m, maxX, maxY, maxZ).color(r, g, bl, a);
      b.vertex(m, maxX, maxY, minZ).color(r, g, bl, a);
      b.vertex(m, minX, maxY, minZ).color(r, g, bl, a);
      b.vertex(m, minX, minY, minZ).color(r, g, bl, a);
      b.vertex(m, maxX, minY, minZ).color(r, g, bl, a);
      b.vertex(m, maxX, minY, maxZ).color(r, g, bl, a);
      b.vertex(m, minX, minY, maxZ).color(r, g, bl, a);
   }

   public static void edges(Matrix4fc m, BufferBuilder b, float x0, float y0, float z0, float x1, float y1, float z1, float t, float r, float g, float bl, float a) {
      float[] xs = new float[]{x0, x1};
      float[] ys = new float[]{y0, y1};
      float[] zs = new float[]{z0, z1};

      for (float y : ys) {
         for (float z : zs) {
            box(m, b, x0 - t, y - t, z - t, x1 + t, y + t, z + t, r, g, bl, a);
         }
      }

      for (float x : xs) {
         for (float z : zs) {
            box(m, b, x - t, y0 - t, z - t, x + t, y1 + t, z + t, r, g, bl, a);
         }
      }

      for (float x : xs) {
         for (float y : ys) {
            box(m, b, x - t, y - t, z0 - t, x + t, y + t, z1 + t, r, g, bl, a);
         }
      }
   }

   public static void ribbon(
      Matrix4fc m,
      BufferBuilder b,
      float sx,
      float sy,
      float sz,
      float ws,
      float ex,
      float ey,
      float ez,
      float we,
      float ux,
      float uy,
      float uz,
      float r,
      float g,
      float bl,
      float a
   ) {
      b.vertex(m, sx - ux * ws, sy - uy * ws, sz - uz * ws).color(r, g, bl, a);
      b.vertex(m, sx + ux * ws, sy + uy * ws, sz + uz * ws).color(r, g, bl, a);
      b.vertex(m, ex + ux * we, ey + uy * we, ez + uz * we).color(r, g, bl, a);
      b.vertex(m, ex - ux * we, ey - uy * we, ez - uz * we).color(r, g, bl, a);
      b.vertex(m, ex - ux * we, ey - uy * we, ez - uz * we).color(r, g, bl, a);
      b.vertex(m, ex + ux * we, ey + uy * we, ez + uz * we).color(r, g, bl, a);
      b.vertex(m, sx + ux * ws, sy + uy * ws, sz + uz * ws).color(r, g, bl, a);
      b.vertex(m, sx - ux * ws, sy - uy * ws, sz - uz * ws).color(r, g, bl, a);
   }

   // ---------------------------------------------------------------------------------------------------------------
   // Rainbow helpers (colours are computed from WORLD coordinates + time, so the pattern stays put while you move)
   // ---------------------------------------------------------------------------------------------------------------

   public static float[] hsv(float h) {
      h -= (float)Math.floor(h);
      float x = h * 6.0F;
      int i = (int)x;
      float f = x - i;
      float q = 1.0F - f;
      return switch (i % 6) {
         case 0 -> new float[]{1.0F, f, 0.0F};
         case 1 -> new float[]{q, 1.0F, 0.0F};
         case 2 -> new float[]{0.0F, 1.0F, f};
         case 3 -> new float[]{0.0F, q, 1.0F};
         case 4 -> new float[]{f, 0.0F, 1.0F};
         default -> new float[]{1.0F, 0.0F, q};
      };
   }

   private static float[] col(boolean rainbow, int rgb, double wx, double wy, double wz, float time) {
      if (!rainbow) {
         return new float[]{(rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F};
      }

      double v = wx * 0.03 + wy * 0.012 + wz * 0.03 + time;
      return hsv((float)(v - Math.floor(v)));
   }

   private static void segBox(
      Matrix4fc m, BufferBuilder b, float ax, float ay, float az, float bx, float by, float bz, float t, double cx, double cy, double cz, float time, float a
   ) {
      float[] c = col(true, 0, (ax + bx) / 2.0 + cx, (ay + by) / 2.0 + cy, (az + bz) / 2.0 + cz, time);
      box(m, b, Math.min(ax, bx) - t, Math.min(ay, by) - t, Math.min(az, bz) - t, Math.max(ax, bx) + t, Math.max(ay, by) + t, Math.max(az, bz) + t, c[0], c[1], c[2], a);
   }

   /** Wire cube whose edges are cut into short segments, each with its own rainbow colour. */
   public static void rainbowEdges(
      Matrix4fc m, BufferBuilder b, float x0, float y0, float z0, float x1, float y1, float z1, float t, double cx, double cy, double cz, float time, float a
   ) {
      float[] ys = new float[]{y0, y1};
      float[] zs = new float[]{z0, z1};
      float[] xs = new float[]{x0, x1};

      for (float y : ys) {
         for (float z : zs) {
            for (float x = x0; x < x1; x += 2.0F) {
               segBox(m, b, x, y, z, Math.min(x + 2.0F, x1), y, z, t, cx, cy, cz, time, a);
            }
         }
      }

      for (float x : xs) {
         for (float y : ys) {
            for (float z = z0; z < z1; z += 2.0F) {
               segBox(m, b, x, y, z, x, y, Math.min(z + 2.0F, z1), t, cx, cy, cz, time, a);
            }
         }
      }

      for (float x : xs) {
         for (float z : zs) {
            for (float y = y0; y < y1; y += 4.0F) {
               segBox(m, b, x, y, z, x, Math.min(y + 4.0F, y1), z, t, cx, cy, cz, time, a);
            }
         }
      }
   }

   /** One quad, written twice with opposite winding so it is visible from both sides. */
   private static void quad2(
      Matrix4fc m, BufferBuilder b,
      float x0, float y0, float z0, float[] c0, float a0,
      float x1, float y1, float z1, float[] c1, float a1,
      float x2, float y2, float z2, float[] c2, float a2,
      float x3, float y3, float z3, float[] c3, float a3
   ) {
      b.vertex(m, x0, y0, z0).color(c0[0], c0[1], c0[2], a0);
      b.vertex(m, x1, y1, z1).color(c1[0], c1[1], c1[2], a1);
      b.vertex(m, x2, y2, z2).color(c2[0], c2[1], c2[2], a2);
      b.vertex(m, x3, y3, z3).color(c3[0], c3[1], c3[2], a3);
      b.vertex(m, x3, y3, z3).color(c3[0], c3[1], c3[2], a3);
      b.vertex(m, x2, y2, z2).color(c2[0], c2[1], c2[2], a2);
      b.vertex(m, x1, y1, z1).color(c1[0], c1[1], c1[2], a1);
      b.vertex(m, x0, y0, z0).color(c0[0], c0[1], c0[2], a0);
   }

   /** Translucent 16x16 rainbow plane (8x8 cells with per-vertex colours = smooth gradient). */
   public static void rainbowSlab(
      Matrix4fc m, BufferBuilder b, float x0, float y, float z0, double cx, double cy, double cz, float time, float a, boolean rainbow, int rgb
   ) {
      for (int i = 0; i < 8; i++) {
         for (int j = 0; j < 8; j++) {
            float xa = x0 + i * 2;
            float xb = xa + 2.0F;
            float za = z0 + j * 2;
            float zb = za + 2.0F;
            quad2(
               m, b,
               xa, y, za, col(rainbow, rgb, xa + cx, y + cy, za + cz, time), a,
               xb, y, za, col(rainbow, rgb, xb + cx, y + cy, za + cz, time), a,
               xb, y, zb, col(rainbow, rgb, xb + cx, y + cy, zb + cz, time), a,
               xa, y, zb, col(rainbow, rgb, xa + cx, y + cy, zb + cz, time), a
            );
         }
      }
   }

   /** Tall 2x2 column that fades out towards the top, so the chunk can be spotted from far away. */
   public static void rainbowBeam(
      Matrix4fc m, BufferBuilder b, float centerX, float baseY, float centerZ, int height, double cx, double cy, double cz, float time, float a, boolean rainbow, int rgb
   ) {
      float[][] corners = new float[][]{{-1.0F, -1.0F}, {1.0F, -1.0F}, {1.0F, 1.0F}, {-1.0F, 1.0F}};

      for (int h = 0; h < height; h += 4) {
         float ya = baseY + h;
         float yb = baseY + Math.min(h + 4, height);
         float aa = a * (1.0F - (float)h / height);
         float ab = a * (1.0F - (float)Math.min(h + 4, height) / height);

         for (int s = 0; s < 4; s++) {
            float[] p = corners[s];
            float[] q = corners[(s + 1) % 4];
            float px = centerX + p[0];
            float pz = centerZ + p[1];
            float qx = centerX + q[0];
            float qz = centerZ + q[1];
            quad2(
               m, b,
               px, ya, pz, col(rainbow, rgb, px + cx, ya + cy, pz + cz, time), aa,
               qx, ya, qz, col(rainbow, rgb, qx + cx, ya + cy, qz + cz, time), aa,
               qx, yb, qz, col(rainbow, rgb, qx + cx, yb + cy, qz + cz, time), ab,
               px, yb, pz, col(rainbow, rgb, px + cx, yb + cy, pz + cz, time), ab
            );
         }
      }
   }
}
