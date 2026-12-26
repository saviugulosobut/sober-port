package dev.sober.gui;

import dev.sober.compat.Gui2D;
import java.util.Arrays;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

final class GuiQuads {
   private float[] xy = new float[128];
   private float[] uv = new float[128];
   private int[] colors = new int[64];
   private int count;

   GuiQuads reset() {
      this.count = 0;
      return this;
   }

   void quad(float[] var1, float[] var2, int[] var3) {
      if (this.count * 8 + 8 > this.xy.length) {
         this.xy = Arrays.copyOf(this.xy, this.xy.length * 2);
         this.uv = Arrays.copyOf(this.uv, this.uv.length * 2);
         this.colors = Arrays.copyOf(this.colors, this.colors.length * 2);
      }

      float var4 = 0.0F;

      for (int var5 = 0; var5 < 4; var5++) {
         int var6 = (var5 + 1) % 4;
         var4 += var1[var5 * 2] * var1[var6 * 2 + 1] - var1[var6 * 2] * var1[var5 * 2 + 1];
      }

      int[] var9 = var4 > 0.0F ? new int[]{0, 3, 2, 1} : new int[]{0, 1, 2, 3};

      for (int var10 = 0; var10 < 4; var10++) {
         int var7 = var9[var10];
         int var8 = this.count * 8 + var10 * 2;
         this.xy[var8] = var1[var7 * 2];
         this.xy[var8 + 1] = var1[var7 * 2 + 1];
         this.uv[var8] = var2[var7 * 2];
         this.uv[var8 + 1] = var2[var7 * 2 + 1];
         this.colors[this.count * 4 + var10] = var3[var7];
      }

      this.count++;
   }

   void submit(DrawContext context, Identifier texture) {
      if (this.count == 0) {
         return;
      }

      Matrix4f m = context.getMatrices().peek().getPositionMatrix();
      BufferBuilder b = Gui2D.iniciarTextura(context, texture);

      for (int q = 0; q < this.count; q++) {
         for (int v = 0; v < 4; v++) {
            int o = q * 8 + v * 2;
            b.vertex(m, this.xy[o], this.xy[o + 1], 0.0F).texture(this.uv[o], this.uv[o + 1]).color(this.colors[q * 4 + v]);
         }
      }

      Gui2D.terminar(b);
      this.count = 0;
   }
}
