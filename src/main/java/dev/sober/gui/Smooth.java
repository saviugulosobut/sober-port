package dev.sober.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import dev.sober.SoberClient;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.minecraft.class_10799;
import net.minecraft.class_12137;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import org.joml.Vector2f;

public final class Smooth {
   private static final int CIRCLE_SIZE = 128;
   private static final Identifier CIRCLE = Identifier.of("sober", "dynamic/circle");
   private static final Identifier GLOW = Identifier.of("sober", "dynamic/glow");
   private static final int[] LOGO_SIZES = new int[]{512, 256, 128, 64, 32, 16};
   private static final Identifier[] LOGOS = new Identifier[LOGO_SIZES.length];
   private static final Identifier WAVE;
   private static final int WAVE_SIZE = 256;
   private static final Identifier TRIANGLE;
   private static final int TRIANGLE_SIZE = 128;
   private static final Map<Integer, Identifier> RINGS;
   private static final Map<Integer, Identifier> DISCS;
   private static final Map<Integer, Identifier> LENSES;
   private static final Map<Integer, Identifier> BRANDS;
   private static NativeImage brandSource;
   private static boolean brandFailed;
   private static boolean created;
   public static final int TOP_LEFT = 1;
   public static final int TOP_RIGHT = 2;
   public static final int BOTTOM_LEFT = 4;
   public static final int BOTTOM_RIGHT = 8;
   public static final int ALL = 15;
   private static final GuiBatch BATCH;
   private static final RenderPipeline SDF = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(Identifier.of("sober", "pipeline/sdf_shape"))
      .withFragmentShader(Identifier.of("sober", "core/sdf_shape"))
      .build();
   private static final GuiBatch SDF_BATCH = new GuiBatch();
   private static int sdfState;
   private static final GuiQuads LINES;
   private static final float[] CENTER_UV;
   private static final int[] BRAND_STEPS;
   private static final Map<Integer, Identifier> BRAND_WHITE;
   private static final Map<Integer, Identifier> BRAND_STEP;

   private Smooth() {
   }

   public static void register(Identifier var0, NativeImage var1) {
      MinecraftClient.getInstance().getTextureManager().registerTexture(var0, new Smooth.LinearTexture(var0::toString, var1));
   }

   static float pixelScale() {
      return MinecraftClient.getInstance().getWindow().method_4495();
   }

   private static void ensureCreated() {
      if (!created) {
         created = true;
         NativeImage var0 = new NativeImage(128, 128, false);
         NativeImage var1 = new NativeImage(128, 128, false);
         float var2 = 64.0F;

         for (int var3 = 0; var3 < 128; var3++) {
            for (int var4 = 0; var4 < 128; var4++) {
               float var5 = var3 + 0.5F - var2;
               float var6 = var4 + 0.5F - var2;
               float var7 = (float)Math.sqrt(var5 * var5 + var6 * var6);
               float var8 = Math.max(0.0F, Math.min(1.0F, var2 - var7));
               var0.method_61941(var3, var4, Math.round(var8 * 255.0F) << 24 | 16777215);
               float var9 = Math.max(0.0F, 1.0F - var7 / var2);
               var1.method_61941(var3, var4, Math.round(var9 * var9 * var9 * 255.0F) << 24 | 16777215);
            }
         }

         register(CIRCLE, var0);
         register(GLOW, var1);
         NativeImage var26 = new NativeImage(256, 256, false);
         float var27 = 128.0F;

         for (int var28 = 0; var28 < 256; var28++) {
            for (int var30 = 0; var30 < 256; var30++) {
               float var32 = var28 + 0.5F - var27;
               float var34 = var30 + 0.5F - var27;
               float var36 = (float)Math.sqrt(var32 * var32 + var34 * var34) / var27;
               float var10 = (var36 - 0.9F) / 0.05F;
               float var11 = var36 > 1.0F ? 0.0F : (float)Math.exp(-var10 * var10);
               var26.method_61941(var28, var30, Math.round(var11 * 255.0F) << 24 | 16777215);
            }
         }

         register(WAVE, var26);
         NativeImage var29 = new NativeImage(128, 128, false);
         float var31 = 7.68F;
         float var33 = 64.0F;
         float var35 = var31;
         float var37 = 128.0F - var31;
         float var38 = 128.0F - var31;
         float var39 = var31;
         float var12 = 128.0F - var31;

         for (int var13 = 0; var13 < 128; var13++) {
            for (int var14 = 0; var14 < 128; var14++) {
               int var15 = 0;

               for (int var16 = 0; var16 < 4; var16++) {
                  for (int var17 = 0; var17 < 4; var17++) {
                     float var18 = var13 + (var16 + 0.5F) / 4.0F;
                     float var19 = var14 + (var17 + 0.5F) / 4.0F;
                     float var20 = (var37 - var33) * (var19 - var35) - (var38 - var35) * (var18 - var33);
                     float var21 = (var39 - var37) * (var19 - var38) - (var12 - var38) * (var18 - var37);
                     float var22 = (var33 - var39) * (var19 - var12) - (var35 - var12) * (var18 - var39);
                     if (var20 >= 0.0F && var21 >= 0.0F && var22 >= 0.0F) {
                        var15++;
                     }
                  }
               }

               var29.method_61941(var13, var14, Math.round(var15 * 255.0F / 16.0F) << 24 | 16777215);
            }
         }

         register(TRIANGLE, var29);

         for (int var40 = 0; var40 < LOGO_SIZES.length; var40++) {
            try (InputStream var41 = MinecraftClient.getInstance()
                  .getResourceManager()
                  .open(Identifier.of("sober", "textures/gui/logo_" + LOGO_SIZES[var40] + ".png"))) {
               register(LOGOS[var40], NativeImage.read(var41));
            } catch (Exception var25) {
               SoberClient.LOG.error("Could not load logo", var25);
            }
         }
      }
   }

