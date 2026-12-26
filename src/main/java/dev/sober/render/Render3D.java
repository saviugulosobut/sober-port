package dev.sober.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import dev.sober.SoberClient;
import dev.sober.gui.Smooth;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.class_10799;
import net.minecraft.class_12245;
import net.minecraft.class_12247;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class Render3D {
   private static final RenderPipeline QUADS_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56860})
      .withLocation(Identifier.of("sober", "pipeline/esp_quads"))
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .build();
   private static final RenderPipeline DEPTH_QUADS_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56860})
      .withLocation(Identifier.of("sober", "pipeline/depth_quads"))
      .withCull(false)
      .withDepthWrite(false)
      .build();
   private static final RenderPipeline LOGO_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(Identifier.of("sober", "pipeline/esp_logo"))
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .build();
   private static final RenderPipeline DECAL_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(Identifier.of("sober", "pipeline/decal"))
      .withCull(false)
      .withDepthWrite(false)
      .build();
   private static final RenderPipeline GLOW_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(Identifier.of("sober", "pipeline/glow_add"))
      .withCull(false)
      .withDepthWrite(false)
      .withBlend(BlendFunction.LIGHTNING)
      .build();
   private static final RenderPipeline GLOW_XRAY_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(Identifier.of("sober", "pipeline/glow_add_xray"))
      .withCull(false)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.LIGHTNING)
      .build();
   public static final String[] GLOW_KINDS = new String[]{"dot", "spark", "ribbon", "ring", "puff", "flake"};
   private static final RenderPipeline TINT_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(Identifier.of("sober", "pipeline/glow_tint"))
      .withCull(false)
      .withDepthWrite(false)
      .withBlend(BlendFunction.TRANSLUCENT)
      .build();
   private static final RenderPipeline TINT_XRAY_PIPELINE = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(Identifier.of("sober", "pipeline/glow_tint_xray"))
      .withCull(false)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
      .build();
   private static final RenderLayer[] GLOW = new RenderLayer[GLOW_KINDS.length * 4];
   private static boolean glowTextures;
   private final VertexConsumer[] glowBuffers = new VertexConsumer[GLOW_KINDS.length * 4];
   private static final int[] LOGO_SIZES = new int[]{256, 128, 64, 32, 16};
   private static final int[] DECAL_SIZES = new int[]{512, 256, 128, 64, 32};
   private static final RenderLayer[] LOGOS = new RenderLayer[LOGO_SIZES.length];
   private static final Map<String, RenderLayer[]> DECALS = new HashMap<>();
   private static final RenderLayer DEPTH_QUADS;
   private static final RenderLayer QUADS;
   private static final RenderLayer LINE_QUADS;
   private static final RenderLayer DEPTH_LINE_QUADS;
   private static boolean logosCreated;
   private final Immediate immediate;
   private double camX;
   private double camY;
   private double camZ;
   private double lookX;
   private double lookY;
   private double lookZ;
   private double pixelScale = 0.001;
   private double viewHalfAngle = Math.PI;
   private boolean depthTest;
   private VertexConsumer quads;
   private VertexConsumer depthQuads;
   private VertexConsumer lineQuads;
   private VertexConsumer depthLineQuads;
   private float lineWidth = 2.0F;
   private float alpha = 1.0F;
   private final double[] axes = new double[6];
   private static volatile long lastTracer;

   public Render3D() {
      LinkedHashMap var1 = new LinkedHashMap();
      var1.put(DEPTH_QUADS, new BufferAllocator(1048576));
      var1.put(QUADS, new BufferAllocator(1048576));

      for (RenderLayer var5 : LOGOS) {
         var1.put(var5, new BufferAllocator(4096));
      }

      for (byte var6 = 1; var6 < GLOW.length; var6 += 2) {
         var1.put(GLOW[var6], new BufferAllocator(262144));
      }

      for (byte var7 = 0; var7 < GLOW.length; var7 += 2) {
         var1.put(GLOW[var7], new BufferAllocator(262144));
      }

      var1.put(LINE_QUADS, new BufferAllocator(2097152));
      var1.put(DEPTH_LINE_QUADS, new BufferAllocator(524288));
      this.immediate = VertexConsumerProvider.immediate(var1, new BufferAllocator(65536));
   }

   private static void createLogos() {
      if (!logosCreated) {
         logosCreated = true;

         try (InputStream var0 = MinecraftClient.getInstance().getResourceManager().open(Identifier.of("sober", "textures/logo_mask.png"))) {
            NativeImage var1 = NativeImage.read(var0);

            for (int var2 = 0; var2 < LOGO_SIZES.length; var2++) {
               int var3 = LOGO_SIZES[var2];
               NativeImage var4 = new NativeImage(var3, var3, false);
               int var5 = var1.getWidth() / var3;

               for (int var6 = 0; var6 < var3; var6++) {
                  for (int var7 = 0; var7 < var3; var7++) {
                     long var8 = 0L;
                     long var10 = 0L;
                     long var12 = 0L;
                     long var14 = 0L;

                     for (int var16 = 0; var16 < var5; var16++) {
                        for (int var17 = 0; var17 < var5; var17++) {
                           int var18 = var1.method_61940(var6 * var5 + var16, var7 * var5 + var17);
                           int var19 = var18 >>> 24;
                           var8 += var19;
                           var10 += (long)(var18 >> 16 & 0xFF) * var19;
                           var12 += (long)(var18 >> 8 & 0xFF) * var19;
                           var14 += (long)(var18 & 0xFF) * var19;
                        }
                     }

                     int var24 = var5 * var5;
                     int var25 = (int)(var8 / var24);
                     int var26 = var8 == 0L ? 255 : (int)(var10 / var8);
                     int var27 = var8 == 0L ? 255 : (int)(var12 / var8);
                     int var20 = var8 == 0L ? 255 : (int)(var14 / var8);
                     var4.method_61941(var6, var7, var25 << 24 | var26 << 16 | var27 << 8 | var20);
                  }
               }

               Smooth.register(Identifier.of("sober", "dynamic/logo_mask_" + var3), var4);
            }

            var1.close();
         } catch (Exception var23) {
            SoberClient.LOG.error("Could not load logo mask", var23);
         }
      }
   }

   private static RenderLayer[] decalLayers(String var0) {
      if (DECALS.containsKey(var0)) {
         return DECALS.get(var0);
      } else {
         RenderLayer[] var1 = null;

         try (InputStream var2 = MinecraftClient.getInstance().getResourceManager().open(Identifier.of("sober", "textures/" + var0 + ".png"))) {
            NativeImage var3 = NativeImage.read(var2);
            String var4 = var0.replace('/', '_');
            var1 = new RenderLayer[DECAL_SIZES.length];

            for (int var5 = 0; var5 < DECAL_SIZES.length; var5++) {
               int var6 = DECAL_SIZES[var5];

               while (var3.getWidth() > var6) {
                  var3 = half(var3);
               }

               Identifier var7 = Identifier.of("sober", "dynamic/decal_" + var4 + "_" + var6);
               NativeImage var8 = new NativeImage(var3.getWidth(), var3.getHeight(), false);
               var8.copyFrom(var3);
               Smooth.register(var7, var8);
               var1[var5] = RenderLayer.method_75940(
                  "sober_decal_" + var4 + "_" + var6,
                  class_12247.method_75927(DECAL_PIPELINE)
                     .method_76560(
                        "Sampler0",
                        var7,
                        () -> RenderSystem.getSamplerCache()
                           .method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false)
                     )
                     .method_75937()
                     .method_75938()
               );
            }

            var3.close();
         } catch (Exception var11) {
            SoberClient.LOG.error("Could not load decal {}", var0, var11);
         }

         DECALS.put(var0, var1);
         return var1;
      }
   }

   private static NativeImage half(NativeImage var0) {
      int var1 = Math.max(1, var0.getWidth() / 2);
      int var2 = Math.max(1, var0.getHeight() / 2);
      NativeImage var3 = new NativeImage(var1, var2, false);

      for (int var4 = 0; var4 < var2; var4++) {
         for (int var5 = 0; var5 < var1; var5++) {
            long var6 = 0L;
            long var8 = 0L;
            long var10 = 0L;
            long var12 = 0L;

            for (int var14 = 0; var14 < 4; var14++) {
               int var15 = var0.method_61940(Math.min(var0.getWidth() - 1, var5 * 2 + (var14 & 1)), Math.min(var0.getHeight() - 1, var4 * 2 + (var14 >> 1)));
               int var16 = var15 >>> 24;
               var6 += var16;
               var8 += (long)(var15 >> 16 & 0xFF) * var16;
               var10 += (long)(var15 >> 8 & 0xFF) * var16;
               var12 += (long)(var15 & 0xFF) * var16;
            }

            int var17 = var6 == 0L ? 0 : (int)(var8 / var6);
            int var18 = var6 == 0L ? 0 : (int)(var10 / var6);
            int var19 = var6 == 0L ? 0 : (int)(var12 / var6);
            var3.method_61941(var5, var4, (int)(var6 / 4L) << 24 | var17 << 16 | var18 << 8 | var19);
         }
      }

      var0.close();
      return var3;
   }

   public void decal(String var1, double var2, double var4, double var6, double var8, double var10, Color var12) {
      var12 = this.apply(var12);
      if (var12.a() > 0 && !(var8 <= 0.0)) {
         RenderLayer[] var13 = decalLayers(var1);
         if (var13 != null) {
            double var14 = var8 / this.pixel(var2, var4, var6);
            int var16 = 0;

            for (int var17 = DECAL_SIZES.length - 1; var17 >= 0; var17--) {
               if (DECAL_SIZES[var17] >= var14) {
                  var16 = var17;
                  break;
               }
            }

            VertexConsumer var35 = this.immediate.method_73477(var13[var16]);
            int var18 = var12.packed();
            double var19 = var8 / 2.0;
            double[][] var21 = new double[][]{{-var19, -var19, 0.0, 0.0}, {-var19, var19, 0.0, 1.0}, {var19, var19, 1.0, 1.0}, {var19, -var19, 1.0, 0.0}};
            double var22 = Math.cos(var10);
            double var24 = Math.sin(var10);

            for (double[] var29 : var21) {
               double var30 = var2 + var29[0] * var22 - var29[1] * var24;
               double var32 = var6 + var29[0] * var24 + var29[1] * var22;
               var35.vertex((float)(var30 - this.camX), (float)(var4 - this.camY), (float)(var32 - this.camZ))
                  .texture((float)var29[2], (float)var29[3])
                  .color(var18);
            }
         }
      }
   }

   public void begin(Vec3d var1, float var2, float var3) {
      this.camX = var1.x;
      this.camY = var1.y;
      this.camZ = var1.z;
      Vec3d var4 = Vec3d.fromPolar(var2, var3);
      this.lookX = var4.x;
      this.lookY = var4.y;
      this.lookZ = var4.z;
      this.computeAxes();
      MinecraftClient var5 = MinecraftClient.getInstance();
      double var6 = Math.toRadians(var5.options.getFov().getValue().intValue());
      this.pixelScale = 2.0 * Math.tan(var6 / 2.0) / Math.max(1, var5.getWindow().getFramebufferHeight());
      double var8 = (double)var5.getWindow().getFramebufferWidth() / Math.max(1, var5.getWindow().getFramebufferHeight());
      double var10 = Math.min(Math.toRadians(170.0), var6 * 1.5);
      this.viewHalfAngle = Math.atan(Math.tan(var10 / 2.0) * Math.sqrt(1.0 + var8 * var8)) + Math.toRadians(4.0);
      this.quads = null;
      this.depthQuads = null;
      this.lineQuads = null;
      this.depthLineQuads = null;
      this.depthTest = false;
      Arrays.fill(this.glowBuffers, null);
      createLogos();
      createGlowTextures();
   }

   public VertexConsumer glow(int var1, boolean var2) {
      return this.glow(var1, var2, false);
   }

   public VertexConsumer glow(int var1, boolean var2, boolean var3) {
      int var4 = (var1 * 2 + (var2 ? 1 : 0)) * 2 + (var3 ? 1 : 0);
      if (this.glowBuffers[var4] == null) {
         this.glowBuffers[var4] = this.immediate.method_73477(GLOW[var4]);
      }

      return this.glowBuffers[var4];
   }

   public double camX() {
      return this.camX;
   }

   public double camY() {
      return this.camY;
   }

   public double camZ() {
      return this.camZ;
   }

   public double pixelAt(double var1, double var3, double var5) {
      return this.pixel(var1, var3, var5);
   }

   public float alpha() {
      return this.alpha;
   }

   private static void createGlowTextures() {
      if (!glowTextures) {
         glowTextures = true;

         for (String var3 : GLOW_KINDS) {
            Smooth.register(Identifier.of("sober", "dynamic/glow_" + var3), Glow.texture(var3));
         }
      }
   }

   public void end() {
      this.immediate.draw();
      Arrays.fill(this.glowBuffers, null);
      this.quads = null;
      this.depthQuads = null;
      this.lineQuads = null;
      this.depthLineQuads = null;
   }

   public void setDepthTest(boolean var1) {
      this.depthTest = var1;
   }

   public Vec3d cameraPos() {
      return new Vec3d(this.camX, this.camY, this.camZ);
   }

   public void setLineWidth(float var1) {
      this.lineWidth = var1;
   }

   private double depth(double var1, double var3, double var5) {
      return Math.max(0.05, (var1 - this.camX) * this.lookX + (var3 - this.camY) * this.lookY + (var5 - this.camZ) * this.lookZ);
   }

   private double pixel(double var1, double var3, double var5) {
      return this.depth(var1, var3, var5) * this.pixelScale;
   }

   private VertexConsumer lineQuads() {
      if (this.depthTest) {
         if (this.depthLineQuads == null) {
            this.depthLineQuads = this.immediate.method_73477(DEPTH_LINE_QUADS);
         }

         return this.depthLineQuads;
      } else {
         if (this.lineQuads == null) {
            this.lineQuads = this.immediate.method_73477(LINE_QUADS);
         }

         return this.lineQuads;
      }
   }

   private static void vertex(VertexConsumer var0, double var1, double var3, double var5, int var7) {
      var0.vertex((float)var1, (float)var3, (float)var5).color(var7);
   }

   private void strip(double var1, double var3, double var5, double var7, double var9, double var11, int var13, int var14) {
      double var15 = var1 - this.camX;
      double var17 = var3 - this.camY;
      double var19 = var5 - this.camZ;
      double var21 = var7 - this.camX;
      double var23 = var9 - this.camY;
      double var25 = var11 - this.camZ;
      double var27 = var21 - var15;
      double var29 = var23 - var17;
      double var31 = var25 - var19;
      if (!(var27 * var27 + var29 * var29 + var31 * var31 < 1.0E-12)) {
         double var33 = var29 * var19 - var31 * var17;
         double var35 = var31 * var15 - var27 * var19;
         double var37 = var27 * var17 - var29 * var15;
         double var39 = Math.sqrt(var33 * var33 + var35 * var35 + var37 * var37);
         if (var39 < 1.0E-9) {
            var33 = -var31;
            var35 = 0.0;
            var37 = var27;
            var39 = Math.sqrt(var33 * var33 + var27 * var27);
            if (var39 < 1.0E-9) {
               var33 = 1.0;
               var37 = 0.0;
               var39 = 1.0;
            }
         }

         var33 /= var39;
         var35 /= var39;
         var37 /= var39;
         band(
            this.lineQuads(),
            var15,
            var17,
            var19,
            var21,
            var23,
            var25,
            var33,
            var35,
            var37,
            this.pixel(var1, var3, var5),
            this.pixel(var7, var9, var11),
            this.lineWidth,
            var13,
            var14
         );
      }
   }

   public static RenderLayer outlineLayer() {
      return DEPTH_LINE_QUADS;
   }

   public static double pixelScale() {
      MinecraftClient var0 = MinecraftClient.getInstance();
      return 2.0 * Math.tan(Math.toRadians(var0.options.getFov().getValue().intValue()) / 2.0) / Math.max(1, var0.getWindow().getFramebufferHeight());
   }

   public static void edge(
      VertexConsumer var0, double var1, double var3, double var5, double var7, double var9, double var11, Vec3d var13, float var14, int var15
   ) {
      edge(var0, var1, var3, var5, var7, var9, var11, var13, var14, var15, var15);
   }

   public static void edge(
      VertexConsumer var0, double var1, double var3, double var5, double var7, double var9, double var11, Vec3d var13, float var14, int var15, int var16
   ) {
      double var17 = var7 - var1;
      double var19 = var9 - var3;
      double var21 = var11 - var5;
      double var23 = var19 * var5 - var21 * var3;
      double var25 = var21 * var1 - var17 * var5;
      double var27 = var17 * var3 - var19 * var1;
      double var29 = Math.sqrt(var23 * var23 + var25 * var25 + var27 * var27);
      if (!(var29 < 1.0E-9)) {
         double var31 = pixelScale();
         double var33 = Math.max(0.05, var1 * var13.x + var3 * var13.y + var5 * var13.z) * var31;
         double var35 = Math.max(0.05, var7 * var13.x + var9 * var13.y + var11 * var13.z) * var31;
         band(var0, var1, var3, var5, var7, var9, var11, var23 / var29, var25 / var29, var27 / var29, var33, var35, var14, var15, var16);
      }
   }

   private static void band(
      VertexConsumer var0,
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      float var23,
      int var24,
      int var25
   ) {
      double var26 = Math.max(0.25, var23 / 2.0);
      double var28 = var26 * var19;
      double var30 = var26 * var21;
      double var32 = (var26 + 1.0) * var19;
      double var34 = (var26 + 1.0) * var21;
      int var36 = var24 & 16777215;
      int var37 = var25 & 16777215;
      vertex(var0, var1 - var13 * var28, var3 - var15 * var28, var5 - var17 * var28, var24);
      vertex(var0, var7 - var13 * var30, var9 - var15 * var30, var11 - var17 * var30, var25);
      vertex(var0, var7 + var13 * var30, var9 + var15 * var30, var11 + var17 * var30, var25);
      vertex(var0, var1 + var13 * var28, var3 + var15 * var28, var5 + var17 * var28, var24);
      vertex(var0, var1 - var13 * var32, var3 - var15 * var32, var5 - var17 * var32, var36);
      vertex(var0, var7 - var13 * var34, var9 - var15 * var34, var11 - var17 * var34, var37);
      vertex(var0, var7 - var13 * var30, var9 - var15 * var30, var11 - var17 * var30, var25);
      vertex(var0, var1 - var13 * var28, var3 - var15 * var28, var5 - var17 * var28, var24);
      vertex(var0, var1 + var13 * var28, var3 + var15 * var28, var5 + var17 * var28, var24);
      vertex(var0, var7 + var13 * var30, var9 + var15 * var30, var11 + var17 * var30, var25);
      vertex(var0, var7 + var13 * var34, var9 + var15 * var34, var11 + var17 * var34, var37);
      vertex(var0, var1 + var13 * var32, var3 + var15 * var32, var5 + var17 * var32, var36);
   }

   public void lineGradient(double var1, double var3, double var5, double var7, double var9, double var11, Color var13, Color var14) {
      var13 = this.apply(var13);
      var14 = this.apply(var14);
      if (var13.a() > 0 || var14.a() > 0) {
         this.strip(var1, var3, var5, var7, var9, var11, var13.packed(), var14.packed());
      }
   }

   public void line(double var1, double var3, double var5, double var7, double var9, double var11, Color var13) {
      var13 = this.apply(var13);
      if (var13.a() > 0) {
         this.strip(var1, var3, var5, var7, var9, var11, var13.packed(), var13.packed());
      }
   }

   public void quadGradient(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      double var23,
      Color var25,
      Color var26,
      Color var27,
      Color var28
   ) {
      VertexConsumer var29 = this.quads();
      var29.vertex((float)(var1 - this.camX), (float)(var3 - this.camY), (float)(var5 - this.camZ)).color(this.apply(var25).packed());
      var29.vertex((float)(var7 - this.camX), (float)(var9 - this.camY), (float)(var11 - this.camZ)).color(this.apply(var26).packed());
      var29.vertex((float)(var13 - this.camX), (float)(var15 - this.camY), (float)(var17 - this.camZ)).color(this.apply(var27).packed());
      var29.vertex((float)(var19 - this.camX), (float)(var21 - this.camY), (float)(var23 - this.camZ)).color(this.apply(var28).packed());
   }

   public void logo(double var1, double var3, double var5, double var7, double var9, Color var11) {
      var11 = this.apply(var11);
      if (var11.a() > 0 && !(var7 <= 0.0)) {
         double var12 = var7 / this.pixel(var1, var3, var5);
         int var14 = 0;

         for (int var15 = LOGO_SIZES.length - 1; var15 >= 0; var15--) {
            if (LOGO_SIZES[var15] >= var12) {
               var14 = var15;
               break;
            }
         }

         VertexConsumer var33 = this.immediate.method_73477(LOGOS[var14]);
         int var16 = var11.packed();
         double var17 = var7 / 2.0;
         double[][] var19 = new double[][]{{-var17, -var17, 0.0, 0.0}, {-var17, var17, 0.0, 1.0}, {var17, var17, 1.0, 1.0}, {var17, -var17, 1.0, 0.0}};
         double var20 = Math.cos(var9);
         double var22 = Math.sin(var9);

         for (double[] var27 : var19) {
            double var28 = var1 + var27[0] * var20 - var27[1] * var22;
            double var30 = var5 + var27[0] * var22 + var27[1] * var20;
            var33.vertex((float)(var28 - this.camX), (float)(var3 - this.camY), (float)(var30 - this.camZ))
               .texture((float)var27[2], (float)var27[3])
               .color(var16);
         }
      }
   }

   public void cylinder(double var1, double var3, double var5, double var7, double var9, Color var11, Color var12, int var13) {
      double var14 = (Math.PI * 2) / var13;

      for (int var16 = 0; var16 < var13; var16++) {
         double var17 = var16 * var14;
         double var19 = var17 + var14;
         double var21 = var1 + Math.cos(var17) * var9;
         double var23 = var3 + Math.sin(var17) * var9;
         double var25 = var1 + Math.cos(var19) * var9;
         double var27 = var3 + Math.sin(var19) * var9;
         this.quadGradient(var21, var5, var23, var25, var5, var27, var25, var7, var27, var21, var7, var23, var11, var11, var12, var12);
      }
   }

   private int smoothSegments(double var1, double var3, double var5, double var7, int var9) {
      double var10 = var7 / this.pixel(var1, var3, var5);
      return (int)Math.max((long)var9, Math.min(256L, Math.round((Math.PI * 2) * var10 / 5.0)));
   }

   private void annulus(double var1, double var3, double var5, double var7, double var9, Color var11, Color var12, int var13) {
      double var14 = (Math.PI * 2) / var13;

      for (int var16 = 0; var16 < var13; var16++) {
         double var17 = var16 * var14;
         double var19 = var17 + var14;
         double var21 = Math.cos(var17);
         double var23 = Math.sin(var17);
         double var25 = Math.cos(var19);
         double var27 = Math.sin(var19);
         this.quadGradient(
            var1 + var21 * var7,
            var3,
            var5 + var23 * var7,
            var1 + var25 * var7,
            var3,
            var5 + var27 * var7,
            var1 + var25 * var9,
            var3,
            var5 + var27 * var9,
            var1 + var21 * var9,
            var3,
            var5 + var23 * var9,
            var11,
            var11,
            var12,
            var12
         );
      }
   }

   public void disc(double var1, double var3, double var5, double var7, double var9, Color var11, Color var12, int var13) {
      int var14 = this.smoothSegments(var1, var3, var5, var9, var13);
      this.annulus(var1, var3, var5, var7, var9, var11, var12, var14);
      double var15 = this.pixel(var1, var3, var5) * 1.2;
      if (this.apply(var12).a() > 0) {
         this.annulus(var1, var3, var5, var9, var9 + var15, var12, var12.withAlpha(0), var14);
      }

      if (var7 > var15 && this.apply(var11).a() > 0) {
         this.annulus(var1, var3, var5, var7 - var15, var7, var11.withAlpha(0), var11, var14);
      }
   }

   public void ring(double var1, double var3, double var5, double var7, Color var9, int var10) {
      int var11 = this.smoothSegments(var1, var3, var5, var7, var10);
      double var12 = (Math.PI * 2) / var11;

      for (int var14 = 0; var14 < var11; var14++) {
         double var15 = var14 * var12;
         double var17 = var15 + var12;
         this.line(var1 + Math.cos(var15) * var7, var3, var5 + Math.sin(var15) * var7, var1 + Math.cos(var17) * var7, var3, var5 + Math.sin(var17) * var7, var9);
      }
   }

   public VertexConsumer relativeQuads() {
      return this.quads();
   }

   public int tint(int var1) {
      return this.apply(Color.fromPacked(var1)).packed();
   }

   public double[] billboardBasis() {
      return this.billboardAxes();
   }

   private double[] billboardAxes() {
      return this.axes;
   }

   private void computeAxes() {
      double var1 = -this.lookZ;
      double var3 = this.lookX;
      double var5 = Math.sqrt(var1 * var1 + var3 * var3);
      if (var5 < 1.0E-6) {
         var1 = 1.0;
         var3 = 0.0;
         var5 = 1.0;
      }

      var1 /= var5;
      var3 /= var5;
      double var7 = -var3 * this.lookY;
      double var9 = var3 * this.lookX - var1 * this.lookZ;
      double var11 = var1 * this.lookY;
      double var13 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
      this.axes[0] = var1;
      this.axes[1] = 0.0;
      this.axes[2] = var3;
      this.axes[3] = var7 / var13;
      this.axes[4] = var9 / var13;
      this.axes[5] = var11 / var13;
   }

   public void billboardGlow(double var1, double var3, double var5, double var7, Color var9, Color var10, int var11) {
      double var12 = var7 / this.pixel(var1, var3, var5);
      if (!(var12 < 0.4)) {
         Color var14 = this.apply(var9);
         Color var15 = this.apply(var10);
         if (var14.a() > 0 || var15.a() > 0) {
            var11 = (int)Math.max(6L, Math.min((long)var11, Math.round((Math.PI * 2) * var12 / 5.0)));
            double[] var16 = this.billboardAxes();
            VertexConsumer var17 = this.quads();
            double var18 = (Math.PI * 2) / var11;
            float var20 = (float)(var1 - this.camX);
            float var21 = (float)(var3 - this.camY);
            float var22 = (float)(var5 - this.camZ);

            for (int var23 = 0; var23 < var11; var23++) {
               double var24 = var23 * var18;
               double var26 = var24 + var18;
               double var28 = Math.cos(var24) * var7;
               double var30 = Math.sin(var24) * var7;
               double var32 = Math.cos(var26) * var7;
               double var34 = Math.sin(var26) * var7;
               var17.vertex(var20, var21, var22).color(var14.packed());
               var17.vertex(var20, var21, var22).color(var14.packed());
               var17.vertex(
                     (float)(var20 + var16[0] * var32 + var16[3] * var34),
                     (float)(var21 + var16[1] * var32 + var16[4] * var34),
                     (float)(var22 + var16[2] * var32 + var16[5] * var34)
                  )
                  .color(var15.packed());
               var17.vertex(
                     (float)(var20 + var16[0] * var28 + var16[3] * var30),
                     (float)(var21 + var16[1] * var28 + var16[4] * var30),
                     (float)(var22 + var16[2] * var28 + var16[5] * var30)
                  )
                  .color(var15.packed());
            }
         }
      }
   }

   public void billboardHalo(double var1, double var3, double var5, double var7, int var9, float var10, int var11) {
      double var12 = var7 / this.pixel(var1, var3, var5);
      if (!(var12 < 0.6) && !(var10 <= 0.003F)) {
         int var14 = (int)Math.max(3L, Math.min(9L, Math.round(var12 / 5.0)));
         var11 = (int)Math.max(8L, Math.min((long)var11, Math.round((Math.PI * 2) * var12 / 6.0)));
         double[] var15 = this.billboardAxes();
         VertexConsumer var16 = this.quads();
         float var17 = this.apply(Color.WHITE).a() / 255.0F;
         float var18 = (float)(var1 - this.camX);
         float var19 = (float)(var3 - this.camY);
         float var20 = (float)(var5 - this.camZ);
         int[] var21 = new int[var14 + 1];

         for (int var22 = 0; var22 <= var14; var22++) {
            double var23 = (double)var22 / var14;
            double var25 = var10 * var17 * Math.exp(-4.0 * var23 * var23) * (1.0 - var23 * var23);
            double var27 = Math.max(0.0, 1.0 - var23 * 4.0) * 0.55;
            int var29 = (int)Math.round((var9 >> 16 & 0xFF) + (255 - (var9 >> 16 & 0xFF)) * var27);
            int var30 = (int)Math.round((var9 >> 8 & 0xFF) + (255 - (var9 >> 8 & 0xFF)) * var27);
            int var31 = (int)Math.round((var9 & 0xFF) + (255 - (var9 & 0xFF)) * var27);
            var21[var22] = (int)Math.round(Math.max(0.0, Math.min(1.0, var25)) * 255.0) << 24 | var29 << 16 | var30 << 8 | var31;
         }

         double var39 = (Math.PI * 2) / var11;

         for (int var24 = 0; var24 < var14; var24++) {
            double var40 = var7 * var24 / var14;
            double var41 = var7 * (var24 + 1) / var14;

            for (int var42 = 0; var42 < var11; var42++) {
               double var43 = Math.cos(var42 * var39);
               double var32 = Math.sin(var42 * var39);
               double var34 = Math.cos((var42 + 1) * var39);
               double var36 = Math.sin((var42 + 1) * var39);
               var16.vertex(
                     (float)(var18 + (var15[0] * var43 + var15[3] * var32) * var40),
                     (float)(var19 + (var15[1] * var43 + var15[4] * var32) * var40),
                     (float)(var20 + (var15[2] * var43 + var15[5] * var32) * var40)
                  )
                  .color(var21[var24]);
               var16.vertex(
                     (float)(var18 + (var15[0] * var43 + var15[3] * var32) * var41),
                     (float)(var19 + (var15[1] * var43 + var15[4] * var32) * var41),
                     (float)(var20 + (var15[2] * var43 + var15[5] * var32) * var41)
                  )
                  .color(var21[var24 + 1]);
               var16.vertex(
                     (float)(var18 + (var15[0] * var34 + var15[3] * var36) * var41),
                     (float)(var19 + (var15[1] * var34 + var15[4] * var36) * var41),
                     (float)(var20 + (var15[2] * var34 + var15[5] * var36) * var41)
                  )
                  .color(var21[var24 + 1]);
               var16.vertex(
                     (float)(var18 + (var15[0] * var34 + var15[3] * var36) * var40),
                     (float)(var19 + (var15[1] * var34 + var15[4] * var36) * var40),
                     (float)(var20 + (var15[2] * var34 + var15[5] * var36) * var40)
                  )
                  .color(var21[var24]);
            }
         }
      }
   }

   public void billboardRing(double var1, double var3, double var5, double var7, Color var9, int var10) {
      double[] var11 = this.billboardAxes();
      double var12 = (Math.PI * 2) / var10;

      for (int var14 = 0; var14 < var10; var14++) {
         double var15 = var14 * var12;
         double var17 = var15 + var12;
         double var19 = Math.cos(var15) * var7;
         double var21 = Math.sin(var15) * var7;
         double var23 = Math.cos(var17) * var7;
         double var25 = Math.sin(var17) * var7;
         this.line(
            var1 + var11[0] * var19 + var11[3] * var21,
            var3 + var11[1] * var19 + var11[4] * var21,
            var5 + var11[2] * var19 + var11[5] * var21,
            var1 + var11[0] * var23 + var11[3] * var25,
            var3 + var11[1] * var23 + var11[4] * var25,
            var5 + var11[2] * var23 + var11[5] * var25,
            var9
         );
      }
   }

   public void beam(double var1, double var3, double var5, double var7, double var9, Color var11, double var12) {
      if (!(var7 - var5 <= 0.0)) {
         double var14 = var5 + (var7 - var5) * 0.55;
         Color var16 = var11.withAlpha(0);
         Color var17 = new Color(255, 255, 255, var11.a());
         this.cylinder(var1, var3, var5, var14, var9 * 4.5, var11.scaleAlpha(0.07 * var12), var11.scaleAlpha(0.04 * var12), 24);
         this.cylinder(var1, var3, var14, var7, var9 * 4.5, var11.scaleAlpha(0.04 * var12), var16, 24);
         this.cylinder(var1, var3, var5, var14, var9 * 2.2, var11.scaleAlpha(0.2 * var12), var11.scaleAlpha(0.12 * var12), 20);
         this.cylinder(var1, var3, var14, var7, var9 * 2.2, var11.scaleAlpha(0.12 * var12), var16, 20);
         this.cylinder(var1, var3, var5, var14, var9, var11.scaleAlpha(0.7), var11.scaleAlpha(0.45), 16);
         this.cylinder(var1, var3, var14, var7, var9, var11.scaleAlpha(0.45), var16, 16);
         this.cylinder(var1, var3, var5, var14, var9 * 0.35, var17.scaleAlpha(0.5), var17.scaleAlpha(0.25), 10);
         this.cylinder(var1, var3, var14, var7, var9 * 0.35, var17.scaleAlpha(0.25), var17.withAlpha(0), 10);
         this.disc(var1, var5 + 0.02, var3, 0.0, var9 * 6.0, var11.scaleAlpha(0.3 * var12), var16, 32);
      }
   }

   private VertexConsumer quads() {
      if (this.depthTest) {
         if (this.depthQuads == null) {
            this.depthQuads = this.immediate.method_73477(DEPTH_QUADS);
         }

         return this.depthQuads;
      } else {
         if (this.quads == null) {
            this.quads = this.immediate.method_73477(QUADS);
         }

         return this.quads;
      }
   }

   public void setAlpha(float var1) {
      this.alpha = Math.max(0.0F, Math.min(1.0F, var1));
   }

   private Color apply(Color var1) {
      return this.alpha >= 1.0F ? var1 : var1.scaleAlpha(this.alpha);
   }

   public void quad(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      double var23,
      Color var25
   ) {
      var25 = this.apply(var25);
      if (var25.a() > 0) {
         VertexConsumer var26 = this.quads();
         int var27 = var25.packed();
         var26.vertex((float)(var1 - this.camX), (float)(var3 - this.camY), (float)(var5 - this.camZ)).color(var27);
         var26.vertex((float)(var7 - this.camX), (float)(var9 - this.camY), (float)(var11 - this.camZ)).color(var27);
         var26.vertex((float)(var13 - this.camX), (float)(var15 - this.camY), (float)(var17 - this.camZ)).color(var27);
         var26.vertex((float)(var19 - this.camX), (float)(var21 - this.camY), (float)(var23 - this.camZ)).color(var27);
      }
   }

   public boolean inView(double var1, double var3, double var5, double var7, double var9, double var11) {
      double var13 = (var1 + var7) / 2.0 - this.camX;
      double var15 = (var3 + var9) / 2.0 - this.camY;
      double var17 = (var5 + var11) / 2.0 - this.camZ;
      double var19 = Math.abs(var7 - var1) / 2.0;
      double var21 = Math.abs(var9 - var3) / 2.0;
      double var23 = Math.abs(var11 - var5) / 2.0;
      double var25 = Math.sqrt(var19 * var19 + var21 * var21 + var23 * var23);
      double var27 = Math.sqrt(var13 * var13 + var15 * var15 + var17 * var17);
      if (var27 <= var25 + 1.0) {
         return true;
      } else if (this.viewHalfAngle >= 1.5607963267948965) {
         return var13 * this.lookX + var15 * this.lookY + var17 * this.lookZ > -var25;
      } else {
         double var29 = (var13 * this.lookX + var15 * this.lookY + var17 * this.lookZ) / var27;
         double var31 = Math.acos(Math.max(-1.0, Math.min(1.0, var29)));
         double var33 = Math.asin(Math.min(1.0, var25 / var27));
         return var31 - var33 <= this.viewHalfAngle;
      }
   }

   public void box(double var1, double var3, double var5, double var7, double var9, double var11, Color var13, Color var14, ShapeMode var15) {
      if (this.inView(var1, var3, var5, var7, var9, var11)) {
         if (var15.sides()) {
            this.boxSides(var1, var3, var5, var7, var9, var11, var13.scaleAlpha(0.28));
         }

         if (var15.lines()) {
            this.boxLines(var1, var3, var5, var7, var9, var11, var14);
         }
      }
   }

   public void box(Box var1, Color var2, Color var3, ShapeMode var4) {
      this.box(var1.minX, var1.minY, var1.minZ, var1.maxX, var1.maxY, var1.maxZ, var2, var3, var4);
   }

   public void box(BlockPos var1, Color var2, Color var3, ShapeMode var4) {
      this.box(var1.getX(), var1.getY(), var1.getZ(), var1.getX() + 1, var1.getY() + 1, var1.getZ() + 1, var2, var3, var4);
   }

   public void boxLines(double var1, double var3, double var5, double var7, double var9, double var11, Color var13) {
      this.line(var1, var3, var5, var7, var3, var5, var13);
      this.line(var7, var3, var5, var7, var3, var11, var13);
      this.line(var7, var3, var11, var1, var3, var11, var13);
      this.line(var1, var3, var11, var1, var3, var5, var13);
      if (!(var9 - var3 < 0.001)) {
         this.line(var1, var9, var5, var7, var9, var5, var13);
         this.line(var7, var9, var5, var7, var9, var11, var13);
         this.line(var7, var9, var11, var1, var9, var11, var13);
         this.line(var1, var9, var11, var1, var9, var5, var13);
         this.line(var1, var3, var5, var1, var9, var5, var13);
         this.line(var7, var3, var5, var7, var9, var5, var13);
         this.line(var7, var3, var11, var7, var9, var11, var13);
         this.line(var1, var3, var11, var1, var9, var11, var13);
      }
   }

   public void boxSides(double var1, double var3, double var5, double var7, double var9, double var11, Color var13) {
      this.quad(var1, var3, var5, var7, var3, var5, var7, var3, var11, var1, var3, var11, var13);
      if (!(var9 - var3 < 0.001)) {
         this.quad(var1, var9, var5, var1, var9, var11, var7, var9, var11, var7, var9, var5, var13);
         this.quad(var1, var3, var5, var1, var9, var5, var7, var9, var5, var7, var3, var5, var13);
         this.quad(var1, var3, var11, var7, var3, var11, var7, var9, var11, var1, var9, var11, var13);
         this.quad(var1, var3, var5, var1, var3, var11, var1, var9, var11, var1, var9, var5, var13);
         this.quad(var7, var3, var5, var7, var9, var5, var7, var9, var11, var7, var3, var11, var13);
      }
   }

   public void tracer(double var1, double var3, double var5, Color var7) {
      this.tracer(var1, var3, var5, var7, 1.4F, true);
   }

   public void niceBox(double var1, double var3, double var5, double var7, double var9, double var11, int var13, float var14) {
      if (this.inView(var1, var3, var5, var7, var9, var11)) {
         double var15 = (var1 + var7) / 2.0 - this.camX;
         double var17 = (var3 + var9) / 2.0 - this.camY;
         double var19 = (var5 + var11) / 2.0 - this.camZ;
         double var21 = Math.sqrt(var15 * var15 + var17 * var17 + var19 * var19);
         float var23 = (float)Math.max(0.35, 1.0 - var21 / 200.0) * var14;
         Color var24 = Color.fromPacked(0xFF000000 | var13);
         this.boxSides(var1, var3, var5, var7, var9, var11, var24.withAlpha(Math.round(42.0F * var23)));
         float var25 = this.lineWidth;
         this.lineWidth = 4.5F;
         this.boxLines(var1, var3, var5, var7, var9, var11, var24.withAlpha(Math.round(40.0F * var23)));
         this.lineWidth = 1.6F;
         this.boxLines(var1, var3, var5, var7, var9, var11, var24.lerp(Color.WHITE, 0.15).withAlpha(Math.round(235.0F * var23)));
         this.lineWidth = var25;
      }
   }

   public static boolean tracersActive() {
      return System.currentTimeMillis() - lastTracer < 300L;
   }

   public void tracer(double var1, double var3, double var5, Color var7, float var8, boolean var9) {
      lastTracer = System.currentTimeMillis();
      TracerHud.add(var1, var3, var5, this.apply(var7).packed(), Math.max(1.0F, var8));
   }

   static {
      for (int var0 = 0; var0 < GLOW_KINDS.length; var0++) {
         for (int var1 = 0; var1 < 4; var1++) {
            Identifier var2 = Identifier.of("sober", "dynamic/glow_" + GLOW_KINDS[var0]);
            boolean var3 = (var1 & 2) != 0;
            boolean var4 = (var1 & 1) != 0;
            GLOW[var0 * 4 + var1] = RenderLayer.method_75940(
               "sober_glow_" + GLOW_KINDS[var0] + (var3 ? "_xray" : "") + (var4 ? "_tint" : ""),
               class_12247.method_75927(var4 ? (var3 ? TINT_XRAY_PIPELINE : TINT_PIPELINE) : (var3 ? GLOW_XRAY_PIPELINE : GLOW_PIPELINE))
                  .method_76560(
                     "Sampler0",
                     var2,
                     () -> RenderSystem.getSamplerCache()
                        .method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false)
                  )
                  .method_75937()
                  .method_75938()
            );
         }
      }

      for (int var5 = 0; var5 < LOGO_SIZES.length; var5++) {
         Identifier var6 = Identifier.of("sober", "dynamic/logo_mask_" + LOGO_SIZES[var5]);
         LOGOS[var5] = RenderLayer.method_75940(
            "sober_logo_" + LOGO_SIZES[var5],
            class_12247.method_75927(LOGO_PIPELINE)
               .method_76560(
                  "Sampler0",
                  var6,
                  () -> RenderSystem.getSamplerCache()
                     .method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false)
               )
               .method_75937()
               .method_75938()
         );
      }

      DEPTH_QUADS = RenderLayer.method_75940("sober_depth_quads", class_12247.method_75927(DEPTH_QUADS_PIPELINE).method_75938());
      QUADS = RenderLayer.method_75940("sober_quads", class_12247.method_75927(QUADS_PIPELINE).method_75937().method_75938());
      LINE_QUADS = RenderLayer.method_75940("sober_line_quads", class_12247.method_75927(QUADS_PIPELINE).method_75937().method_75938());
      DEPTH_LINE_QUADS = RenderLayer.method_75940(
         "sober_depth_line_quads", class_12247.method_75927(DEPTH_QUADS_PIPELINE).method_75930(class_12245.field_63976).method_75937().method_75938()
      );
   }
}
