package dev.sober.render;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.NativeImage;

public final class Glow {
   public static final int DOT = 0;
   public static final int SPARK = 1;
   public static final int RIBBON = 2;
   public static final int RING = 3;
   public static final int PUFF = 4;
   public static final int FLAKE = 5;
   private static final int SIZE = 128;
   public static float body;
   public static float lightScale = 1.0F;
   private static float pass = 1.0F;
   private static boolean tintPass;

   private Glow() {
   }

   static NativeImage texture(String var0) {
      NativeImage var1 = new NativeImage(128, 128, false);

      for (int var2 = 0; var2 < 128; var2++) {
         for (int var3 = 0; var3 < 128; var3++) {
            double var4 = (var3 + 0.5) / 128.0 * 2.0 - 1.0;
            double var6 = (var2 + 0.5) / 128.0 * 2.0 - 1.0;
            double var8 = Math.sqrt(var4 * var4 + var6 * var6);

            int var12 = (int)Math.round(
               Math.max(
                     0.0,
                     Math.min(
                        1.0,
                        switch (var0) {
                           case "dot" -> (Math.exp(-var8 * var8 * 9.0) * 0.75 + Math.exp(-var8 * var8 * 40.0) * 0.6 + Math.exp(-var8 * var8 * 3.2) * 0.22)
                              * edge(var8);
                           case "spark" -> {
                              double var41 = Math.abs(var4);
                              double var42 = Math.abs(var6);
                              double var18 = Math.exp(-var41 * 26.0) * Math.exp(-var42 * 3.2) + Math.exp(-var42 * 26.0) * Math.exp(-var41 * 3.2);
                              yield (var18 * 0.9 + Math.exp(-var8 * var8 * 60.0) * 0.9 + Math.exp(-var8 * var8 * 9.0) * 0.3) * edge(var8);
                           }
                           case "ribbon" -> {
                              double var40 = Math.abs(var6);
                              double var37 = Math.exp(-var40 * var40 * 7.0) * 0.55 + Math.exp(-var40 * var40 * 60.0) * 0.6;
                              yield var37 * Math.min(1.0, (1.0 - var40) * 6.0);
                           }
                           case "ring" -> {
                              double var39 = var8 - 0.78;
                              yield (Math.exp(-var39 * var39 * 900.0) * 0.95 + Math.exp(-var39 * var39 * 90.0) * 0.4 + (var8 < 0.78 ? 0.06 * var8 : 0.0))
                                 * edge(var8);
                           }
                           case "flake" -> {
                              double var38 = 9.0;

                              for (int var16 = 0; var16 < 6; var16++) {
                                 double var17 = var16 * Math.PI / 3.0;
                                 double var19 = Math.cos(var17);
                                 double var21 = Math.sin(var17);
                                 var38 = Math.min(var38, segment(var4, var6, 0.0, 0.0, var19 * 0.86, var21 * 0.86));

                                 for (double var26 : new double[]{0.42, 0.64}) {
                                    double var28 = var19 * var26;
                                    double var30 = var21 * var26;
                                    double var32 = var26 < 0.5 ? 0.24 : 0.16;

                                    for (byte var34 = -1; var34 <= 1; var34 += 2) {
                                       double var35 = var17 + var34 * Math.PI / 4.0;
                                       var38 = Math.min(
                                          var38, segment(var4, var6, var28, var30, var28 + Math.cos(var35) * var32, var30 + Math.sin(var35) * var32)
                                       );
                                    }
                                 }
                              }

                              yield (Math.exp(-var38 * var38 / 0.0012) * 0.95 + Math.exp(-var38 * var38 / 0.012) * 0.35 + Math.exp(-var8 * var8 * 12.0) * 0.25)
                                 * edge(var8);
                           }
                           default -> {
                              double var14 = 0.5
                                 + 0.25 * Math.sin(var4 * 7.1 + var6 * 3.3) * Math.sin(var6 * 5.7 - var4 * 2.1)
                                 + 0.12 * Math.sin(var4 * 17.0 + var6 * 13.0);
                              yield Math.exp(-var8 * var8 * 3.5) * (0.55 + 0.45 * var14) * edge(var8);
                           }
                        }
                     )
                  )
                  * 255.0
            );
            dev.sober.compat.Imagem.gravarArgb(var1, var3, var2, var12 << 24 | 16777215);
         }
      }

      return var1;
   }