   private static int logoIndex(int var0) {
      int var1 = (int)Math.ceil(var0 * MinecraftClient.getInstance().getWindow().method_4495());

      for (int var2 = LOGO_SIZES.length - 1; var2 >= 0; var2--) {
         if (LOGO_SIZES[var2] >= var1) {
            return var2;
         }
      }

      return 0;
   }

   private static int scale(DrawContext var0) {
      dev.sober.compat.Matriz2D var1 = dev.sober.compat.Matriz2D.of(var0);
      double var2 = Math.max(Math.sqrt(var1.m00() * var1.m00() + var1.m01() * var1.m01()), Math.sqrt(var1.m10() * var1.m10() + var1.m11() * var1.m11()));
      if (!(var2 > 0.01)) {
         var2 = 1.0;
      }

      Window var4 = MinecraftClient.getInstance().getWindow();
      double var5 = (double)var4.getFramebufferHeight() / Math.max(1, var4.getScaledHeight());
      return Math.max(2, Math.min(24, (int)Math.ceil(var5 * var2 * 3.0)));
   }

   private static Identifier disc(int var0, int var1, boolean var2) {
      int var3 = Math.max(1, Math.min(var1, 1024 / Math.max(1, var0 * 2)));
      int var4 = var0 * 1000 + var3 * 2 + (var2 ? 1 : 0);
      return (var2 ? RINGS : DISCS).computeIfAbsent(var4, var3x -> {
         int var4x = var0 * 2 * var3;
         NativeImage var5 = new NativeImage(var4x, var4x, false);
         float var6 = var4x / 2.0F;
         float var7 = var6 - var3;

         for (int var8 = 0; var8 < var4x; var8++) {
            for (int var9 = 0; var9 < var4x; var9++) {
               float var10 = var8 + 0.5F - var6;
               float var11 = var9 + 0.5F - var6;
               float var12 = (float)Math.sqrt(var10 * var10 + var11 * var11);
               float var13 = Math.max(0.0F, Math.min(1.0F, var6 - var12 + 0.5F));
               if (var2) {
                  var13 = Math.min(var13, Math.max(0.0F, Math.min(1.0F, var12 - var7 + 0.5F)));
               }

               var5.method_61941(var8, var9, Math.round(var13 * 255.0F) << 24 | 16777215);
            }
         }

         Identifier var14 = Identifier.of("sober", "dynamic/" + (var2 ? "ring_" : "disc_") + var0 + "_" + var3);
         register(var14, var5);
         return var14;
      });
   }

   private static void solid(GuiBatch var0, int var1, int var2, int var3, int var4) {
      var0.quad(var1, var2, var3, var4, 0.5F, 0.5F, 0.5F, 0.5F);
   }

   private static void corners(GuiBatch var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if ((var6 & 1) != 0) {
         var0.quad(var1, var2, var1 + var5, var2 + var5, 0.0F, 0.0F, 0.5F, 0.5F);
      }

      if ((var6 & 2) != 0) {
         var0.quad(var1 + var3 - var5, var2, var1 + var3, var2 + var5, 0.5F, 0.0F, 1.0F, 0.5F);
      }

      if ((var6 & 4) != 0) {
         var0.quad(var1, var2 + var4 - var5, var1 + var5, var2 + var4, 0.0F, 0.5F, 0.5F, 1.0F);
      }

      if ((var6 & 8) != 0) {
         var0.quad(var1 + var3 - var5, var2 + var4 - var5, var1 + var3, var2 + var4, 0.5F, 0.5F, 1.0F, 1.0F);
      }
   }

   public static void rect(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (var6 >>> 24 != 0 && var3 > 0 && var4 > 0) {
         ensureCreated();
         boolean var8 = (var7 & 1) != 0 && (var7 & 4) != 0 || (var7 & 2) != 0 && (var7 & 8) != 0;
         var5 = Math.max(0, Math.min(var5, Math.min(var3 / 2, var8 ? var4 / 2 : var4)));
         if (var5 != 0 && var7 != 0) {
            GuiBatch var9 = BATCH.reset();
            solid(var9, var1 + var5, var2, var1 + var3 - var5, var2 + var4);
            int var10 = (var7 & 1) != 0 ? var2 + var5 : var2;
            int var11 = (var7 & 4) != 0 ? var2 + var4 - var5 : var2 + var4;
            int var12 = (var7 & 2) != 0 ? var2 + var5 : var2;
            int var13 = (var7 & 8) != 0 ? var2 + var4 - var5 : var2 + var4;
            if (var11 > var10) {
               solid(var9, var1, var10, var1 + var5, var11);
            }

            if (var13 > var12) {
               solid(var9, var1 + var3 - var5, var12, var1 + var3, var13);
            }

            corners(var9, var1, var2, var3, var4, var5, var7);
            var9.submitTextured(var0, class_10799.field_56883, disc(var5, scale(var0), false), var6);
         } else {
            var0.fill(var1, var2, var1 + var3, var2 + var4, var6);
         }
      }
   }

   public static void circle(DrawContext var0, int var1, int var2, int var3, int var4) {
      rect(var0, var1 - var3, var2 - var3, var3 * 2, var3 * 2, var3, var4);
   }

   public static void ring(DrawContext var0, int var1, int var2, int var3, int var4) {
      outline(var0, var1 - var3, var2 - var3, var3 * 2, var3 * 2, var3, var4);
   }

   public static void orb(DrawContext var0, int var1, int var2, int var3, int var4) {
      circle(var0, var1, var2 + 1, var3 + 1, 805306368);
      circle(var0, var1, var2 + 2, var3 + 2, 335544320);
      circle(var0, var1, var2, var3, var4);
      glow(var0, var1, var2 - Math.round(var3 * 0.45F), Math.round(var3 * 0.72F), 486539263);
      ring(var0, var1, var2, var3, 587202559);
   }

