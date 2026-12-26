package dusk.toys;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack.Entry;

final class Stage {
   private final Entry pose;
   private final VertexConsumer out;
   private final int tint;
   private static final float TAU = (float) (Math.PI * 2);

   private Stage(Entry p, VertexConsumer out, int tint) {
      this.pose = p;
      this.out = out;
      this.tint = tint;
   }

   private static int blend(int a, int b, float f) {
      int rgb = 0;

      for (int i = 0; i <= 16; i += 8) {
         rgb |= Math.round((a >> i & 0xFF) * (1.0F - f) + (b >> i & 0xFF) * f) << i;
      }

      return rgb;
   }

   private void point(float angle, float radius, float y, int color) {
      this.out
         .vertex(this.pose, radius * (float)Math.cos(angle), y, radius * (float)Math.sin(angle))
         .color(0xFF000000 | color)
         .texture(0.5F, 0.5F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(this.pose, 0.0F, 1.0F, 0.0F);
   }

   private void band(float r, float h, float R, float H, int a, int b, float start, float span, int n) {
      for (int i = 0; i < n; i++) {
         float u = start + span * i / n;
         float v = start + span * (i + 1) / n;
         this.point(u, r, h, a);
         this.point(v, r, h, a);
         this.point(v, R, H, b);
         this.point(u, R, H, b);
      }
   }

   private void ring(float r, float R, int a, int b) {
      this.band(r, 0.0F, R, 0.0F, a, b, 0.0F, (float) (Math.PI * 2), 96);
   }

   static void draw(Entry p, VertexConsumer v, int tint, float jump, float t, float scale) {
      new Stage(p, v, tint).draw(jump, t, scale);
   }

   private void draw(float jump, float t, float scale) {
      int core = 16449535;
      int cyan = 1698559;
      int steel = 6321557;
      int shadow = blend(3579840, core, jump * 0.9F);
      float foot = 0.28F * scale;
      this.ring(0.0F, foot, shadow, blend(shadow, core, 0.38F));
      this.ring(foot, 0.59F * scale, blend(shadow, core, 0.38F), core);
      this.ring(0.59F * scale, 1.14F, core, 14548991);
      this.ring(1.14F, 1.24F, 14548991, cyan);
      this.ring(1.24F, 1.28F, cyan, 1994650);
      this.band(1.28F, 0.0F, 1.36F, 0.06F, 2307408, steel, 0.0F, (float) (Math.PI * 2), 96);
      this.band(1.36F, 0.06F, 1.42F, 0.065F, 16777215, cyan, 0.0F, (float) (Math.PI * 2), 96);
      this.band(1.42F, 0.065F, 1.68F, 0.05F, 3688809, 1582649, 0.0F, (float) (Math.PI * 2), 96);
      this.band(1.68F, 0.05F, 1.71F, 0.0F, steel, 1648185, 0.0F, (float) (Math.PI * 2), 96);
      this.band(1.71F, 0.0F, 1.68F, -0.19F, 3428197, 1056053, 0.0F, (float) (Math.PI * 2), 96);
      this.band(1.68F, -0.19F, 1.55F, -0.22F, cyan, steel, 0.0F, (float) (Math.PI * 2), 96);

      for (int i = 0; i < 20; i++) {
         float a = i * (float) (Math.PI * 2) / 20.0F;
         this.band(1.46F, 0.07F, 1.66F, 0.06F, 8623788, 4347249, a, 0.285F, 5);
         this.band(1.49F, 0.08F, 1.53F, 0.08F, 1652308, 1452354, a + 0.04F, 0.04F, 1);
         if (i % 2 == 0) {
            this.band(1.7F, -0.04F, 1.71F, -0.11F, core, cyan, a, 0.17F, 4);
         }
      }
   }

   static void glow(Entry p, VertexConsumer v, float t) {
      for (int i = 0; i < 24; i++) {
         float x = i / 12.0F - 1.0F;
         float z = x + 0.083333F;
         int a = (int)((1.0F - x * x) * (125.0 + 18.0 * Math.sin(t * 3.0F + i)));
         int b = (int)((1.0F - z * z) * (125.0 + 18.0 * Math.sin(t * 3.0F + i + 1.0F)));
         ray(p, v, x, 0.0F, a);
         ray(p, v, z, 0.0F, b);
         ray(p, v, z, 1.55F, 0);
         ray(p, v, x, 1.55F, 0);
      }
   }

   private static void ray(Entry p, VertexConsumer v, float x, float y, int a) {
      v.vertex(p, x * (1.16F - y * 0.15F), y, 0.28F)
         .color(14, 222, 255, a)
         .texture(0.5F, 0.5F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(p, 0.0F, 1.0F, 0.0F);
   }
}
