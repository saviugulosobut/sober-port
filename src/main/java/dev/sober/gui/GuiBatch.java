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

final class GuiBatch {
   private int[] xy = new int[64];
   private float[] uv = new float[64];
   private int[] colors = new int[16];
   private boolean tinted;
   private int count;
   private int minX;
   private int minY;
   private int maxX;
   private int maxY;

   GuiBatch reset() {
      this.count = 0;
      this.tinted = false;
      this.minX = this.minY = Integer.MAX_VALUE;
      this.maxX = this.maxY = Integer.MIN_VALUE;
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
         if (var9 != 0) {
            this.tinted = true;
         }

         this.count++;
         this.minX = Math.min(this.minX, var1);
         this.minY = Math.min(this.minY, var2);
         this.maxX = Math.max(this.maxX, var3);
         this.maxY = Math.max(this.maxY, var4);
      }
   }

   void submitColored(DrawContext var1, RenderPipeline var2, int var3) {
      this.submit(var1, var2, class_11231.method_70899(), false, var3);
   }

   void submitTextured(DrawContext var1, RenderPipeline var2, Identifier var3, int var4) {
      if (this.count != 0) {
         AbstractTexture var5 = MinecraftClient.getInstance().getTextureManager().getTexture(var3);
         this.submit(var1, var2, class_11231.method_70900(var5.method_71659(), var5.method_75484()), true, var4);
      }
   }

   private void submit(DrawContext var1, RenderPipeline var2, class_11231 var3, boolean var4, int var5) {
      if (this.count != 0) {
         Matrix3x2f var6 = dev.sober.compat.Matriz2D.of(var1).copia();
         ScreenRect var7 = var1.scissorStack.method_70863();
         ScreenRect var8 = new ScreenRect(this.minX, this.minY, this.maxX - this.minX, this.maxY - this.minY).method_71523(var6);
         ScreenRect var9 = var7 != null ? var7.intersection(var8) : var8;
         int[] var10 = null;
         if (this.tinted) {
            var10 = Arrays.copyOf(this.colors, this.count);

            for (int var11 = 0; var11 < this.count; var11++) {
               if (var10[var11] == 0) {
                  var10[var11] = var5;
               }
            }
         }

         var1.field_59826
            .method_70919(
               new GuiBatch.Element(
                  var2,
                  var3,
                  var6,
                  Arrays.copyOf(this.xy, this.count * 4),
                  var4 ? Arrays.copyOf(this.uv, this.count * 4) : null,
                  var10,
                  this.count,
                  var5,
                  var7,
                  var9
               )
            );
         this.count = 0;
      }
   }

   private record Element(
      RenderPipeline pipeline,
      class_11231 textureSetup,
      Matrix3x2f pose,
      int[] xy,
      float[] uv,
      int[] colors,
      int quads,
      int color,
      ScreenRect scissorArea,
      ScreenRect bounds
   ) implements class_11244 {
      public void method_70917(VertexConsumer var1) {
         for (int var2 = 0; var2 < this.quads; var2++) {
            int var3 = var2 * 4;
            float var4 = this.xy[var3];
            float var5 = this.xy[var3 + 1];
            float var6 = this.xy[var3 + 2];
            float var7 = this.xy[var3 + 3];
            int var8 = this.colors == null ? this.color : this.colors[var2];
            if (this.uv == null) {
               var1.method_70815(this.pose, var4, var5).color(var8);
               var1.method_70815(this.pose, var4, var7).color(var8);
               var1.method_70815(this.pose, var6, var7).color(var8);
               var1.method_70815(this.pose, var6, var5).color(var8);
            } else {
               float var9 = this.uv[var3];
               float var10 = this.uv[var3 + 1];
               float var11 = this.uv[var3 + 2];
               float var12 = this.uv[var3 + 3];
               var1.method_70815(this.pose, var4, var5).texture(var9, var10).color(var8);
               var1.method_70815(this.pose, var4, var7).texture(var9, var12).color(var8);
               var1.method_70815(this.pose, var6, var7).texture(var11, var12).color(var8);
               var1.method_70815(this.pose, var6, var5).texture(var11, var10).color(var8);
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