   public static void triangle(DrawContext var0, float var1, float var2, float var3, int var4) {
      if (var4 >>> 24 != 0 && !(var3 <= 0.0F)) {
         ensureCreated();
         dev.sober.compat.Matriz2D var5 = dev.sober.compat.Matriz2D.of(var0);
         var5.pushMatrix();
         var5.translate(var1, var2);
         float var6 = var3 / 16.0F;
         var5.scale(var6, var6);
         var0.method_25293(class_10799.field_56883, TRIANGLE, -8, -8, 0.0F, 0.0F, 16, 16, 128, 128, 128, 128, var4);
         var5.popMatrix();
      }
   }

   private static boolean sdfReady() {
      if (sdfState == 0) {
         try {
            sdfState = RenderSystem.getDevice().precompilePipeline(SDF).isValid() ? 1 : -1;
         } catch (RuntimeException var1) {
            sdfState = -1;
         }

         if (sdfState < 0) {
            SoberClient.LOG.warn("SDF GUI shader is not available, using texture shapes");
         }
      }

      return sdfState > 0;
   }

   private static boolean sdf(DrawContext var0, int var1, int var2, int var3, int var4, float var5, int var6, float var7, int var8) {
      if (var3 > 0 && var4 > 0 && var8 >>> 24 != 0 && sdfReady()) {
         ensureCreated();
         float var9 = Math.max(0.25F, pixelsPerUnit(var0));
         int var10 = Math.max(0, Math.round(var5 * var9));
         int var11 = Math.max(var6 == 0 ? 0 : 1, Math.round(var7 * var9));
         float var12 = var10 * 4.0F + 1.5F;
         float var13 = (var6 + 4.0F * var11) * 4.0F + 1.5F;
         GuiBatch var14 = SDF_BATCH.reset();
         var14.quad(var1, var2, var1 + var3, var2 + var4, var12, var13, var12 + 1.0F, var13 + 1.0F);
         var14.submitTextured(var0, SDF, CIRCLE, var8);
         return true;
      } else {
         return var3 > 0 && var4 > 0 && var8 >>> 24 == 0 && sdfState > 0;
      }
   }

   public static void shadow(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8) {
      if (!sdf(var0, var1 - var6, var2 - var6 + var7, var3 + var6 * 2, var4 + var6 * 2, var5 + var6 * 0.4F, 2, var6, var8) && var8 >>> 24 != 0) {
         rect(var0, var1, var2 + var7, var3, var4, var5, alphaOf(var8, 0.6F));
      }
   }