   private static double segment(double var0, double var2, double var4, double var6, double var8, double var10) {
      double var12 = var8 - var4;
      double var14 = var10 - var6;
      double var16 = Math.max(0.0, Math.min(1.0, ((var0 - var4) * var12 + (var2 - var6) * var14) / (var12 * var12 + var14 * var14)));
      double var18 = var0 - var4 - var12 * var16;
      double var20 = var2 - var6 - var14 * var16;
      return Math.sqrt(var18 * var18 + var20 * var20);
   }

   private static double edge(double var0) {
      return var0 >= 1.0 ? 0.0 : Math.min(1.0, (1.0 - var0) * 8.0);
   }

   public static int argb(int var0, float var1) {
      int var2 = Math.round(Math.max(0.0F, Math.min(1.0F, var1)) * 255.0F);
      return var2 << 24 | var0 & 16777215;
   }

   public static int mix(int var0, int var1, float var2) {
      var2 = Math.max(0.0F, Math.min(1.0F, var2));
      int var3 = Math.round((var0 >> 16 & 0xFF) + ((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * var2);
      int var4 = Math.round((var0 >> 8 & 0xFF) + ((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * var2);
      int var5 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      int var6 = Math.round((var0 >>> 24) + ((var1 >>> 24) - (var0 >>> 24)) * var2);
      return var6 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   private static int fade(Render3D var0, int var1) {
      float var2 = var0.alpha() * pass;
      return var2 >= 1.0F ? var1 : Math.round((var1 >>> 24) * var2) << 24 | var1 & 16777215;
   }

   private static VertexConsumer buf(Render3D var0, int var1, boolean var2) {
      return var0.glow(var1, var2, tintPass);
   }

   private static void twice(Glow.Draw var0) {
      if (body > 0.0F) {
         tintPass = true;
         pass = body;

         try {
            var0.run();
         } finally {
            tintPass = false;
            pass = 1.0F;
         }
      }

      pass = lightScale;

      try {
         var0.run();
      } finally {
         pass = 1.0F;
      }
   }

   public static void sprite(Render3D var0, int var1, double var2, double var4, double var6, double var8, double var10, int var12, boolean var13) {
      twice(() -> sprite0(var0, var1, var2, var4, var6, var8, var10, var12, var13));
   }

   private static void sprite0(Render3D var0, int var1, double var2, double var4, double var6, double var8, double var10, int var12, boolean var13) {
      var12 = fade(var0, var12);
      if (var12 >>> 24 != 0 && !(var8 <= 0.0)) {
         double[] var14 = var0.billboardBasis();
         double var15 = var8 / 2.0;
         double var17 = Math.cos(var10) * var15;
         double var19 = Math.sin(var10) * var15;
         VertexConsumer var21 = buf(var0, var1, var13);
         float var22 = (float)(var2 - var0.camX());
         float var23 = (float)(var4 - var0.camY());
         float var24 = (float)(var6 - var0.camZ());
         corner(var21, var14, var22, var23, var24, -var17 + var19, -var19 - var17, 0.0F, 1.0F, var12);
         corner(var21, var14, var22, var23, var24, -var17 - var19, -var19 + var17, 0.0F, 0.0F, var12);
         corner(var21, var14, var22, var23, var24, var17 - var19, var19 + var17, 1.0F, 0.0F, var12);
         corner(var21, var14, var22, var23, var24, var17 + var19, var19 - var17, 1.0F, 1.0F, var12);
      }
   }

   private static void corner(
      VertexConsumer var0, double[] var1, float var2, float var3, float var4, double var5, double var7, float var9, float var10, int var11
   ) {
      var0.vertex(
            (float)(var2 + var1[0] * var5 + var1[3] * var7), (float)(var3 + var1[1] * var5 + var1[4] * var7), (float)(var4 + var1[2] * var5 + var1[5] * var7)
         )
         .texture(var9, var10)
         .color(var11);
   }

   public static void dot(Render3D var0, double var1, double var3, double var5, double var7, int var9) {
      sprite(var0, 0, var1, var3, var5, var7, 0.0, var9, false);
   }

   public static void flat(
      Render3D var0,
      int var1,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      int var22,
      boolean var23
   ) {
      twice(() -> flat0(var0, var1, var2, var4, var6, var8, var10, var12, var14, var16, var18, var20, var22, var23));
   }

   private static void flat0(
      Render3D var0,
      int var1,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      int var22,
      boolean var23
   ) {
      var22 = fade(var0, var22);
      if (var22 >>> 24 != 0 && !(var8 <= 0.0)) {
         double var24 = var8 / 2.0;
         VertexConsumer var26 = buf(var0, var1, var23);
         float var27 = (float)(var2 - var0.camX());
         float var28 = (float)(var4 - var0.camY());
         float var29 = (float)(var6 - var0.camZ());
         var26.vertex((float)(var27 + (-var10 - var16) * var24), (float)(var28 + (-var12 - var18) * var24), (float)(var29 + (-var14 - var20) * var24))
            .texture(0.0F, 0.0F)
            .color(var22);
         var26.vertex((float)(var27 + (-var10 + var16) * var24), (float)(var28 + (-var12 + var18) * var24), (float)(var29 + (-var14 + var20) * var24))
            .texture(0.0F, 1.0F)
            .color(var22);
         var26.vertex((float)(var27 + (var10 + var16) * var24), (float)(var28 + (var12 + var18) * var24), (float)(var29 + (var14 + var20) * var24))
            .texture(1.0F, 1.0F)
            .color(var22);
         var26.vertex((float)(var27 + (var10 - var16) * var24), (float)(var28 + (var12 - var18) * var24), (float)(var29 + (var14 - var20) * var24))
            .texture(1.0F, 0.0F)
            .color(var22);
      }
   }

   public static void floor(Render3D var0, int var1, double var2, double var4, double var6, double var8, double var10, int var12) {
      double var13 = Math.cos(var10);
      double var15 = Math.sin(var10);
      flat(var0, var1, var2, var4, var6, var8, var13, 0.0, var15, -var15, 0.0, var13, var12, false);
   }

   public static void mesh(Render3D var0, float[] var1, int[] var2, int var3, int[] var4, boolean var5) {
      twice(() -> mesh0(var0, var1, var2, var3, var4, var5));
   }

   private static void mesh0(Render3D var0, float[] var1, int[] var2, int var3, int[] var4, boolean var5) {
      if (var3 > 0) {
         VertexConsumer var6 = buf(var0, 2, var5);
         float var7 = (float)var0.camX();
         float var8 = (float)var0.camY();
         float var9 = (float)var0.camZ();

         for (int var10 = 0; var10 < var3; var10++) {
            int var11 = var10 * 4;
            int var12 = var2[var11];
            int var13 = var2[var11 + 1];
            int var14 = var2[var11 + 2];
            int var15 = var2[var11 + 3];
            int var16 = var4[var12];
            int var17 = var4[var13];
            int var18 = var4[var14];
            int var19 = var4[var15];
            if ((var16 | var17 | var18 | var19) >>> 24 != 0) {
               var6.vertex(var1[var12 * 3] - var7, var1[var12 * 3 + 1] - var8, var1[var12 * 3 + 2] - var9).texture(0.5F, 0.5F).color(fade(var0, var16));
               var6.vertex(var1[var13 * 3] - var7, var1[var13 * 3 + 1] - var8, var1[var13 * 3 + 2] - var9).texture(0.5F, 0.5F).color(fade(var0, var17));
               var6.vertex(var1[var14 * 3] - var7, var1[var14 * 3 + 1] - var8, var1[var14 * 3 + 2] - var9).texture(0.5F, 0.5F).color(fade(var0, var18));
               var6.vertex(var1[var15 * 3] - var7, var1[var15 * 3 + 1] - var8, var1[var15 * 3 + 2] - var9).texture(0.5F, 0.5F).color(fade(var0, var19));
            }
         }
      }
   }

   public static void segments(Render3D var0, float[] var1, float[] var2, int var3, int var4, float var5, float var6, boolean var7) {
      twice(() -> segments0(var0, var1, var2, var3, var4, var5, var6, var7, null, 1.0F));
   }

   public static void segments(Render3D var0, float[] var1, float[] var2, int var3, int var4, float[] var5, float var6, float var7, boolean var8) {
      twice(() -> segments0(var0, var1, var2, var3, var4, 0.0F, var7, var8, var5, var6));
   }

   private static void segments0(Render3D var0, float[] var1, float[] var2, int var3, int var4, float var5, float var6, boolean var7, float[] var8, float var9) {
      if (var3 > 0) {
         VertexConsumer var10 = buf(var0, 2, var7);
         double var11 = var0.camX();
         double var13 = var0.camY();
         double var15 = var0.camZ();

         for (int var17 = 0; var17 < var3; var17++) {
            float var18 = var2[var17];
            if (!(var18 <= 0.004F)) {
               int var19 = var17 * 6;
               float var20 = (float)(var1[var19] - var11);
               float var21 = (float)(var1[var19 + 1] - var13);
               float var22 = (float)(var1[var19 + 2] - var15);
               float var23 = (float)(var1[var19 + 3] - var11);
               float var24 = (float)(var1[var19 + 4] - var13);
               float var25 = (float)(var1[var19 + 5] - var15);
               float var26 = var23 - var20;
               float var27 = var24 - var21;
               float var28 = var25 - var22;
               float var29 = (var20 + var23) * 0.5F;
               float var30 = (var21 + var24) * 0.5F;
               float var31 = (var22 + var25) * 0.5F;
               float var32 = var27 * var31 - var28 * var30;
               float var33 = var28 * var29 - var26 * var31;
               float var34 = var26 * var30 - var27 * var29;
               float var35 = (float)Math.sqrt(var32 * var32 + var33 * var33 + var34 * var34);
               if (!(var35 < 1.0E-6F)) {
                  float var36 = (float)Math.sqrt(var29 * var29 + var30 * var30 + var31 * var31);
                  float var37 = ((var8 != null ? var8[var17] * var9 : var5) + var6 * var36) / 2.0F / var35;
                  var32 *= var37;
                  var33 *= var37;
                  var34 *= var37;
                  int var38 = fade(var0, Math.round(Math.max(0.0F, Math.min(1.0F, var18)) * 255.0F) << 24 | var4 & 16777215);
                  var10.vertex(var20 - var32, var21 - var33, var22 - var34).texture(0.5F, 0.0F).color(var38);
                  var10.vertex(var20 + var32, var21 + var33, var22 + var34).texture(0.5F, 1.0F).color(var38);
                  var10.vertex(var23 + var32, var24 + var33, var25 + var34).texture(0.5F, 1.0F).color(var38);
                  var10.vertex(var23 - var32, var24 - var33, var25 - var34).texture(0.5F, 0.0F).color(var38);
               }
            }
         }
      }
   }

   public static void ribbon(Render3D var0, double[] var1, int var2, float[] var3, int[] var4, boolean var5) {
      twice(() -> ribbon0(var0, var1, var2, var3, var4, var5));
   }

   private static void ribbon0(Render3D var0, double[] var1, int var2, float[] var3, int[] var4, boolean var5) {
      if (var2 >= 2) {
         VertexConsumer var6 = buf(var0, 2, var5);
         double var7 = var0.camX();
         double var9 = var0.camY();
         double var11 = var0.camZ();
         float[] var13 = new float[var2 * 3];

         for (int var14 = 0; var14 < var2; var14++) {
            int var15 = Math.max(0, var14 - 1);
            int var16 = Math.min(var2 - 1, var14 + 1);
            double var17 = var1[var16 * 3] - var1[var15 * 3];
            double var19 = var1[var16 * 3 + 1] - var1[var15 * 3 + 1];
            double var21 = var1[var16 * 3 + 2] - var1[var15 * 3 + 2];
            double var23 = var1[var14 * 3] - var7;
            double var25 = var1[var14 * 3 + 1] - var9;
            double var27 = var1[var14 * 3 + 2] - var11;
            double var29 = var19 * var27 - var21 * var25;
            double var31 = var21 * var23 - var17 * var27;
            double var33 = var17 * var25 - var19 * var23;
            double var35 = Math.sqrt(var29 * var29 + var31 * var31 + var33 * var33);
            if (var35 < 1.0E-9) {
               var29 = 0.0;
               var31 = 1.0;
               var33 = 0.0;
               var35 = 1.0;
            }

            double var37 = var3[var14] / 2.0 / var35;
            var13[var14 * 3] = (float)(var29 * var37);
            var13[var14 * 3 + 1] = (float)(var31 * var37);
            var13[var14 * 3 + 2] = (float)(var33 * var37);
         }

         for (int var39 = 0; var39 < var2 - 1; var39++) {
            int var40 = fade(var0, var4[var39]);
            int var41 = fade(var0, var4[var39 + 1]);
            if (var40 >>> 24 != 0 || var41 >>> 24 != 0) {
               float var42 = (float)(var1[var39 * 3] - var7);
               float var18 = (float)(var1[var39 * 3 + 1] - var9);
               float var43 = (float)(var1[var39 * 3 + 2] - var11);
               float var20 = (float)(var1[var39 * 3 + 3] - var7);
               float var44 = (float)(var1[var39 * 3 + 4] - var9);
               float var22 = (float)(var1[var39 * 3 + 5] - var11);
               int var45 = var39 + 1;
               var6.vertex(var42 - var13[var39 * 3], var18 - var13[var39 * 3 + 1], var43 - var13[var39 * 3 + 2]).texture(0.5F, 0.0F).color(var40);
               var6.vertex(var42 + var13[var39 * 3], var18 + var13[var39 * 3 + 1], var43 + var13[var39 * 3 + 2]).texture(0.5F, 1.0F).color(var40);
               var6.vertex(var20 + var13[var45 * 3], var44 + var13[var45 * 3 + 1], var22 + var13[var45 * 3 + 2]).texture(0.5F, 1.0F).color(var41);
               var6.vertex(var20 - var13[var45 * 3], var44 - var13[var45 * 3 + 1], var22 - var13[var45 * 3 + 2]).texture(0.5F, 0.0F).color(var41);
            }
         }
      }
   }

   public static void band(Render3D var0, double[] var1, int var2, double var3, double var5, double var7, float[] var9, int[] var10, boolean var11) {
      twice(() -> band0(var0, var1, var2, var3, var5, var7, var9, var10, var11));
   }

   private static void band0(Render3D var0, double[] var1, int var2, double var3, double var5, double var7, float[] var9, int[] var10, boolean var11) {
      if (var2 >= 2) {
         VertexConsumer var12 = buf(var0, 2, var11);
         double var13 = var0.camX();
         double var15 = var0.camY();
         double var17 = var0.camZ();

         for (int var19 = 0; var19 < var2 - 1; var19++) {
            int var20 = fade(var0, var10[var19]);
            int var21 = fade(var0, var10[var19 + 1]);
            if (var20 >>> 24 != 0 || var21 >>> 24 != 0) {
               float var22 = var9[var19] / 2.0F;
               float var23 = var9[var19 + 1] / 2.0F;
               float var24 = (float)(var1[var19 * 3] - var13);
               float var25 = (float)(var1[var19 * 3 + 1] - var15);
               float var26 = (float)(var1[var19 * 3 + 2] - var17);
               float var27 = (float)(var1[var19 * 3 + 3] - var13);
               float var28 = (float)(var1[var19 * 3 + 4] - var15);
               float var29 = (float)(var1[var19 * 3 + 5] - var17);
               var12.vertex((float)(var24 - var3 * var22), (float)(var25 - var5 * var22), (float)(var26 - var7 * var22)).texture(0.5F, 0.0F).color(var20);
               var12.vertex((float)(var24 + var3 * var22), (float)(var25 + var5 * var22), (float)(var26 + var7 * var22)).texture(0.5F, 1.0F).color(var20);
               var12.vertex((float)(var27 + var3 * var23), (float)(var28 + var5 * var23), (float)(var29 + var7 * var23)).texture(0.5F, 1.0F).color(var21);
               var12.vertex((float)(var27 - var3 * var23), (float)(var28 - var5 * var23), (float)(var29 - var7 * var23)).texture(0.5F, 0.0F).color(var21);
            }
         }
      }
   }

   public static void cube(Render3D var0, double var1, double var3, double var5, double var7, double var9, int var11, boolean var12) {
      double[][] var13 = new double[8][3];
      double var14 = Math.cos(var9);
      double var16 = Math.sin(var9);
      double var18 = Math.cos(var9 * 0.7 + 0.6);
      double var20 = Math.sin(var9 * 0.7 + 0.6);

      for (int var22 = 0; var22 < 8; var22++) {
         double var23 = (var22 & 1) == 0 ? -var7 : var7;
         double var25 = (var22 & 2) == 0 ? -var7 : var7;
         double var27 = (var22 & 4) == 0 ? -var7 : var7;
         double var29 = var23 * var14 - var27 * var16;
         double var31 = var23 * var16 + var27 * var14;
         double var33 = var25 * var18 - var31 * var20;
         double var35 = var25 * var20 + var31 * var18;
         var13[var22][0] = var1 + var29;
         var13[var22][1] = var3 + var33;
         var13[var22][2] = var5 + var35;
      }

      int[][] var37 = new int[][]{{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
      float[] var38 = new float[]{0.035F, 0.035F};
      int[] var24 = new int[]{var11, var11};
      double[] var39 = new double[6];

      for (int[] var41 : var37) {
         System.arraycopy(var13[var41[0]], 0, var39, 0, 3);
         System.arraycopy(var13[var41[1]], 0, var39, 3, 3);
         ribbon(var0, var39, 2, var38, var24, var12);
      }

      sprite(var0, 0, var1, var3, var5, var7 * 5.0, 0.0, argb(var11, (var11 >>> 24) / 255.0F * 0.35F), var12);
   }

   @FunctionalInterface
   private interface Draw {
      void run();
   }
}
