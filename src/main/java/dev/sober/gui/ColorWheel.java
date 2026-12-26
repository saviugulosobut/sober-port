package dev.sober.gui;

import dev.sober.render.Color;
import net.minecraft.class_10799;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;

public final class ColorWheel {
   private static final Identifier TEXTURE = Identifier.of("sober", "dynamic/color_wheel");
   private static final int SIZE = 256;
   private static boolean created;

   private ColorWheel() {
   }

   private static void ensureCreated() {
      if (!created) {
         created = true;
         NativeImage var0 = new NativeImage(256, 256, false);
         float var1 = 128.0F;
         float var2 = 126.0F;

         for (int var3 = 0; var3 < 256; var3++) {
            for (int var4 = 0; var4 < 256; var4++) {
               float var5 = var3 + 0.5F - var1;
               float var6 = var4 + 0.5F - var1;
               float var7 = (float)Math.sqrt(var5 * var5 + var6 * var6);
               if (var7 > var2 + 1.5F) {
                  dev.sober.compat.Imagem.gravarArgb(var0, var3, var4, 0);
               } else {
                  float var8 = (float)((Math.atan2(var6, var5) / (Math.PI * 2) + 1.0) % 1.0);
                  float var9 = Math.min(1.0F, var7 / var2);
                  float var10 = Math.max(0.0F, Math.min(1.0F, (var2 + 1.5F - var7) / 2.0F));
                  Color var11 = Color.fromHsv(var8, var9, 1.0F, Math.round(255.0F * var10));
                  dev.sober.compat.Imagem.gravarArgb(var0, var3, var4, var11.packed());
               }
            }
         }

         Smooth.register(TEXTURE, var0);
      }
   }

   public static void draw(DrawContext var0, int var1, int var2, int var3, float var4, float var5) {
      ensureCreated();
      int var6 = Math.round(255.0F * Math.max(0.15F, var4));
      int var7 = Math.round(255.0F * var5) << 24 | var6 << 16 | var6 << 8 | var6;
      dev.sober.compat.Gui2D.textura(var0, TEXTURE, var1, var2, 0.0F, 0.0F, var3, var3, 256, 256, 256, 256, var7);
   }

   public static float[] pick(double var0, double var2, int var4, int var5, int var6) {
      double var7 = var6 / 2.0;
      double var9 = var0 - (var4 + var7);
      double var11 = var2 - (var5 + var7);
      double var13 = Math.min(var7, Math.sqrt(var9 * var9 + var11 * var11));
      float var15 = (float)((Math.atan2(var11, var9) / (Math.PI * 2) + 1.0) % 1.0);
      float var16 = (float)(var13 / var7);
      return new float[]{var15, var16};
   }
}
