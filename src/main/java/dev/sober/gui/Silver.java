package dev.sober.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Silver {
   static final SharpTexture bg = new SharpTexture("textures/brand/eclipse.png");
   static final long start = System.nanoTime();
   static final SharpTexture mistA = new SharpTexture("textures/brand/veil0.png");
   static final SharpTexture mistB = new SharpTexture("textures/brand/veil1.png");
   static final SharpTexture stream = new SharpTexture("textures/brand/veil2.png");
   static final SharpTexture lake = new SharpTexture("textures/brand/valley.png");
   static final SharpTexture saturn = new SharpTexture("textures/brand/saturn.png");

   static double coord(double var0, Object var2, float var3) {
      return var2 == null ? var0 / var3 : var0;
   }

   static int minutes() {
      return (int)((System.nanoTime() - start) / 60000000000L);
   }

   static String elapsed() {
      int var0 = minutes();
      return var0 > 59 ? var0 / 60 + "h " + var0 % 60 + "m" : var0 + "m";
   }

   static int fps() {
      return MinecraftClient.getInstance().getCurrentFps();
   }

   static int align(int var0, float var1) {
      return Math.min(var0, Math.round(0.136F * var0 + 132.0F * var1));
   }

   static float scale(int var0, int var1) {
      return Math.min(var0 / 770.0F, var1 / 358.0F);
   }

   static void launch(DrawContext var0, int var1, int var2) {
      float var3 = 1.7768332F;
      float var4 = Math.max((float)var1, var2 * var3);
      float var5 = var4 / var3;
      bg.draw(var0, (var1 - var4) * 0.55F, (var2 - var5) * 0.25F, var4, var5, -1);
      motion(var0, (var1 - var4) * 0.55F, (var2 - var5) * 0.25F, var4 / 1672.0F, (System.nanoTime() - start) * 1.0E-9);
   }

   static int white(float var0) {
      return Math.min(255, Math.max(0, (int)var0)) << 24 | 16777215;
   }

   static double cycle(double var0) {
      return var0 - Math.floor(var0);
   }

   static void motion(DrawContext var0, float var1, float var2, float var3, double var4) {
      for (int var6 = 0; var6 < 5; var6++) {
         float var7 = (float)cycle(var4 * (0.009 + var6 * 0.0017) + var6 * 0.217);
         float var8 = 360.0F + var7 * 1460.0F;
         float var9 = 735 + 73 * (var6 % 3) + 18.0F * (float)Math.sin(var4 * 0.25 + var6);
         (var6 % 2 == 0 ? mistA : mistB)
            .draw(
               var0,
               var1 + (var8 - 310.0F) * var3,
               var2 + (var9 - 85.0F) * var3,
               620.0F * var3,
               182.0F * var3,
               white((float)(118.0 * Math.sin(Math.PI * var7)))
            );
      }

      mistB.draw(var0, var1 + (609.0F + 55.0F * (float)Math.sin(var4 * 0.13)) * var3, var2 + 522.0F * var3, 356.0F * var3, 121.0F * var3, 1660944383);

      for (int var20 = 0; var20 < 4; var20++) {
         double var24 = var4 * 0.235 + var20 * Math.PI / 2.0;

         for (int var29 = 0; var29 < 12; var29++) {
            double var10 = var24 - var29 * 0.009;
            double var12 = Math.cos(var10);
            double var14 = Math.sin(var10);
            float var16 = (float)(1196.0 + 429.0 * var12 + 19.0 * var14);
            float var17 = (float)(210.0 - 163.0 * var12 + 50.0 * var14);
            if ((!(var14 < 0.0) || !(var16 > 951.0F) || !(var16 < 1407.0F)) && (!(var16 > 1200.0F) || !(var16 < 1510.0F) || !(var17 > 135.0F))) {
               float var18 = var1 + var16 * var3;
               float var19 = var2 + var17 * var3;
               Smooth.softDot(var0, var18, var19, var3 * (var29 == 0 ? 6 : 2), white(220 - var29 * 17));
               if (var29 == 0) {
                  Smooth.softDot(var0, var18, var19, 16.0F * var3, 1778384895);
               }
            }
         }
      }

      for (int var21 = 0; var21 < 48; var21++) {
         double var25 = cycle(var21 * 0.61803399 + var4 * (0.59 + 0.039 * (var21 % 7)));
         float var30 = (float)(0.32 * var25 + 0.68 * var25 * var25);
         float var32 = 565.0F + 313.0F * var30;
         float var11 = 1252 + var21 * 23 % 57 - 12.0F * (float)(1.0 - Math.exp(-var30 * 15.0F)) + 2.0F * (float)Math.sin(var4 * 3.0 + var21);
         float var34 = (15.0F + 54.0F * var30) * (1.0F + var21 % 4 * 0.16F);
         stream.draw(
            var0,
            var1 + (var11 - 3.0F) * var3,
            var2 + (var32 - var34 * 0.5F) * var3,
            (5 + var21 % 5) * var3,
            var34 * var3,
            white((float)(166.0 * Math.sin(Math.PI * var25)))
         );
      }

      for (int var22 = 0; var22 < 17; var22++) {
         float var26 = (float)cycle(var4 * 0.54 + var22 * 0.371);
         Smooth.softDot(
            var0,
            var1 + (1267.0F + (var22 % 2 == 0 ? 1 : -1) * (15 + var22 * 3) * var26) * var3,
            var2 + (865.0F - 49.0F * var26 + 19.0F * var26 * var26) * var3,
            (6.0F + 20.0F * var26) * var3,
            white(97.0F * (1.0F - var26))
         );
      }

      for (int var23 = 0; var23 < 64; var23++) {
         float var27 = (float)cycle(var4 * (0.012 + 0.002 * (var23 % 6)) + var23 * 0.75487766);
         float var28 = var1 + var3 * (float)(1672.0 * cycle(var23 * 0.618034) + 19.0 * Math.sin(var4 * 0.29 + var23) + var27 * 23.0F);
         float var31 = var2 + 941.0F * var3 * (1.0F - var27);
         float var33 = (float)((85.0 + 56.0 * Math.sin(var4 * 0.71 + var23)) * Math.sin(var27 * Math.PI));
         Smooth.softDot(var0, var28, var31, var3 * (2 + var23 % 4), white(var33));
      }
   }

   static void card(DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      int var7 = Math.round(var1) + 3;
      int var8 = Math.round(var2) - 1;
      int var9 = Math.round(var3) - 6;
      float var10 = Math.max(var4, var5 * 0.55F);
      double var11 = System.nanoTime() * 1.0E-9;
      Smooth.rect(var0, var7, var8, var9, 26, 10, (int)(var6 * 82.0F) << 24 | 394760);
      Smooth.rect(var0, var7 + 1, var8 + 1, var9 - 2, 24, 9, white(var6 * (6.0F + var5 * 11.0F + var4 * 18.0F)));
      Smooth.outline(var0, var7, var8, var9, 26, 10, white(var6 * (28.0F + 48.0F * var5 + var4 * 99.0F)));
      Smooth.softDot(var0, var7 + 14, var8 + 13, 12.0F, white(var6 * (19.0F + var5 * 35.0F + var4 * 42.0F)));
      if (var10 > 0.02F) {
         float var13 = var7 + 14 + (var9 - 28) * (0.5F + 0.48F * (float)Math.sin(0.91 * var11 + var1 * 0.01 + var2 * 0.025));
         Smooth.softDot(var0, var13, var8 + 1, 8.0F, white(var6 * var10 * 78.0F));
         Smooth.rect(var0, (int)var13 - 7, var8, 14, 1, 0, white(var6 * var10 * 167.0F));
         Smooth.softDot(var0, var7 + var9 - 19, var8 + 13, 13.0F, 1459617791);
      }
   }

   static void landscape(DrawContext var0, int var1, int var2, float var3) {
      float var4 = Math.max(var1 / 1672.0F, var2 / 941.0F);
      lake.draw(var0, (var1 - 1672.0F * var4) / 2.0F, (var2 - 941.0F * var4) * 0.28F, 1672.0F * var4, 941.0F * var4, white(var3 * 255.0F));
      Smooth.rect(var0, 0, 0, var1, var2, 0, (int)(var3 * 91.0F) << 24 | 264208);
      double var5 = System.nanoTime() * 1.0E-9;

      for (int var7 = 0; var7 < 36; var7++) {
         float var8 = (float)cycle(var7 * 0.618 + var5 * (0.016 + var7 % 4 * 0.004));
         float var9 = (float)(0.025 + 0.16 * cycle(var7 * 0.4142) + 0.012 * Math.sin(var5 * 0.3 + var7));
         Smooth.softDot(
            var0,
            var1 * (var7 % 2 == 0 ? var9 : 1.0F - var9),
            var2 * (1.0F - var8),
            Math.max(1.0F, var4 * (3 + var7 % 4)),
            white((float)(var3 * 159.0F * Math.sin(Math.PI * var8)))
         );
      }
   }

   static void glass(DrawContext var0, int var1, int var2, int var3, int var4, float var5) {
      if (var3 >= 100 && var4 >= 80 && var5 > 0.0F) {
         sky(var0, var1, var2, var3, var4, var5, (System.nanoTime() - start) * 1.0E-9);
      }
   }

   static void sky(DrawContext var0, int var1, int var2, int var3, int var4, float var5, double var6) {
      float var8 = Math.min(var3 / 672.0F, var4 / 314.0F);

      for (int var9 = 0; var9 < 68; var9++) {
         float var10 = var1 + var3 * (0.045F + 0.91F * (float)cycle(var9 * 0.618034));
         float var11 = var2 + var4 * (0.05F + 0.9F * (float)cycle(var9 * 0.754878 + 0.15));
         float var12 = var5 * (float)(0.67 + 0.33 * Math.sin(var6 * (1.0 + var9 % 4 * 0.27) + var9 * 7.8));
         if (var10 > var1 + var3 * 0.29 && var11 > var2 + var4 * 0.28 && var11 < var2 + var4 * 0.92) {
            var12 *= 0.24F;
         }

         Smooth.softDot(var0, var10, var11, var8 * (var9 % 6 == 0 ? 3.0F : 1.4F), white(var12 * 214.0F));
         if (var9 % 9 == 0) {
            Smooth.softDot(var0, var10, var11, 6.0F * var8, white(var12 * 70.0F));
         }
      }

      float var18 = 45.0F * var8;
      float var19 = var1 + var3 * 0.175F;
      float var20 = var2 + var4 * 0.126F + 3.0F * var8 * (float)Math.sin(var6 * 0.44);
      saturn.draw(var0, var19 - var18, var20 - var18 * 7.0F / 12.0F, var18 * 2.0F, var18 * 7.0F / 6.0F, white(218.0F * var5));
      double var21 = var6 * 0.49;
      Smooth.softDot(
         var0,
         var19 + 36.0F * var8 * (float)Math.cos(var21),
         var20 + var8 * (float)(7.0 * Math.sin(var21) - 10.0 * Math.cos(var21)),
         3.0F * var8,
         white(224.0F * var5)
      );

      for (int var14 = 0; var14 < 5; var14++) {
         float var15 = (float)cycle(var6 * (0.019 + 0.004 * var14) + var14 * 0.371 + 0.18);
         float var16 = var1 + var3 * (0.032F + 0.55F * (var14 % 2 == 0 ? var15 : 1.0F - var15));
         float var17 = var2 + var4 * ((var14 % 2 == 0 ? 0.71F : 0.018F) + 0.026F * (float)Math.sin(var6 * 0.34 + var14));
         (var14 % 2 == 0 ? mistA : mistB)
            .draw(
               var0,
               var16,
               Math.max(var2 + 2.0F * var8, var17),
               var3 * 0.385F,
               var4 * 0.235F,
               white((float)(var5 * (var14 % 2 == 0 ? 166 : 113) * Math.sin(var15 * Math.PI)))
            );
      }

      float var22 = (float)(cycle((var6 + 0.28) / 4.6) * 3.6);
      if (var22 < 1.0F) {
         float var23 = var1 + var3 * (0.835F - 0.36F * var22);
         float var24 = var2 + var4 * (0.087F + 0.155F * var22);
         float var25 = var5 * (float)Math.sin(var22 * Math.PI);
         Smooth.polygon(
            var0, new float[]{var23, var24 - var8 * 0.65F, var23 + 68.0F * var8, var24 - 14.0F * var8, var23, var24 + var8 * 0.65F}, white(164.0F * var25)
         );
         Smooth.softDot(var0, var23, var24, 6.0F * var8, white(108.0F * var25));
         Smooth.softDot(var0, var23, var24, 2.0F * var8, white(255.0F * var25));
      }

      Storm.draw(var0, var1, var2, var3, var4, var5, var6);
   }
}
