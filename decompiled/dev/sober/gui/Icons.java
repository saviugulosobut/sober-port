package dev.sober.gui;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;

public final class Icons {
   private static final int SAMPLES = 5;
   private static final float UNITS = 12.0F;
   private static final Map<Integer, Identifier> CACHE = new HashMap<>();

   private Icons() {
   }

   public static void draw(DrawContext var0, Icons.Icon var1, int var2, int var3, int var4, int var5) {
      if (var5 >>> 24 != 0 && var4 > 0) {
         int var6 = Math.max(8, Math.min(256, (int)Math.ceil(var4 * Smooth.pixelScale())));
         Identifier var7 = CACHE.computeIfAbsent(var1.ordinal() * 1000 + var6, var2x -> build(var1, var6));
         var0.drawTexture(RenderPipelines.GUI_TEXTURED, var7, var2, var3, 0.0F, 0.0F, var4, var4, var6, var6, var6, var6, var5);
      }
   }

   private static Identifier build(Icons.Icon var0, int var1) {
      NativeImage var2 = new NativeImage(var1, var1, false);
      float var3 = 12.0F / var1;

      for (int var4 = 0; var4 < var1; var4++) {
         for (int var5 = 0; var5 < var1; var5++) {
            int var6 = 0;

            for (int var7 = 0; var7 < 5; var7++) {
               for (int var8 = 0; var8 < 5; var8++) {
                  float var9 = (var4 + (var7 + 0.5F) / 5.0F) * var3;
                  float var10 = (var5 + (var8 + 0.5F) / 5.0F) * var3;
                  if (distance(var0, var9, var10) <= 0.0F) {
                     var6++;
                  }
               }
            }

            var2.setColorArgb(var4, var5, Math.round(var6 * 255.0F / 25.0F) << 24 | 16777215);
         }
      }

      Identifier var11 = Identifier.of("sober", "dynamic/icon_" + var0.name().toLowerCase() + "_" + var1);
      Smooth.register(var11, var2);
      return var11;
   }

   private static float length(float var0, float var1) {
      return (float)Math.sqrt(var0 * var0 + var1 * var1);
   }

   private static float circle(float var0, float var1, float var2, float var3, float var4) {
      return length(var0 - var2, var1 - var3) - var4;
   }

   private static float ring(float var0, float var1, float var2, float var3, float var4, float var5) {
      return Math.abs(length(var0 - var2, var1 - var3) - var4) - var5 / 2.0F;
   }

   private static float segment(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = var4 - var2;
      float var8 = var5 - var3;
      float var9 = var0 - var2;
      float var10 = var1 - var3;
      float var11 = Math.max(0.0F, Math.min(1.0F, (var9 * var7 + var10 * var8) / (var7 * var7 + var8 * var8)));
      return length(var9 - var7 * var11, var10 - var8 * var11) - var6 / 2.0F;
   }

   private static float box(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = (var2 + var4) / 2.0F;
      float var8 = (var3 + var5) / 2.0F;
      float var9 = (var4 - var2) / 2.0F;
      float var10 = (var5 - var3) / 2.0F;
      float var11 = Math.abs(var0 - var7) - var9 + var6;
      float var12 = Math.abs(var1 - var8) - var10 + var6;
      return length(Math.max(var11, 0.0F), Math.max(var12, 0.0F)) + Math.min(Math.max(var11, var12), 0.0F) - var6;
   }

   private static float polyline(float var0, float var1, float var2, float... var3) {
      float var4 = Float.MAX_VALUE;

      for (byte var5 = 0; var5 + 3 < var3.length; var5 += 2) {
         var4 = Math.min(var4, segment(var0, var1, var3[var5], var3[var5 + 1], var3[var5 + 2], var3[var5 + 3], var2));
      }

      return var4;
   }

