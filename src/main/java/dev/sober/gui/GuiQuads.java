package dev.sober.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Arrays;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;

final class GuiQuads {
   private float[] xy = new float[128];
   private float[] uv = new float[128];
   private int[] colors = new int[64];
   private int count;
   private float minX;
   private float minY;
   private float maxX;
   private float maxY;

   GuiQuads reset() {
      this.count = 0;
      this.minX = this.minY = Float.MAX_VALUE;
      this.maxX = this.maxY = -Float.MAX_VALUE;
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
         this.minX = Math.min(this.minX, this.xy[var8]);
         this.minY = Math.min(this.minY, this.xy[var8 + 1]);
         this.maxX = Math.max(this.maxX, this.xy[var8]);
         this.maxY = Math.max(this.maxY, this.xy[var8 + 1]);
      }

      this.count++;
   }

   void submit(DrawContext var1, RenderPipeline var2, Identifier var3) {
      if (this.count != 0) {
         AbstractTexture var4 = MinecraftClient.getInstance().getTextureManager().getTexture(var3);
         Matrix3x2f var5 = dev.sober.compat.Matriz2D.of(var1).copia();
         ScreenRect var6 = var1.scissorStack.method_70863();
         int var7 = (int)Math.floor(this.minX);
         int var8 = (int)Math.floor(this.minY);
         ScreenRect var9 = new ScreenRect(var7, var8, Math.max(1, (int)Math.ceil(this.maxX) - var7), Math.max(1, (int)Math.ceil(this.maxY) - var8))
            .method_71523(var5);
         ScreenRect var10 = var6 != null ? var6.intersection(var9) : var9;
         var1.field_59826
            .method_70919(
               new GuiQuads.Element(
                  var2,
                  class_11231.method_70900(var4.method_71659(), var4.method_75484()),
                  var5,
                  Arrays.copyOf(this.xy, this.count * 8),
                  Arrays.copyOf(this.uv, this.count * 8),
                  Arrays.copyOf(this.colors, this.count * 4),
                  this.count,
                  var6,
                  var10
               )
            );
         this.count = 0;
      }
   }

   private record Element(
      RenderPipeline pipeline,
      class_11231 textureSetup,
      Matrix3x2f pose,
      float[] xy,
      float[] uv,
      int[] colors,
      int quads,
      ScreenRect scissorArea,
      ScreenRect bounds
   ) implements class_11244 {
      public void method_70917(VertexConsumer var1) {
         for (int var2 = 0; var2 < this.quads; var2++) {
            for (int var3 = 0; var3 < 4; var3++) {
               int var4 = var2 * 8 + var3 * 2;
               var1.method_70815(this.pose, this.xy[var4], this.xy[var4 + 1]).texture(this.uv[var4], this.uv[var4 + 1]).color(this.colors[var2 * 4 + var3]);
            }
         }
      }

      public RenderPipeline comp_4055() {
         return this.pipeline;
      }

      public class_11231 comp_4056() {
         return this.textureSetup;
      }

      public ScreenRect comp_4069() {
         return this.scissorArea;
      }

      public ScreenRect comp_4274() {
         return this.bounds;
      }
   }
}
