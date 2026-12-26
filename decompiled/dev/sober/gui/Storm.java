package dev.sober.gui;

import net.minecraft.client.gui.DrawContext;

final class Storm {
   static void draw(DrawContext var0, int var1, int var2, int var3, int var4, float var5, double var6) {
      float var8 = Math.min(var3 / 672.0F, var4 / 314.0F);
      double var9 = var6 % 3.7;
      if (var9 < 1.45) {
         float var11 = (float)(var9 / 1.45);
         float var12 = var5 * (float)Math.sin(var11 * Math.PI);
         float var13 = var1 + var3 * (0.86F - 0.42F * var11);
         float var14 = var2 + var4 * (0.105F + 0.18F * var11);

         for (int var15 = 0; var15 < 14; var15++) {
            float var16 = var15 / 14.0F;
            Smooth.polygon(
               var0,
               new float[]{
                  var13 + var15 * 4 * var8,
                  var14 - var15 * 1.6F * var8,
                  var13 + (var15 + 1) * 4 * var8,
                  var14 - (var15 + 1) * 1.6F * var8,
                  var13 + (var15 + 1) * 4 * var8,
                  var14 - (var15 + 1) * 1.6F * var8 + var8 * (1.0F - var16),
                  var13 + var15 * 4 * var8,
                  var14 - var15 * 1.6F * var8 + var8 * (1.0F - var16)
               },
               Silver.white(180.0F * var12 * (1.0F - var16) * (1.0F - var16))
            );
         }

         Smooth.softDot(var0, var13, var14, 5.0F * var8, Silver.white(100.0F * var12));
         Smooth.softDot(var0, var13, var14, 1.7F * var8, Silver.white(245.0F * var12));
      }

      double var17 = (var6 + 4.8) % 7.6;
      if (!(var17 > 0.85)) {
         float var18 = var5 * (float)(Math.min(1.0, var17 * 22.0) * Math.pow(1.0 - var17 / 0.85, 2.0));
         int var19 = (int)((var6 + 4.8) / 7.6);
         float var20 = var1 + var3 * (var19 % 2 == 0 ? 0.822F : 0.54F);
         float var21 = var2 + var4 * 0.055F;
         Smooth.softDot(var0, var20, var21, 15.0F * var8, Silver.white(38.0F * var18));
         bolt(var0, var20, var21, var8, var18, var19, 16, -1.2F);
      }
   }

   static void bolt(DrawContext var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7) {
      for (int var8 = 0; var8 < var6; var8++) {
         float var9 = var1 + var3 * (var7 + 3.6F * (float)Math.sin(var8 * 14.65 + var5 * 5.1));
         float var10 = var2 + var3 * 3.2F;
         float var11 = 1.0F - (float)var8 / var6;

         for (int var12 = 1; var12 <= 2; var12++) {
            float var13 = var3 * (0.22F + 0.38F * var11) * var12 * var12;
            Smooth.polygon(
               var0,
               new float[]{var1 - var13, var2, var1 + var13, var2, var9 + var13, var10, var9 - var13, var10},
               Silver.white(var4 * var11 * (var12 == 1 ? 160 : 24))
            );
         }

         if (var6 == 16 && (var8 == 3 || var8 == 8)) {
            bolt(var0, var9, var10, var3, var4 * 0.65F, var5 + var8, 6, 3.0F);
         }

         var1 = var9;
         var2 = var10;
      }
   }
}
