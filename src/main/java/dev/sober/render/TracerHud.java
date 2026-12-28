package dev.sober.render;

import dev.sober.gui.Smooth;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;

public final class TracerHud {
   private static final List<double[]> TARGETS = new ArrayList<>();

   private TracerHud() {
   }

   public static synchronized void add(double var0, double var2, double var4, int var6, float var7) {
      if (TARGETS.size() < 512) {
         TARGETS.add(new double[]{var0, var2, var4, var6, var7});
      }
   }

   public static synchronized void render(DrawContext var0) {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (!TARGETS.isEmpty() && var1.player != null) {
         Camera var2 = var1.gameRenderer.getCamera();
         Vec3d var3 = var2.getPos();
         Vec3d var4 = Vec3d.fromPolar(var2.getPitch(), var2.getYaw());
         float var5 = var0.getScaledWindowWidth();
         float var6 = var0.getScaledWindowHeight();
         float var7 = var5 / 2.0F;
         float var8 = var6 / 2.0F;

         for (double[] var10 : TARGETS) {
            Vec3d var11 = new Vec3d(var10[0], var10[1], var10[2]);
            Vec3d var12 = var11.subtract(var3);
            double var13 = var12.length();
            boolean var15 = var12.dotProduct(var4) <= 0.05;
            float var16;
            float var17;
            if (!var15) {
               Vec3d var18 = dev.sober.compat.Projecao.projetar(var11);
               var16 = (float)(var18.x + 1.0) * 0.5F * var5;
               var17 = (float)(1.0 - var18.y) * 0.5F * var6;
            } else {
               Vec3d var35 = dev.sober.compat.Projecao.projetar(var3.subtract(var12));
               var16 = var5 - (float)(var35.x + 1.0) * 0.5F * var5;
               var17 = var6 - (float)(1.0 - var35.y) * 0.5F * var6;
            }

            int var36 = (int)((long)var10[3]);
            int var19 = var36 >>> 24;
            int var20 = var36 & 16777215;
            float var21 = var16 - var7;
            float var22 = var17 - var8;
            float var23 = (float)Math.sqrt(var21 * var21 + var22 * var22);
            if (!(var23 < 2.0F)) {
               if (var15 || var16 < 6.0F || var17 < 6.0F || var16 > var5 - 6.0F || var17 > var6 - 6.0F) {
                  float var24 = Math.min(
                     Math.abs((var21 > 0.0F ? var5 - 10.0F - var7 : var7 - 10.0F) / var21),
                     Math.abs((var22 > 0.0F ? var6 - 10.0F - var8 : var8 - 10.0F) / var22)
                  );
                  var16 = var7 + var21 * var24;
                  var17 = var8 + var22 * var24;
                  var21 = var16 - var7;
                  var22 = var17 - var8;
                  var23 = (float)Math.sqrt(var21 * var21 + var22 * var22);
               }

               float var37 = 1.0F / (int)var1.getWindow().getScaleFactor() * Math.max(1.0F, (float)var10[4]);
               byte var25 = 10;
               float[] var26 = new float[var25];
               float[] var27 = new float[var25];
               float[] var28 = new float[var25];
               int[] var29 = new int[var25];

               for (int var30 = 0; var30 < var25; var30++) {
                  float var31 = (float)var30 / (var25 - 1);
                  float var32 = 2.0F / var23 + (1.0F - 2.0F / var23) * var31;
                  var26[var30] = var7 + var21 * var32;
                  var27[var30] = var8 + var22 * var32;
                  var28[var30] = var37;
                  var29[var30] = var19 << 24 | var20;
               }

               Smooth.polyline(var0, var26, var27, var28, var29, var25);
            }
         }

         TARGETS.clear();
      } else {
         TARGETS.clear();
      }
   }
}