   public static void rect(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var6 >>> 24 != 0 && var3 > 0 && var4 > 0) {
         if (var5 > 0 && sdf(var0, var1, var2, var3, var4, Math.min((float)var5, Math.min(var3, var4) / 2.0F), 0, 0.0F, var6)) {
            return;
         }

         ensureCreated();
         var5 = Math.max(0, Math.min(var5, Math.min(var3, var4) / 2));
         if (var5 == 0) {
            var0.fill(var1, var2, var1 + var3, var2 + var4, var6);
         } else {
            GuiBatch var7 = BATCH.reset();
            solid(var7, var1 + var5, var2 + var5, var1 + var3 - var5, var2 + var4 - var5);
            edges(var7, var1, var2, var3, var4, var5);
            corners(var7, var1, var2, var3, var4, var5, 15);
            var7.submitTextured(var0, class_10799.field_56883, disc(var5, scale(var0), false), var6);
         }
      }
   }

   private static void edges(GuiBatch var0, int var1, int var2, int var3, int var4, int var5) {
      var0.quad(var1 + var5, var2, var1 + var3 - var5, var2 + var5, 0.5F, 0.0F, 0.5F, 0.5F);
      var0.quad(var1 + var5, var2 + var4 - var5, var1 + var3 - var5, var2 + var4, 0.5F, 0.5F, 0.5F, 1.0F);
      var0.quad(var1, var2 + var5, var1 + var5, var2 + var4 - var5, 0.0F, 0.5F, 0.5F, 0.5F);
      var0.quad(var1 + var3 - var5, var2 + var5, var1 + var3, var2 + var4 - var5, 0.5F, 0.5F, 1.0F, 0.5F);
   }

   public static void outline(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var6 >>> 24 != 0 && var3 > 0 && var4 > 0) {
         if (var5 > 0 && sdf(var0, var1, var2, var3, var4, Math.min((float)var5, Math.min(var3, var4) / 2.0F), 1, 0.75F, var6)) {
            return;
         }

         ensureCreated();
         var5 = Math.max(1, Math.min(var5, Math.min(var3, var4) / 2));
         GuiBatch var7 = BATCH.reset();
         edges(var7, var1, var2, var3, var4, var5);
         corners(var7, var1, var2, var3, var4, var5, 15);
         var7.submitTextured(var0, class_10799.field_56883, disc(var5, scale(var0), true), var6);
      }
   }

   public static void glass(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      glass(var0, var1, var2, var3, var4, var5, var6, 1.0F);
   }

   public static void glass(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6, float var7) {
      if (var3 > 0 && var4 > 0 && !(var7 <= 0.01F)) {
         var5 = Math.max(0, Math.min(var5, Math.min(var3, var4) / 2));
         rect(var0, var1, var2 + 1, var3, var4 + 1, var5, alphaOf(704643072, var7));
         rect(var0, var1 + 1, var2 + 2, var3 - 2, var4 + 2, var5, alphaOf(335544320, var7));
         rect(var0, var1, var2, var3, var4, var5, alphaOf(var6, var7));
         sheen(var0, var1, var2, var3, var4, var5, alphaOf(352321535, var7));
         outline(var0, var1, var2, var3, var4, var5, alphaOf(520093695, var7));
      }
   }

   private static Identifier lens(int var0, int var1, int var2) {
      int var3 = Math.max(1, Math.min(var1, 1024 / Math.max(1, var0 * 2)));
      int var4 = (var0 * 100 + var3) * 4 + var2;
      return LENSES.computeIfAbsent(var4, var3x -> {
         int var4x = var0 * 2 * var3;
         NativeImage var5 = new NativeImage(var4x, var4x, false);
         float var6 = var4x / 2.0F;
         float var7 = var3;

         for (int var8 = 0; var8 < var4x; var8++) {
            for (int var9 = 0; var9 < var4x; var9++) {
               float var10 = var8 + 0.5F - var6;
               float var11 = var9 + 0.5F - var6;
               float var12 = (float)Math.sqrt(var10 * var10 + var11 * var11);
               float var13 = clamp(var6 - var12 + 0.5F);
               float var14 = 0.0F;
               if (var13 > 0.0F) {
                  float var15 = Math.min(var13, clamp(var12 - (var6 - var7) + 0.5F));
                  float var16 = Math.min(clamp(var6 - var7 - var12 + 0.5F), clamp(var12 - (var6 - var7 * 2.0F) + 0.5F));
                  float var17 = var12 > 0.001F ? (-var10 - var11) / (var12 * 1.4142135F) : 0.0F;
                  float var18 = var11 / var6;
                  if (var2 == 0) {
                     float var19 = var15 * (0.16F + 0.62F * (float)Math.pow(Math.max(0.0F, var17), 2.2));
                     float var20 = var16 * (0.04F + 0.1F * Math.max(0.0F, var17));
                     float var21 = var13 * 0.085F * (float)Math.pow(clamp((0.3F - var18) / 1.3F), 1.7);
                     var14 = 1.0F - (1.0F - var19) * (1.0F - var20) * (1.0F - var21);
                  } else if (var2 == 1) {
                     var14 = var15 * 0.55F * (float)Math.pow(Math.max(0.0F, -var17), 2.0);
                  } else {
                     var14 = var13 * 0.11F * (float)Math.pow(clamp((var18 - 0.1F) / 0.9F), 2.0);
                  }
               }

               var5.method_61941(var8, var9, Math.round(clamp(var14) * 255.0F) << 24 | 16777215);
            }
         }

         Identifier var22 = Identifier.of("sober", "dynamic/lens_" + var2 + "_" + var0 + "_" + var3);
         register(var22, var5);
         return var22;
      });
   }

   private static float clamp(float var0) {
      return Math.max(0.0F, Math.min(1.0F, var0));
   }

   private static void lens(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var6 >>> 24 != 0) {
         int var7 = Math.max(1, Math.min(var3, var4) / 2);
         GuiBatch var8 = BATCH.reset();
         if (var3 >= var4) {
            var8.quad(var1, var2, var1 + var7, var2 + var4, 0.0F, 0.0F, 0.5F, 1.0F);
            var8.quad(var1 + var7, var2, var1 + var3 - var7, var2 + var4, 0.5F, 0.0F, 0.5F, 1.0F);
            var8.quad(var1 + var3 - var7, var2, var1 + var3, var2 + var4, 0.5F, 0.0F, 1.0F, 1.0F);
         } else {
            var8.quad(var1, var2, var1 + var3, var2 + var7, 0.0F, 0.0F, 1.0F, 0.5F);
            var8.quad(var1, var2 + var7, var1 + var3, var2 + var4 - var7, 0.0F, 0.5F, 1.0F, 0.5F);
            var8.quad(var1, var2 + var4 - var7, var1 + var3, var2 + var4, 0.0F, 0.5F, 1.0F, 1.0F);
         }

         var8.submitTextured(var0, class_10799.field_56883, lens(var7, scale(var0), var5), var6);
      }
   }

   private static float bend(int var0, int var1) {
      return Math.max(2.0F, Math.min(13.0F, Math.min(var0, var1) * 0.13F));
   }

   private static void liquidRound(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, boolean var7) {
      Backdrop.draw(var0, var1, var2, var3, var4, var5, var6, bend(var3, var4));
      rect(var0, var1, var2, var3, var4, var5, alphaOf((var7 ? 1543503872 : 1677721600) | Theme.glassTint(), var6));
      rect(var0, var1, var2, var3, var4, var5, alphaOf(150994943, var6));
      lens(var0, var1, var2, var3, var4, 2, alphaOf(-16777216, var6));
      lens(var0, var1, var2, var3, var4, 0, alphaOf(-1, var6));
      lens(var0, var1, var2, var3, var4, 1, alphaOf(0xFF000000 | Theme.glassRim(), var6));
   }

   public static void frost(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, int var7) {
      if (var3 > 0 && var4 > 0 && !(var6 <= 0.01F)) {
         var5 = Math.max(0, Math.min(var5, Math.min(var3, var4) / 2));
         boolean var8 = Backdrop.draw(var0, var1, var2, var3, var4, var5, var6);
         int var9 = var7 >>> 24;
         if (!var8) {
            var9 = Math.min(255, Math.round(var9 * 1.35F + 30.0F));
         }

         rect(var0, var1, var2, var3, var4, var5, alphaOf(var9 << 24 | var7 & 16777215, var6));
      }
   }

   public static void rim(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6) {
      if (var3 > 2 && var4 > 2 && !(var6 <= 0.01F)) {
         var5 = Math.max(1, Math.min(var5, Math.min(var3, var4) / 2));
         if (sdf(var0, var1, var2, var3, var4, var5, 3, 0.85F, alphaOf(-1627389953, var6))) {
            return;
         }

         outline(var0, var1, var2, var3, var4, var5, alphaOf(822083583, var6));
         int var7 = var1 + var3 / 2;
         int var8 = Math.max(2, var5);
         if (var3 > var8 * 2 + 4) {
            horizontalGradient(var0, var1 + var8, var2, var7, var2 + 1, alphaOf(16777215, var6), alphaOf(1811939327, var6));
            horizontalGradient(var0, var7, var2, var1 + var3 - var8, var2 + 1, alphaOf(1811939327, var6), alphaOf(16777215, var6));
         }
      }
   }

   public static void frostHeavy(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, int var7) {
      if (var3 > 0 && var4 > 0 && !(var6 <= 0.01F)) {
         var5 = Math.max(0, Math.min(var5, Math.min(var3, var4) / 2));
         boolean var8 = Backdrop.drawHeavy(var0, var1, var2, var3, var4, var5, var6);
         int var9 = var7 >>> 24;
         if (!var8) {
            var9 = Math.min(255, Math.round(var9 * 1.35F + 30.0F));
         }

         rect(var0, var1, var2, var3, var4, var5, alphaOf(var9 << 24 | var7 & 16777215, var6));
      }
   }

   public static void liquid(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, boolean var7) {
      liquid(var0, var1, var2, var3, var4, var5, var6, var7, true);
   }

   public static void liquid(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, boolean var7, boolean var8) {
      if (var3 > 0 && var4 > 0 && !(var6 <= 0.01F)) {
         var5 = Math.max(0, Math.min(var5, Math.min(var3, var4) / 2));
         liquidBody(var0, var1, var2, var3, var4, var5, var6, var7);
         if (var8 && Theme.shimmer()) {
            shimmer(var0, var1, var2, var3, var4, var6);
         }
      }
   }

   public static void shimmer(DrawContext var0, int var1, int var2, int var3, int var4, float var5) {
      if (var3 > 6 && var4 > 6 && !(var5 <= 0.01F)) {
         double var6 = System.nanoTime() / 1.0E9;
         float var8 = 4.6F;
         float var9 = 1.5F;
         float var10 = (float)((var6 + var1 * 0.003 + var2 * 0.0015) % var8);
         if (!(var10 > var9)) {
            float var11 = var10 / var9;
            float var12 = var11 * var11 * (3.0F - 2.0F * var11);
            float var13 = var4 * 0.6F;
            float var14 = var3 + var13 * 2.0F + 24.0F;
            float var15 = var1 - var13 - 12.0F + var14 * var12;
            float var16 = var5 * (float)Math.sin(var11 * Math.PI);
            int var17 = alphaOf(587202559, var16);
            int var18 = alphaOf(1191182335, var16);
            float var19 = Math.max(6.0F, Math.min(var4 * 0.5F, 22.0F));
            var0.enableScissor(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + var4 - 1);
            polyline(
               var0,
               new float[]{var15 - var13 / 2.0F, var15 + var13 / 2.0F},
               new float[]{var2 + var4 + 2.0F, var2 - 2.0F},
               new float[]{var19, var19},
               new int[]{var17, var17},
               2
            );
            polyline(
               var0,
               new float[]{var15 - var13 / 2.0F + var19 * 0.7F, var15 + var13 / 2.0F + var19 * 0.7F},
               new float[]{var2 + var4 + 2.0F, var2 - 2.0F},
               new float[]{1.4F, 1.4F},
               new int[]{var18, var18},
               2
            );
            var0.disableScissor();
         }
      }
   }

   private static void liquidBody(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, boolean var7) {
      if (!Backdrop.glass(var0, var1, var2, var3, var4, var5, var6, bend(var3, var4), Theme.glassTint())) {
         if (var5 > 2 && var5 * 2 >= Math.min(var3, var4) - 1) {
            liquidRound(var0, var1, var2, var3, var4, var5, var6, var7);
         } else {
            float var8 = bend(var3, var4);
            Backdrop.draw(var0, var1, var2, var3, var4, var5, var6, var8);
            rect(var0, var1, var2, var3, var4, var5, alphaOf((var7 ? 1543503872 : 1677721600) | Theme.glassTint(), var6));
            rect(var0, var1, var2, var3, var4, var5, alphaOf(117440511, var6));
            sheen(var0, var1, var2, var3, var4, var5, alphaOf(251658239, var6));
            int var9 = Math.max(2, var4 * 2 / 5);
            int var10 = Math.max(1, var5 / 2);
            if (var4 > var5 * 2 + 2 && var3 > var10 * 2) {
               var0.fillGradient(
                  var1 + var10, var2 + var4 - var9, var1 + var3 - var10, var2 + var4 - Math.max(1, var5 / 2), alphaOf(0, var6), alphaOf(369098752, var6)
               );
            }

            int var11 = Math.max(1, Math.round(var8 / 2.5F));

            for (int var12 = 0; var12 < var11; var12++) {
               int var13 = 3 + var12 * 2;
               if (var3 <= var13 * 2 + 2 || var4 <= var13 * 2 + 2) {
                  break;
               }

               float var14 = 1.0F - (float)var12 / var11;
               outline(
                  var0,
                  var1 + var13,
                  var2 + var13,
                  var3 - var13 * 2,
                  var4 - var13 * 2,
                  Math.max(1, var5 - var13),
                  alphaOf(Math.round(12.0F * var14 * var14) << 24 | 16777215, var6)
               );
            }

            outline(var0, var1, var2, var3, var4, var5, alphaOf(1090519039, var6));
            if (var3 > 4 && var4 > 4) {
               outline(var0, var1 + 1, var2 + 1, var3 - 2, var4 - 2, Math.max(1, var5 - 1), alphaOf(704643072, var6));
            }

            if (var3 > 6 && var4 > 6) {
               outline(var0, var1 + 2, var2 + 2, var3 - 4, var4 - 4, Math.max(1, var5 - 2), alphaOf(352321535, var6));
            }

            int var19 = alphaOf(-1090519041, var6);
            int var20 = alphaOf(2046820352 | Theme.glassRim(), var6);
            int var21 = alphaOf(16777215, var6);
            arcs(var0, var1, var2, var3, var4, var5, var19, 1);
            arcs(var0, var1, var2, var3, var4, var5, var20, 8);
            int var15 = var3 - var5 * 2;
            int var16 = var4 - var5 * 2;
            if (var15 > 2) {
               horizontalGradient(var0, var1 + var5, var2, var1 + var3 - var5, var2 + 1, var19, var21);
               horizontalGradient(var0, var1 + var5, var2 + var4 - 1, var1 + var3 - var5, var2 + var4, var21, var20);
            }

            if (var15 > 8 && var4 > 6) {
               int var17 = var1 + var5 + var15 / 2;
               int var18 = alphaOf(788529151, var6);
               horizontalGradient(var0, var1 + var5, var2 + 1, var17, var2 + 2, var21, var18);
               horizontalGradient(var0, var17, var2 + 1, var1 + var3 - var5, var2 + 2, var18, var21);
            }

            if (var16 > 2) {
               var0.fillGradient(var1, var2 + var5, var1 + 1, var2 + var4 - var5, var19, var21);
               var0.fillGradient(var1 + var3 - 1, var2 + var5, var1 + var3, var2 + var4 - var5, var21, var20);
            }
         }
      }
   }

   public static void chip(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, float var7) {
      if (var3 > 0 && var4 > 0 && !(var7 <= 0.01F)) {
         var5 = Math.max(1, Math.min(var5, Math.min(var3, var4) / 2));
         rect(var0, var1, var2, var3, var4, var5, alphaOf(872415232, var7));
         if (var6 > 0.01F) {
            rect(var0, var1, var2, var3, var4, var5, alphaOf(Math.round(14.0F * var6) << 24 | 16777215, var7));
         }

         int var8 = var3 - var5 * 2;
         if (var8 > 4 && var4 > 8) {
            int var9 = Math.max(2, Math.min(6, var4 / 5));
            var0.fillGradient(var1 + var5 / 2, var2 + 1, var1 + var3 - var5 / 2, var2 + 1 + var9, alphaOf(738197504, var7), alphaOf(0, var7));
         }

         outline(var0, var1, var2, var3, var4, var5, alphaOf(Math.round(22.0F + 38.0F * var6) << 24 | 16777215, var7));
         if (var8 > 4 && var4 > 6) {
            int var13 = var1 + var5 + var8 / 2;
            int var10 = alphaOf(16777215, var7);
            int var11 = alphaOf(Math.round(38.0F + 42.0F * var6) << 24 | 16777215, var7);
            horizontalGradient(var0, var1 + var5, var2 + var4 - 1, var13, var2 + var4, var10, var11);
            horizontalGradient(var0, var13, var2 + var4 - 1, var1 + var3 - var5, var2 + var4, var11, var10);
         }
      }
   }

   private static void arcs(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (var6 >>> 24 != 0 && var3 > 0 && var4 > 0) {
         ensureCreated();
         var5 = Math.max(1, Math.min(var5, Math.min(var3, var4) / 2));
         GuiBatch var8 = BATCH.reset();
         corners(var8, var1, var2, var3, var4, var5, var7);
         var8.submitTextured(var0, class_10799.field_56883, disc(var5, scale(var0), true), var6);
      }
   }

   public static void sheen(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var6 >>> 24 != 0 && var3 > 0 && var4 > 0) {
         int var7 = Math.max(1, var5);
         rect(var0, var1, var2, var3, var7, var7, var6, 3);
         int var8 = Math.min(var4 - var5, Math.max(var7 + 2, var4 * 3 / 5));
         if (var8 > var7) {
            var0.fillGradient(var1, var2 + var7, var1 + var3, var2 + var8, var6, var6 & 16777215);
         }
      }
   }

   private static int alphaOf(int var0, float var1) {
      int var2 = Math.round((var0 >>> 24) * Math.max(0.0F, Math.min(1.0F, var1)));
      return var2 << 24 | var0 & 16777215;
   }

   public static void polygon(DrawContext var0, float[] var1, int var2) {
      if (var2 >>> 24 != 0) {
         polygon(var0, var1, new int[]{var2, var2, var2, var2});
      }
   }

   public static void polygon(DrawContext var0, float[] var1, int[] var2) {
      if (var1.length >= 8 && var2.length >= 4) {
         ensureCreated();
         GuiQuads var3 = LINES.reset();
         var3.quad(var1, CENTER_UV, var2);
         var3.submit(var0, class_10799.field_56883, CIRCLE);
      }
   }

   public static void fan(DrawContext var0, float var1, float var2, float[] var3, float[] var4, int var5, int var6, int var7) {
      if (var5 >= 3 && (var6 >>> 24 != 0 || var7 >>> 24 != 0)) {
         ensureCreated();
         float var8 = 1.1F / Math.max(0.5F, pixelsPerUnit(var0));
         int var9 = var7 & 16777215;
         GuiQuads var10 = LINES.reset();

         for (int var11 = 0; var11 < var5; var11++) {
            int var12 = (var11 + 1) % var5;
            float var13 = var3[var11];
            float var14 = var4[var11];
            float var15 = var3[var12];
            float var16 = var4[var12];
            var10.quad(new float[]{var1, var2, var1, var2, var15, var16, var13, var14}, CENTER_UV, new int[]{var6, var6, var7, var7});
            float var17 = var13 - var1;
            float var18 = var14 - var2;
            float var19 = Math.max(1.0E-4F, (float)Math.sqrt(var17 * var17 + var18 * var18));
            float var20 = var15 - var1;
            float var21 = var16 - var2;
            float var22 = Math.max(1.0E-4F, (float)Math.sqrt(var20 * var20 + var21 * var21));
            var10.quad(
               new float[]{
                  var13,
                  var14,
                  var15,
                  var16,
                  var15 + var20 / var22 * var8,
                  var16 + var21 / var22 * var8,
                  var13 + var17 / var19 * var8,
                  var14 + var18 / var19 * var8
               },
               CENTER_UV,
               new int[]{var7, var7, var9, var9}
            );
         }

         var10.submit(var0, class_10799.field_56883, CIRCLE);
      }
   }

   public static void polyline(DrawContext var0, float[] var1, float[] var2, float[] var3, int[] var4, int var5) {
      if (var5 >= 2) {
         ensureCreated();
         float var6 = 1.1F / Math.max(0.5F, pixelsPerUnit(var0));
         GuiQuads var7 = LINES.reset();

         for (int var8 = 0; var8 + 1 < var5; var8++) {
            float var9 = var1[var8];
            float var10 = var2[var8];
            float var11 = var1[var8 + 1];
            float var12 = var2[var8 + 1];
            float var13 = var11 - var9;
            float var14 = var12 - var10;
            float var15 = (float)Math.sqrt(var13 * var13 + var14 * var14);
            if (!(var15 < 1.0E-4F)) {
               float var16 = -var14 / var15;
               float var17 = var13 / var15;
               float var18 = var3[var8] / 2.0F;
               float var19 = var3[var8 + 1] / 2.0F;
               int var20 = var4[var8];
               int var21 = var4[var8 + 1];
               int var22 = var20 & 16777215;
               int var23 = var21 & 16777215;
               if (var20 >>> 24 != 0 || var21 >>> 24 != 0) {
                  var7.quad(
                     new float[]{
                        var9 + var16 * var18,
                        var10 + var17 * var18,
                        var11 + var16 * var19,
                        var12 + var17 * var19,
                        var11 - var16 * var19,
                        var12 - var17 * var19,
                        var9 - var16 * var18,
                        var10 - var17 * var18
                     },
                     CENTER_UV,
                     new int[]{var20, var21, var21, var20}
                  );
                  float var24 = var18 + var6;
                  float var25 = var19 + var6;
                  var7.quad(
                     new float[]{
                        var9 + var16 * var24,
                        var10 + var17 * var24,
                        var11 + var16 * var25,
                        var12 + var17 * var25,
                        var11 + var16 * var19,
                        var12 + var17 * var19,
                        var9 + var16 * var18,
                        var10 + var17 * var18
                     },
                     CENTER_UV,
                     new int[]{var22, var23, var21, var20}
                  );
                  var7.quad(
                     new float[]{
                        var9 - var16 * var18,
                        var10 - var17 * var18,
                        var11 - var16 * var19,
                        var12 - var17 * var19,
                        var11 - var16 * var25,
                        var12 - var17 * var25,
                        var9 - var16 * var24,
                        var10 - var17 * var24
                     },
                     CENTER_UV,
                     new int[]{var20, var21, var23, var22}
                  );
               }
            }
         }

         var7.submit(var0, class_10799.field_56883, CIRCLE);
      }
   }

   public static void glow(DrawContext var0, int var1, int var2, int var3, int var4) {
      if (var4 >>> 24 != 0 && var3 > 0) {
         ensureCreated();
         var0.method_25293(class_10799.field_56883, GLOW, var1 - var3, var2 - var3, 0.0F, 0.0F, var3 * 2, var3 * 2, 128, 128, 128, 128, var4);
      }
   }

   public static void softDot(DrawContext var0, float var1, float var2, float var3, int var4) {
      if (var4 >>> 24 != 0 && !(var3 <= 0.0F)) {
         ensureCreated();
         dev.sober.compat.Matriz2D var5 = dev.sober.compat.Matriz2D.of(var0);
         var5.pushMatrix();
         var5.translate(var1, var2);
         float var6 = var3 / 16.0F;
         var5.scale(var6, var6);
         var0.method_25293(class_10799.field_56883, GLOW, -16, -16, 0.0F, 0.0F, 32, 32, 128, 128, 128, 128, var4);
         var5.popMatrix();
      }
   }

   public static void horizontalGradient(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var3 > var1 && var4 > var2) {
         dev.sober.compat.Matriz2D var7 = dev.sober.compat.Matriz2D.of(var0);
         var7.pushMatrix();
         var7.translate(var1, var4);
         var7.rotate((float) (-Math.PI / 2));
         var0.fillGradient(0, 0, var4 - var2, var3 - var1, var5, var6);
         var7.popMatrix();
      }
   }

   public static void wave(DrawContext var0, int var1, int var2, int var3, int var4) {
      if (var4 >>> 24 != 0 && var3 > 0) {
         ensureCreated();
         var0.method_25293(class_10799.field_56883, WAVE, var1 - var3, var2 - var3, 0.0F, 0.0F, var3 * 2, var3 * 2, 256, 256, 256, 256, var4);
      }
   }

   public static void logo(DrawContext var0, int var1, int var2, int var3, int var4) {
      if (var4 >>> 24 != 0) {
         ensureCreated();
         int var5 = logoIndex(var3);
         int var6 = LOGO_SIZES[var5];
         var0.method_25293(class_10799.field_56883, LOGOS[var5], var1, var2, 0.0F, 0.0F, var3, var3, var6, var6, var6, var6, var4);
      }
   }

   public static void brand(DrawContext var0, int var1, int var2, int var3, float var4, int var5) {
      if (var5 >>> 24 != 0) {
         int var6 = Math.max(8, Math.min(384, Math.round(var3 * var4 * pixelScale())));
         Identifier var7 = brandTexture(var6);
         if (var7 != null) {
            var0.method_25293(class_10799.field_56883, var7, var1, var2, 0.0F, 0.0F, var3, var3, var6, var6, var6, var6, var5);
         }
      }
   }

   private static Identifier brandTexture(int var0) {
      Identifier var1 = BRANDS.get(var0);
      if (var1 != null) {
         return var1;
      } else {
         label42:
         if (brandSource != null) {
            if (BRANDS.size() >= 12) {
               Iterator var8 = BRANDS.entrySet().iterator();
               MinecraftClient.getInstance().getTextureManager().destroyTexture((Identifier)((Entry)var8.next()).getValue());
               var8.remove();
            }

            Identifier var9 = Identifier.of("sober", "dynamic/brand_" + var0);
            register(var9, downscale(brandSource, var0, 1.7F));
            BRANDS.put(var0, var9);
            return var9;
         } else if (brandFailed) {
            return null;
         } else {
            try (InputStream var2 = MinecraftClient.getInstance().getResourceManager().open(Identifier.of("sober", "textures/gui/brand.png"))) {
               brandSource = NativeImage.read(var2);
               break label42;
            } catch (Exception var7) {
               brandFailed = true;
               SoberClient.LOG.error("Could not load brand logo", var7);
               return null;
            }
         }
      }
   }

   public static void brandCrisp(DrawContext var0, float var1, float var2, float var3, int var4) {
      if (var4 >>> 24 != 0 && !(var3 <= 0.0F)) {
         int var5 = Math.max(8, Math.min(384, Math.round(var3 * pixelsPerUnit(var0))));
         Identifier var6 = brandTexture(var5);
         if (var6 != null) {
            Window var7 = MinecraftClient.getInstance().getWindow();
            float var8 = (float)var7.getFramebufferHeight() / Math.max(1, var7.getScaledHeight());
            dev.sober.compat.Matriz2D var9 = dev.sober.compat.Matriz2D.of(var0);
            Vector2f var10 = var9.transformPosition(var1, var2, new Vector2f());
            int var11 = Math.round(var10.x * var8);
            int var12 = Math.round(var10.y * var8);
            var9.pushMatrix();
            var9.identity();
            var9.scale(1.0F / var8, 1.0F / var8);
            var0.method_25293(class_10799.field_56883, var6, var11, var12, 0.0F, 0.0F, var5, var5, var5, var5, var5, var5, var4);
            var9.popMatrix();
         }
      }
   }

   static float pixelsPerUnit(DrawContext var0) {
      dev.sober.compat.Matriz2D var1 = dev.sober.compat.Matriz2D.of(var0);
      double var2 = Math.max(Math.sqrt(var1.m00() * var1.m00() + var1.m01() * var1.m01()), Math.sqrt(var1.m10() * var1.m10() + var1.m11() * var1.m11()));
      if (!(var2 > 0.01)) {
         var2 = 1.0;
      }

      Window var4 = MinecraftClient.getInstance().getWindow();
      return (float)(var2 * var4.getFramebufferHeight() / Math.max(1, var4.getScaledHeight()));
   }

   static Identifier brandStep(float var0, boolean var1) {
      int var2 = BRAND_STEPS[BRAND_STEPS.length - 1];

      for (int var6 : BRAND_STEPS) {
         if (var6 >= var0) {
            var2 = var6;
            break;
         }
      }

      if (brandSource == null && brandTexture(var2) == null) {
         return null;
      } else {
         int var7 = var2;
         return (var1 ? BRAND_WHITE : BRAND_STEP).computeIfAbsent(var7, var2x -> {
            NativeImage var3 = downscale(brandSource, var7, 1.7F);
            if (var1) {
               for (int var4 = 0; var4 < var7; var4++) {
                  for (int var5 = 0; var5 < var7; var5++) {
                     var3.method_61941(var5, var4, var3.method_61940(var5, var4) & 0xFF000000 | 16777215);
                  }
               }
            }

            Identifier var6x = Identifier.of("sober", "dynamic/brand_" + (var1 ? "white_" : "step_") + var7);
            register(var6x, var3);
            return var6x;
         });
      }
   }

   private static NativeImage downscale(NativeImage var0, int var1, float var2) {
      int var3 = var0.getWidth();
      int var4 = var0.getHeight();
      float var5 = (float)var3 / var1;
      float var6 = (float)var4 / var1;
      NativeImage var7 = new NativeImage(var1, var1, false);

      for (int var8 = 0; var8 < var1; var8++) {
         float var9 = var8 * var6;
         float var10 = var9 + var6;

         for (int var11 = 0; var11 < var1; var11++) {
            float var12 = var11 * var5;
            float var13 = var12 + var5;
            double var14 = 0.0;
            double var16 = 0.0;
            double var18 = 0.0;
            double var20 = 0.0;
            double var22 = 0.0;

            for (int var24 = (int)var9; var24 < Math.min(var4, (int)Math.ceil(var10)); var24++) {
               float var25 = Math.min(var10, (float)(var24 + 1)) - Math.max(var9, (float)var24);

               for (int var26 = (int)var12; var26 < Math.min(var3, (int)Math.ceil(var13)); var26++) {
                  float var27 = var25 * (Math.min(var13, (float)(var26 + 1)) - Math.max(var12, (float)var26));
                  int var28 = var0.method_61940(var26, var24);
                  double var29 = (var28 >>> 24) / 255.0 * var27;
                  var14 += var29;
                  var16 += (var28 >> 16 & 0xFF) * var29;
                  var18 += (var28 >> 8 & 0xFF) * var29;
                  var20 += (var28 & 0xFF) * var29;
                  var22 += var27;
               }
            }

            if (!(var14 <= 0.0) && !(var22 <= 0.0)) {
               int var31 = (int)Math.round(Math.min(1.0, var14 / var22 * var2) * 255.0);
               var7.method_61941(
                  var11, var8, var31 << 24 | (int)Math.round(var16 / var14) << 16 | (int)Math.round(var18 / var14) << 8 | (int)Math.round(var20 / var14)
               );
            } else {
               var7.method_61941(var11, var8, 0);
            }
         }
      }

      return var7;
   }

   static {
      for (int var0 = 0; var0 < LOGO_SIZES.length; var0++) {
         LOGOS[var0] = Identifier.of("sober", "dynamic/logo_" + LOGO_SIZES[var0]);
      }

      WAVE = Identifier.of("sober", "dynamic/wave");
      TRIANGLE = Identifier.of("sober", "dynamic/triangle");
      RINGS = new HashMap<>();
      DISCS = new HashMap<>();
      LENSES = new HashMap<>();
      BRANDS = new LinkedHashMap<>();
      BATCH = new GuiBatch();
      LINES = new GuiQuads();
      CENTER_UV = new float[]{0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F};
      BRAND_STEPS = new int[]{32, 48, 64, 96, 128, 192, 256, 384};
      BRAND_WHITE = new HashMap<>();
      BRAND_STEP = new HashMap<>();
   }

   private static final class LinearTexture extends NativeImageBackedTexture {
      LinearTexture(Supplier<String> var1, NativeImage var2) {
         super(var1, var2);
      }

      public class_12137 method_75484() {
         return RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false);
      }
   }
}
