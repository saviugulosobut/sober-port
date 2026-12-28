package dev.sober.gui;

import dev.sober.compat.Gui2D;
import dev.sober.compat.Sombreadores;
import dev.sober.compat.gpu.RenderPipeline;
import java.util.Arrays;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

final class GuiBatch {
   private int[] xy = new int[64];
   private float[] uv = new float[64];
   private int[] colors = new int[16];
   private int count;

   GuiBatch reset() {
      this.count = 0;
      return this;
   }

   void fill(int var1, int var2, int var3, int var4) {
      this.quad(Math.min(var1, var3), Math.min(var2, var4), Math.max(var1, var3), Math.max(var2, var4), 0.0F, 0.0F, 0.0F, 0.0F);
   }

   void quad(int var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8) {
      this.quad(var1, var2, var3, var4, var5, var6, var7, var8, 0);
   }

   void quad(int var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8, int var9) {
      if (var3 > var1 && var4 > var2) {
         if (this.count * 4 + 4 > this.xy.length) {
            this.xy = Arrays.copyOf(this.xy, this.xy.length * 2);
            this.uv = Arrays.copyOf(this.uv, this.uv.length * 2);
         }

         if (this.count + 1 > this.colors.length) {
            this.colors = Arrays.copyOf(this.colors, this.colors.length * 2);
         }

         int var10 = this.count * 4;
         this.xy[var10] = var1;
         this.xy[var10 + 1] = var2;
         this.xy[var10 + 2] = var3;
         this.xy[var10 + 3] = var4;
         this.uv[var10] = var5;
         this.uv[var10 + 1] = var6;
         this.uv[var10 + 2] = var7;
         this.uv[var10 + 3] = var8;
         this.colors[this.count] = var9;
         this.count++;
      }
   }

   void submitColored(DrawContext context, int color) {
      this.submit(context, null, color, null);
   }

   void submitTextured(DrawContext context, Identifier texture, int color) {
      this.submit(context, texture, color, null);
   }

   /** Usado pelo SdfText: na 1.21.1 o pipeline vira o shader sober:sdf_text. */
   void submitTextured(DrawContext context, RenderPipeline pipeline, Identifier texture, int color) {
      this.submit(context, texture, color, Sombreadores::sdfTexto);
   }

   void submitSdf(DrawContext context, Identifier texture, int color) {
      this.submit(context, texture, color, Sombreadores::sdf);
   }

   void submitShader(DrawContext context, java.util.function.Supplier<net.minecraft.client.gl.ShaderProgram> shader, Identifier texture, int color) {
      this.submit(context, texture, color, shader);
   }

   private void submit(DrawContext context, Identifier texture, int color, java.util.function.Supplier<net.minecraft.client.gl.ShaderProgram> shader) {
      if (this.count == 0) {
         return;
      }

      Matrix4f m = context.getMatrices().peek().getPositionMatrix();
      BufferBuilder b = texture == null ? Gui2D.iniciarCor(context) : Gui2D.iniciarTextura(context, texture);
      if (shader != null) {
         com.mojang.blaze3d.systems.RenderSystem.setShader(shader);
      }

      for (int i = 0; i < this.count; i++) {
         int o = i * 4;
         float x0 = this.xy[o];
         float y0 = this.xy[o + 1];
         float x1 = this.xy[o + 2];
         float y1 = this.xy[o + 3];
         int c = this.colors[i] == 0 ? color : this.colors[i];
         if (texture == null) {
            b.vertex(m, x0, y0, 0.0F).color(c);
            b.vertex(m, x0, y1, 0.0F).color(c);
            b.vertex(m, x1, y1, 0.0F).color(c);
            b.vertex(m, x1, y0, 0.0F).color(c);
         } else {
            b.vertex(m, x0, y0, 0.0F).texture(this.uv[o], this.uv[o + 1]).color(c);
            b.vertex(m, x0, y1, 0.0F).texture(this.uv[o], this.uv[o + 3]).color(c);
            b.vertex(m, x1, y1, 0.0F).texture(this.uv[o + 2], this.uv[o + 3]).color(c);
            b.vertex(m, x1, y0, 0.0F).texture(this.uv[o + 2], this.uv[o + 1]).color(c);
         }
      }

      Gui2D.terminar(b);
      this.count = 0;
   }
}