   private static float shape(float var0, float var1, float... var2) {
      int var3 = var2.length / 2;
      boolean var4 = false;
      float var5 = Float.MAX_VALUE;
      int var6 = 0;

      for (int var7 = var3 - 1; var6 < var3; var7 = var6++) {
         float var8 = var2[var6 * 2];
         float var9 = var2[var6 * 2 + 1];
         float var10 = var2[var7 * 2];
         float var11 = var2[var7 * 2 + 1];
         if (var9 > var1 != var11 > var1 && var0 < (var10 - var8) * (var1 - var9) / (var11 - var9) + var8) {
            var4 = !var4;
         }

         var5 = Math.min(var5, segment(var0, var1, var10, var11, var8, var9, 0.0F));
      }

      return var4 ? -var5 : var5;
   }

   private static float heart(float var0, float var1) {
      return Math.min(
         Math.min(circle(var0, var1, 4.1F, 4.7F, 2.7F), circle(var0, var1, 7.9F, 4.7F, 2.7F)), shape(var0, var1, 1.55F, 5.6F, 10.45F, 5.6F, 6.0F, 10.6F)
      );
   }

   private static float distance(Icons.Icon var0, float var1, float var2) {
      return switch (var0) {
         case SEARCH -> Math.min(ring(var1, var2, 5.1F, 5.1F, 3.5F, 1.5F), segment(var1, var2, 7.8F, 7.8F, 10.7F, 10.7F, 1.8F));
         case DONUT -> ring(var1, var2, 6.0F, 6.0F, 3.7F, 2.6F);
         case EYE -> {
            float var23 = Math.max(circle(var1, var2, 6.0F, 10.6F, 7.4F), circle(var1, var2, 6.0F, 1.4F, 7.4F));
            yield Math.min(Math.abs(var23) - 0.65F, circle(var1, var2, 6.0F, 6.0F, 1.75F));
         }
         case SPARKLE -> {
            float var22 = Math.abs(var1 - 5.4F);
            float var29 = Math.abs(var2 - 6.4F);
            float var34 = (float)(Math.sqrt(var22) + Math.sqrt(var29) - Math.sqrt(5.2));
            float var37 = Math.abs(var1 - 10.0F);
            float var42 = Math.abs(var2 - 2.2F);
            float var44 = (float)(Math.sqrt(var37) + Math.sqrt(var42) - Math.sqrt(1.9));
            yield Math.min(var34, var44);
         }
         case CUBE -> Math.min(
            polyline(var1, var2, 1.25F, 6.0F, 1.0F, 10.6F, 3.6F, 10.6F, 8.4F, 6.0F, 11.0F, 1.4F, 8.4F, 1.4F, 3.6F, 6.0F, 1.0F),
            Math.min(
               segment(var1, var2, 1.4F, 3.6F, 6.0F, 6.2F, 1.25F),
               Math.min(segment(var1, var2, 10.6F, 3.6F, 6.0F, 6.2F, 1.25F), segment(var1, var2, 6.0F, 6.2F, 6.0F, 11.0F, 1.25F))
            )
         );
         case CHEST -> Math.min(
            Math.abs(box(var1, var2, 1.2F, 2.4F, 10.8F, 10.4F, 1.8F)) - 0.65F,
            Math.min(segment(var1, var2, 1.4F, 5.6F, 10.6F, 5.6F, 1.2F), box(var1, var2, 4.9F, 4.4F, 7.1F, 7.6F, 0.7F))
         );
         case PICKAXE -> {
            float var21 = segment(var1, var2, 1.6F, 10.6F, 8.2F, 4.0F, 1.6F);
            float var28 = 2.5F;
            float var33 = 9.5F;
            float var36 = 8.25F;
            double var41 = Math.atan2(var2 - var33, var1 - var28);
            double var45 = Math.atan2(-8.0, 2.0);
            double var11 = Math.atan2(-2.0, 8.0);
            float var13;
            if (var41 >= var45 && var41 <= var11) {
               float var14 = (float)((var41 - var45) / (var11 - var45));
               float var15 = 1.0F - Math.abs(var14 - 0.5F) * 2.0F;
               var13 = Math.abs(length(var1 - var28, var2 - var33) - var36) - (0.35F + 1.05F * (float)Math.pow(var15, 0.6));
            } else {
               var13 = Math.min(
                  circle(var1, var2, var28 + var36 * (float)Math.cos(var45), var33 + var36 * (float)Math.sin(var45), 0.35F),
                  circle(var1, var2, var28 + var36 * (float)Math.cos(var11), var33 + var36 * (float)Math.sin(var11), 0.35F)
               );
            }

            yield Math.min(var21, var13);
         }
         case PULSE -> polyline(var1, var2, 1.35F, 0.9F, 6.6F, 3.2F, 6.6F, 4.6F, 2.6F, 6.8F, 10.2F, 8.4F, 4.8F, 9.3F, 6.6F, 11.1F, 6.6F);
         case COLUMNS -> Math.min(
            box(var1, var2, 1.0F, 1.6F, 3.6F, 10.4F, 0.9F),
            Math.min(box(var1, var2, 4.7F, 1.6F, 7.3F, 10.4F, 0.9F), box(var1, var2, 8.4F, 1.6F, 11.0F, 10.4F, 0.9F))
         );
         case WINDOW -> Math.min(Math.abs(box(var1, var2, 1.2F, 1.8F, 10.8F, 10.2F, 1.8F)) - 0.6F, segment(var1, var2, 4.5F, 2.0F, 4.5F, 10.0F, 1.2F));
         case GRID -> Math.min(
            Math.min(box(var1, var2, 1.0F, 1.0F, 5.4F, 5.4F, 1.3F), box(var1, var2, 6.6F, 1.0F, 11.0F, 5.4F, 1.3F)),
            Math.min(box(var1, var2, 1.0F, 6.6F, 5.4F, 11.0F, 1.3F), box(var1, var2, 6.6F, 6.6F, 11.0F, 11.0F, 1.3F))
         );
         case CHEVRONS -> Math.min(
            polyline(var1, var2, 1.6F, 2.0F, 6.4F, 6.0F, 2.4F, 10.0F, 6.4F), polyline(var1, var2, 1.6F, 2.0F, 10.4F, 6.0F, 6.4F, 10.0F, 10.4F)
         );
         case CLOSE -> Math.min(segment(var1, var2, 2.6F, 2.6F, 9.4F, 9.4F, 1.6F), segment(var1, var2, 9.4F, 2.6F, 2.6F, 9.4F, 1.6F));
         case MOON -> Math.max(circle(var1, var2, 5.6F, 6.4F, 4.6F), -circle(var1, var2, 8.6F, 4.0F, 3.9F));
         case CROWN -> polyline(var1, var2, 1.3F, 1.4F, 9.6F, 1.4F, 3.6F, 4.0F, 6.4F, 6.0F, 2.4F, 8.0F, 6.4F, 10.6F, 3.6F, 10.6F, 9.6F, 1.4F, 9.6F);
         case SPEED -> Math.min(
            segment(var1, var2, 1.5F, 3.4F, 8.0F, 3.4F, 1.4F),
            Math.min(segment(var1, var2, 3.6F, 6.0F, 10.5F, 6.0F, 1.4F), segment(var1, var2, 1.5F, 8.6F, 7.0F, 8.6F, 1.4F))
         );
         case CAMERA -> Math.min(
            Math.abs(box(var1, var2, 1.2F, 3.4F, 10.8F, 10.2F, 1.6F)) - 0.6F,
            Math.min(ring(var1, var2, 6.0F, 6.8F, 1.9F, 1.2F), segment(var1, var2, 4.0F, 2.2F, 7.4F, 2.2F, 1.3F))
         );
         case RINGS -> {
            float var20 = (length((var1 - 6.0F) / 5.0F, (var2 - 6.6F) / 2.4F) - 1.0F) * 2.4F;
            float var27 = (length((var1 - 6.0F) / 2.5F, (var2 - 6.6F) / 1.1F) - 1.0F) * 1.1F;
            yield Math.min(Math.abs(var20) - 0.6F, Math.abs(var27) - 0.55F);
         }
         case TAG -> Math.min(
            polyline(var1, var2, 1.3F, 1.4F, 3.4F, 7.4F, 3.4F, 10.6F, 6.0F, 7.4F, 8.6F, 1.4F, 8.6F, 1.4F, 3.4F), circle(var1, var2, 7.1F, 6.0F, 0.9F)
         );
         case CROSSHAIR -> Math.min(
            ring(var1, var2, 6.0F, 6.0F, 3.3F, 1.2F),
            Math.min(
               Math.min(segment(var1, var2, 6.0F, 0.8F, 6.0F, 3.2F, 1.3F), segment(var1, var2, 6.0F, 8.8F, 6.0F, 11.2F, 1.3F)),
               Math.min(segment(var1, var2, 0.8F, 6.0F, 3.2F, 6.0F, 1.3F), segment(var1, var2, 8.8F, 6.0F, 11.2F, 6.0F, 1.3F))
            )
         );
         case PERSON -> Math.min(circle(var1, var2, 6.0F, 3.6F, 2.2F), Math.max(circle(var1, var2, 6.0F, 11.8F, 4.8F), var2 - 11.2F));
         case SWING -> Math.min(
            polyline(var1, var2, 1.3F, 1.8F, 7.0F, 2.36F, 4.9F, 3.9F, 3.36F, 6.0F, 2.8F, 8.1F, 3.36F, 9.64F, 4.9F, 10.2F, 7.2F),
            Math.min(segment(var1, var2, 10.2F, 7.4F, 8.5F, 5.9F, 1.3F), segment(var1, var2, 10.2F, 7.4F, 11.3F, 5.6F, 1.3F))
         );
         case CLOUD -> {
            float var19 = Math.min(
               Math.min(circle(var1, var2, 4.2F, 7.0F, 2.6F), circle(var1, var2, 6.6F, 5.2F, 3.1F)),
               Math.min(circle(var1, var2, 8.8F, 7.3F, 2.3F), box(var1, var2, 2.2F, 7.2F, 10.2F, 9.6F, 1.2F))
            );
            yield Math.abs(var19) - 0.6F;
         }
         case KEY -> Math.min(
            ring(var1, var2, 3.8F, 6.0F, 2.3F, 1.3F),
            Math.min(
               segment(var1, var2, 6.1F, 6.0F, 11.0F, 6.0F, 1.3F),
               Math.min(segment(var1, var2, 9.2F, 6.0F, 9.2F, 8.4F, 1.3F), segment(var1, var2, 10.8F, 6.0F, 10.8F, 7.8F, 1.3F))
            )
         );
         case SWORD -> Math.min(
            segment(var1, var2, 3.4F, 8.6F, 10.6F, 1.4F, 1.5F),
            Math.min(segment(var1, var2, 2.0F, 6.4F, 5.6F, 10.0F, 1.3F), segment(var1, var2, 1.2F, 10.8F, 3.6F, 8.4F, 1.6F))
         );
         case GEAR -> {
            float var18 = Float.MAX_VALUE;

            for (int var26 = 0; var26 < 6; var26++) {
               double var32 = var26 * Math.PI / 3.0;
               float var40 = (float)Math.cos(var32);
               float var43 = (float)Math.sin(var32);
               var18 = Math.min(var18, segment(var1, var2, 6.0F + var40 * 3.4F, 6.0F + var43 * 3.4F, 6.0F + var40 * 5.0F, 6.0F + var43 * 5.0F, 1.7F));
            }

            yield Math.min(ring(var1, var2, 6.0F, 6.0F, 2.8F, 1.5F), var18);
         }
         case CHEVRON -> polyline(var1, var2, 1.7F, 4.4F, 2.0F, 8.4F, 6.0F, 4.4F, 10.0F);
         case PLUS -> Math.min(segment(var1, var2, 6.0F, 1.8F, 6.0F, 10.2F, 1.6F), segment(var1, var2, 1.8F, 6.0F, 10.2F, 6.0F, 1.6F));
         case MINUS -> segment(var1, var2, 1.8F, 6.0F, 10.2F, 6.0F, 1.6F);
         case STAR -> {
            float[] var17 = new float[20];

            for (int var24 = 0; var24 < 10; var24++) {
               double var5 = (-Math.PI / 2) + var24 * Math.PI / 5.0;
               float var7 = var24 % 2 == 0 ? 5.4F : 2.3F;
               var17[var24 * 2] = 6.0F + (float)Math.cos(var5) * var7;
               var17[var24 * 2 + 1] = 6.4F + (float)Math.sin(var5) * var7;
            }

            boolean var25 = false;
            int var30 = 0;

            for (int var6 = 9; var30 < 10; var6 = var30++) {
               float var38 = var17[var30 * 2];
               float var8 = var17[var30 * 2 + 1];
               float var9 = var17[var6 * 2];
               float var10 = var17[var6 * 2 + 1];
               if (var8 > var2 != var10 > var2 && var1 < (var9 - var38) * (var2 - var8) / (var10 - var8) + var38) {
                  var25 = !var25;
               }
            }

            float var35 = Float.MAX_VALUE;
            var30 = 0;

            for (int var39 = 9; var30 < 10; var39 = var30++) {
               var35 = Math.min(var35, segment(var1, var2, var17[var39 * 2], var17[var39 * 2 + 1], var17[var30 * 2], var17[var30 * 2 + 1], 0.0F));
            }

            yield (var25 ? -var35 : var35) - 0.3F;
         }
         case HEART -> Math.abs(heart(var1, var2)) - 0.6F;
         case FLAME -> {
            float var16 = Math.min(circle(var1, var2, 6.0F, 7.7F, 3.3F), shape(var1, var2, 2.75F, 7.4F, 9.25F, 7.4F, 7.1F, 3.6F, 6.4F, 0.9F, 4.6F, 3.4F));
            yield Math.max(var16, -circle(var1, var2, 6.2F, 8.4F, 1.3F));
         }
         case SWORDS -> Math.min(
            Math.min(segment(var1, var2, 2.4F, 9.6F, 10.0F, 2.0F, 1.3F), segment(var1, var2, 9.6F, 9.6F, 2.0F, 2.0F, 1.3F)),
            Math.min(segment(var1, var2, 1.6F, 7.4F, 4.6F, 10.4F, 1.3F), segment(var1, var2, 7.4F, 10.4F, 10.4F, 7.4F, 1.3F))
         );
         case TREND_UP -> Math.min(
            polyline(var1, var2, 1.35F, 1.3F, 9.4F, 4.6F, 6.1F, 6.9F, 8.2F, 10.5F, 3.6F), polyline(var1, var2, 1.35F, 7.3F, 3.3F, 10.7F, 3.3F, 10.7F, 6.7F)
         );
         case TREND_DOWN -> Math.min(
            polyline(var1, var2, 1.35F, 1.3F, 2.6F, 4.6F, 5.9F, 6.9F, 3.8F, 10.5F, 8.4F), polyline(var1, var2, 1.35F, 7.3F, 8.7F, 10.7F, 8.7F, 10.7F, 5.3F)
         );
         case SKULL -> {
            float var3 = Math.min(circle(var1, var2, 6.0F, 5.3F, 4.3F), box(var1, var2, 3.5F, 7.2F, 8.5F, 10.8F, 1.1F));
            float var4 = Math.min(circle(var1, var2, 4.4F, 5.7F, 1.2F), circle(var1, var2, 7.6F, 5.7F, 1.2F));
            yield Math.max(Math.max(var3, -var4), -shape(var1, var2, 5.3F, 8.6F, 6.7F, 8.6F, 6.0F, 7.3F));
         }
         case SHIELD_OFF -> Math.min(
            Math.abs(shape(var1, var2, 2.3F, 2.4F, 9.7F, 2.4F, 9.7F, 6.1F, 6.0F, 10.5F, 2.3F, 6.1F)) - 0.6F,
            segment(var1, var2, 1.6F, 1.6F, 10.4F, 10.4F, 1.3F)
         );
      };
   }

   public static enum Icon {
      SEARCH,
      DONUT,
      EYE,
      SPARKLE,
      CUBE,
      CHEST,
      PICKAXE,
      PULSE,
      COLUMNS,
      WINDOW,
      GRID,
      CHEVRONS,
      CLOSE,
      MOON,
      CROWN,
      SPEED,
      CAMERA,
      RINGS,
      TAG,
      CROSSHAIR,
      PERSON,
      SWING,
      CLOUD,
      KEY,
      SWORD,
      GEAR,
      CHEVRON,
      PLUS,
      MINUS,
      STAR,
      HEART,
      FLAME,
      SWORDS,
      TREND_UP,
      TREND_DOWN,
      SKULL,
      SHIELD_OFF;
   }
}
