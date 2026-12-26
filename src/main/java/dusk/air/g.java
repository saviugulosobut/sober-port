package dusk.air;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.GpuQuery;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import dusk.Atmosphere;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.OptionalLong;
import net.minecraft.class_10789;
import net.minecraft.class_12137;
import net.minecraft.class_12206;
import net.minecraft.class_9909;
import net.minecraft.class_9916;
import net.minecraft.class_9925;
import net.minecraft.class_9960;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

public final class g {
   private static final int UBO_SIZE = 4384;
   private static final int DOME_W = 32;
   private static final int DOME_H = 8;
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Atmosphere.id("pipeline/surface"))
      .withVertexShader(Atmosphere.id("core/weather_surface"))
      .withFragmentShader(Atmosphere.id("core/weather_surface"))
      .withUniform("Fog", class_10789.field_60031)
      .withUniform("WeatherSurface", class_10789.field_60031)
      .withSampler("SceneSampler")
      .withSampler("DepthSampler")
      .withSampler("RainSampler")
      .withSampler("SkySampler")
      .withoutBlend()
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(VertexFormats.field_60033, class_5596.field_27379)
      .build();
   private static final RenderPipeline SKY = RenderPipeline.builder(new Snippet[0])
      .withLocation(Atmosphere.id("pipeline/dome"))
      .withVertexShader(Atmosphere.id("core/weather_surface"))
      .withFragmentShader(Atmosphere.id("core/weather_sky"))
      .withUniform("WeatherSurface", class_10789.field_60031)
      .withSampler("SceneSampler")
      .withSampler("DepthSampler")
      .withSampler("PreviousSampler")
      .withoutBlend()
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(VertexFormats.field_60033, class_5596.field_27379)
      .build();
   private static final RenderPipeline PIPELINE_MASKED = RenderPipeline.builder(new Snippet[0])
      .withLocation(Atmosphere.id("pipeline/surface_masked"))
      .withVertexShader(Atmosphere.id("core/weather_surface"))
      .withFragmentShader(Atmosphere.id("core/weather_surface"))
      .withShaderDefine("MASKED")
      .withUniform("Fog", class_10789.field_60031)
      .withUniform("WeatherSurface", class_10789.field_60031)
      .withSampler("SceneSampler")
      .withSampler("DepthSampler")
      .withSampler("RainSampler")
      .withSampler("SkySampler")
      .withSampler("HandMaskSampler")
      .withoutBlend()
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(VertexFormats.field_60033, class_5596.field_27379)
      .build();
   private static final RenderPipeline SKY_MASKED = RenderPipeline.builder(new Snippet[0])
      .withLocation(Atmosphere.id("pipeline/dome_masked"))
      .withVertexShader(Atmosphere.id("core/weather_surface"))
      .withFragmentShader(Atmosphere.id("core/weather_sky"))
      .withShaderDefine("MASKED")
      .withUniform("WeatherSurface", class_10789.field_60031)
      .withSampler("SceneSampler")
      .withSampler("DepthSampler")
      .withSampler("PreviousSampler")
      .withSampler("HandMaskSampler")
      .withoutBlend()
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(VertexFormats.field_60033, class_5596.field_27379)
      .build();
   private static final l MAP = new l();
   private static final Matrix4f viewProj = new Matrix4f();
   private static final Matrix4f inverse = new Matrix4f();
   private static float focal = 1.0F;
   private static boolean afterLevel;
   @Nullable
   private static GpuBufferSlice waitingFog;
   @Nullable
   private static Vec3d waitingAt;
   @Nullable
   private static ClientWorld lastLevel;
   private static long lastNanos;
   private static float time;
   private static float frameTime = 0.016666668F;
   private static float rain;
   private static float snow;
   private static float fire;
   private static int drawn;
   private static final float[] zenith = new float[3];
   private static final float[] horizon = new float[3];
   private static final float[] sunColor = new float[3];
   private static float sunX;
   private static float sunY = 1.0F;
   private static float sunZ;
   private static float sunStrength;
   private static float daylight;
   @Nullable
   private static GpuBuffer uniforms;
   @Nullable
   private static ByteBuffer staging;
   @Nullable
   private static GpuTexture scene;
   @Nullable
   private static GpuTextureView sceneView;
   private static final GpuTexture[] domes = new GpuTexture[2];
   private static final GpuTextureView[] domeViews = new GpuTextureView[2];
   private static int dome;
   private static boolean domeFresh = true;
   @Nullable
   private static String error;
   private static boolean frozen;
   private static int debug;
   private static boolean timing;
   @Nullable
   private static GpuQuery pendingQuery;
   private static double timingMillis;
   private static int timingFrames;

   private g() {
   }

   public static void capture(Matrix4fc var0, Matrix4fc var1) {
      if (true) {
         viewProj.set(var1).mul(var0);
         viewProj.invert(inverse);
         focal = var1.m11();
         afterLevel = false;
         waitingAt = null;
         Atmosphere var2 = Atmosphere.WEATHER;
         if (afterLevel && var2.enabled() && var2.ground.enabled()) {
         }
      }
   }

   public static void renderAfterLevel() {
      Vec3d var0 = waitingAt;
      GpuBufferSlice var1 = waitingFog;
      waitingAt = null;
      if (var0 != null && var1 != null && true) {
         draw(MinecraftClient.getInstance().getFramebuffer(), var1, var0, null);
      }
   }

   public static void addPass(class_9909 var0, class_9960 var1, GpuBufferSlice var2) {
      if (true) {
         MinecraftClient var3 = MinecraftClient.getInstance();
         long var4 = System.nanoTime();
         float var6 = lastNanos != 0L && var4 - lastNanos <= 500000000L ? Math.min(0.1F, (float)(var4 - lastNanos) * 1.0E-9F) : 0.0F;
         lastNanos = var4;
         if (var3.isPaused()) {
            var6 = 0.0F;
         }

         if (var6 > 0.0F) {
            frameTime = var6;
         }

         ClientWorld var7 = var3.world;
         if (lastLevel != var7) {
            MAP.clear();
            fire = 0.0F;
            snow = 0.0F;
            rain = 0.0F;
            domeFresh = true;
            lastLevel = var7;
         }

         if (!frozen) {
            time += var6;
         }

         Atmosphere var8 = Atmosphere.WEATHER;
         boolean var9 = var7 != null && var8.enabled() && var8.ground.enabled();
         float var10 = var8.coverage.floatValue();
         float var11 = Math.max(0.15F, var8.intensity.floatValue());
         rain = ease(rain, var9 && var8.mode.is("Rain") ? 1.0F : 0.0F, var6, var9 ? 0.45F * var11 : 1.6F);
         snow = ease(snow, var9 && var8.mode.is("Snow") ? var10 : 0.0F, var6, var9 && var8.mode.is("Snow") ? 0.15F * var11 : 1.8F);
         fire = ease(fire, var9 && var8.mode.is("Fire") ? var10 : 0.0F, var6, var9 ? 0.6F * var11 : 3.0F);
         drawn = 0;
         if (var7 != null && !(rain + snow + fire < 0.002F)) {
            Camera var12 = var3.gameRenderer.getCamera();
            Vec3d var13 = var12.method_71156();
            MAP.scan(var7, MathHelper.floor(var13.x) >> 4, MathHelper.floor(var13.z) >> 4, var3.options.getClampedViewDistance(), var6);
            if (var12.getSubmersionType() == CameraSubmersionType.NONE) {
               light(var7, var12);
               if (afterLevel) {
                  waitingAt = var13;
                  waitingFog = var2;
               } else {
                  class_9916 var14 = var0.method_61911("soberair_weather_surfaces");
                  var1.field_53091 = var14.method_61933(var1.field_53091);
                  class_9925 var15 = var1.field_53091;
                  var14.method_61929(() -> draw((Framebuffer)var15.get(), var2, var13, null));
               }
            }
         } else {
            if (MAP.knownColumns() > 0) {
               MAP.clear();
            }
         }
      }
   }

   private static void light(ClientWorld var0, Camera var1) {
      float var2 = var1.getLastTickDelta();
      float var3 = t.storminess();
      float var4 = zenith[0] * 0.2126F + zenith[1] * 0.7152F + zenith[2] * 0.0722F;
      rgb((Integer)var1.method_75756().method_75689(class_12206.field_63742, var2), horizon);
      if (!var0.getDimension().hasSkyLight()) {
         System.arraycopy(horizon, 0, zenith, 0, 3);
         daylight = 0.0F;
         sunStrength = 0.0F;
      } else {
         rgb((Integer)var1.method_75756().method_75689(class_12206.field_63746, var2), zenith);
         float var5 = 0.3F * (zenith[0] + zenith[1] + zenith[2]) / 3.0F + 0.04F;
         float var6 = 0.45F * (horizon[0] + horizon[1] + horizon[2]) / 3.0F + 0.04F;

         for (int var7 = 0; var7 < 3; var7++) {
            zenith[var7] = MathHelper.lerp(var3, zenith[var7], var5);
            horizon[var7] = MathHelper.lerp(var3, horizon[var7], var6);
         }

         float var12 = zenith[0] * 0.2126F + zenith[1] * 0.7152F + zenith[2] * 0.0722F;
         if (Math.abs(var12 - var4) > 0.3F * Math.max(var12, var4) + 0.01F) {
            domeFresh = true;
         }

         float var8 = (Float)var1.method_75756().method_75689(class_12206.field_64340, var2) * (float) (Math.PI / 180.0);
         daylight = MathHelper.clamp((Float)var1.method_75756().method_75689(class_12206.field_64346, var2), 0.0F, 1.0F);
         float var9 = MathHelper.method_15362(var8);
         float var10 = (1.0F - var3 * 0.9F) * (1.0F - var0.getRainGradient(var2) * 0.85F);
         sunX = -MathHelper.method_15374(var8);
         sunY = var9;
         sunZ = 0.0F;
         if (var9 > -0.08F) {
            float var11 = 1.0F - MathHelper.clamp(var9 / 0.35F, 0.0F, 1.0F);
            sunStrength = MathHelper.clamp((var9 + 0.08F) / 0.2F, 0.0F, 1.0F) * var10;
            sunColor[0] = 1.0F;
            sunColor[1] = 0.94F - 0.22F * var11;
            sunColor[2] = 0.86F - 0.4F * var11;
         } else {
            sunX = -sunX;
            sunY = -sunY;
            sunStrength = 0.35F * MathHelper.clamp((-var9 - 0.08F) / 0.2F, 0.0F, 1.0F) * var10;
            sunColor[0] = 0.72F;
            sunColor[1] = 0.8F;
            sunColor[2] = 1.0F;
         }
      }
   }

   private static void draw(Framebuffer var0, GpuBufferSlice var1, Vec3d var2, @Nullable GpuTextureView var3) {
      try {
         GpuTextureView var4 = var0.method_71639();
         GpuTextureView var5 = var0.method_71640();
         if (var4 == null || var5 == null) {
            return;
         }

         GpuDevice var6 = RenderSystem.getDevice();
         RenderPipeline var7 = var3 != null ? PIPELINE_MASKED : PIPELINE;
         RenderPipeline var8 = var3 != null ? SKY_MASKED : SKY;
         if (!var6.precompilePipeline(var7).isValid() || !var6.precompilePipeline(var8).isValid()) {
            error = "Surface shader compilation failed";
            return;
         }

         int var9 = var4.getWidth(0);
         int var10 = var4.getHeight(0);
         ensure(var6, var9, var10, var4.texture().getFormat());
         CommandEncoder var11 = var6.createCommandEncoder();
         MAP.upload(var6, var11);
         GpuTextureView var12 = MAP.view();
         if (var12 == null) {
            return;
         }

         var11.copyTextureToTexture(var4.texture(), scene, 0, 0, 0, 0, 0, var9, var10);
         var11.writeToBuffer(uniforms.slice(), uniforms(var9, var10, var2));
         class_12137 var13 = RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST);
         class_12137 var14 = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
         GpuQuery var15 = timing ? beginTiming(var11) : null;

         try {
            RenderPass var16 = var11.createRenderPass(() -> "Sober weather sky", domeViews[dome ^ 1], OptionalInt.empty());

            try {
               var16.setPipeline(var8);
               var16.setUniform("WeatherSurface", uniforms);
               var16.bindTexture("SceneSampler", sceneView, var14);
               var16.bindTexture("DepthSampler", var5, var13);
               var16.bindTexture("PreviousSampler", domeViews[dome], var13);
               if (var3 != null) {
                  var16.bindTexture("HandMaskSampler", var3, var13);
               }

               var16.draw(0, 3);
            } catch (Throwable var29) {
               if (var16 != null) {
                  try {
                     var16.close();
                  } catch (Throwable var27) {
                     var29.addSuppressed(var27);
                  }
               }

               throw var29;
            }

            if (var16 != null) {
               var16.close();
            }

            dome ^= 1;
            domeFresh = false;
            var16 = var11.createRenderPass(() -> "Sober weather surfaces", var4, OptionalInt.empty());

            try {
               var16.setPipeline(var7);
               var16.setUniform("Fog", var1);
               var16.setUniform("WeatherSurface", uniforms);
               var16.bindTexture("SceneSampler", sceneView, var14);
               var16.bindTexture("DepthSampler", var5, var13);
               var16.bindTexture("RainSampler", var12, var13);
               var16.bindTexture(
                  "SkySampler",
                  domeViews[dome],
                  RenderSystem.getSamplerCache().method_75293(AddressMode.REPEAT, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false)
               );
               if (var3 != null) {
                  var16.bindTexture("HandMaskSampler", var3, var13);
               }

               var16.draw(0, 3);
            } catch (Throwable var28) {
               if (var16 != null) {
                  try {
                     var16.close();
                  } catch (Throwable var26) {
                     var28.addSuppressed(var26);
                  }
               }

               throw var28;
            }

            if (var16 != null) {
               var16.close();
            }
         } finally {
            if (var15 != null) {
               var11.timerQueryEnd(var15);
               pendingQuery = var15;
            }
         }

         drawn = Math.max(1, MAP.knownColumns());
      } catch (Exception var31) {
         if (!var31.toString().equals(error)) {
            Atmosphere.LOGGER.error("Weather surface rendering failed", var31);
         }

         error = var31.toString();
      }
   }

   private static ByteBuffer uniforms(int var0, int var1, Vec3d var2) {
      Atmosphere var3 = Atmosphere.WEATHER;
      int var4 = MathHelper.floor(var2.x);
      int var5 = MathHelper.floor(var2.y);
      int var6 = MathHelper.floor(var2.z);
      float var7 = frameTime;
      return Settling.uniforms(
         Std140Builder.intoBuffer(staging.clear())
            .putMat4f(inverse)
            .putMat4f(viewProj)
            .putVec4(var0, var1, 2.0F / (focal * var1), time % 3600.0F)
            .putVec4((float)(var2.x - var4), (float)(var2.y - var5), (float)(var2.z - var6), (float)var2.y)
            .putIVec4(var4, var5, var6, debug)
            .putVec4(rain, snow, fire, var3.coverage.floatValue())
            .putVec4(var3.reflections.enabled() ? 1.0F : 0.0F, u.flash(), var3.wind.floatValue(), var3.intensity.floatValue())
            .putVec4(sunX, sunY, sunZ, sunStrength)
            .putVec4(sunColor[0], sunColor[1], sunColor[2], daylight)
            .putVec4(zenith[0], zenith[1], zenith[2], 0.05F)
            .putVec4(horizon[0], horizon[1], horizon[2], MinecraftClient.getInstance().gameRenderer.getFarPlaneDistance())
            .putVec4(1.0F - (float)Math.exp(-var7 * 6.0F), 1.0F - (float)Math.exp(-var7 * 0.8), domeFresh ? 1.0F : 0.0F, 0.0F)
            .get(),
         var2,
         lastLevel
      );
   }

   private static void ensure(GpuDevice var0, int var1, int var2, TextureFormat var3) {
      if (uniforms == null) {
         uniforms = var0.createBuffer(() -> "Sober weather ground", 136, 4384L);
         staging = MemoryUtil.memAlloc(4384);
      }

      if (domes[0] == null) {
         for (int var4 = 0; var4 < 2; var4++) {
            domes[var4] = var0.createTexture(() -> "Sober weather sky dome", 12, TextureFormat.RGBA8, 32, 8, 1, 1);
            domeViews[var4] = var0.createTextureView(domes[var4]);
         }

         domeFresh = true;
      }

      if (scene == null || scene.getWidth(0) != var1 || scene.getHeight(0) != var2 || scene.getFormat() != var3) {
         closeScene();
         scene = var0.createTexture(() -> "Sober weather ground scene", 5, var3, var1, var2, 1, 1);
         sceneView = var0.createTextureView(scene);
      }
   }

   private static float ease(float var0, float var1, float var2, float var3) {
      return var0 + (var1 - var0) * (1.0F - (float)Math.exp(-var2 * var3));
   }

   private static void rgb(int var0, float[] var1) {
      var1[0] = (var0 >> 16 & 0xFF) / 255.0F;
      var1[1] = (var0 >> 8 & 0xFF) / 255.0F;
      var1[2] = (var0 & 0xFF) / 255.0F;
   }

   public static int surfaceCount() {
      return drawn;
   }

   public static float wetness() {
      return rain;
   }

   public static float snowCover() {
      return snow;
   }

   public static String lastError() {
      return error;
   }

   public static void dev(String var0) {
      String[] var1 = var0.split(";");
      String var2 = var1[0];
      switch (var2) {
         case "freeze":
            frozen = true;
            if (var1.length > 1) {
               time = Float.parseFloat(var1[1]);
            }
            break;
         case "unfreeze":
            frozen = false;
            break;
         case "debug":
            debug = var1.length > 1 ? Integer.parseInt(var1[1]) : 0;
            break;
         case "timing":
            timing = var1.length < 2 || Boolean.parseBoolean(var1[1]);
            timingMillis = 0.0;
            timingFrames = 0;
            break;
         default:
            Atmosphere.LOGGER
               .info("Weather ground: rain={} snow={} fire={} columns={} drawn={} error={}", new Object[]{rain, snow, fire, MAP.knownColumns(), drawn, error});
      }
   }

   @Nullable
   private static GpuQuery beginTiming(CommandEncoder var0) {
      if (pendingQuery != null) {
         OptionalLong var1 = pendingQuery.getValue();
         if (var1.isEmpty()) {
            return null;
         }

         pendingQuery.close();
         pendingQuery = null;
         timingMillis = timingMillis + var1.getAsLong() / 1000000.0;
         if (++timingFrames == 240) {
            Atmosphere.LOGGER
               .info(
                  "Sober weather ground: {} ms GPU per frame ({} columns)", String.format(Locale.ROOT, "%.3f", timingMillis / timingFrames), MAP.knownColumns()
               );
            timingMillis = 0.0;
            timingFrames = 0;
         }
      }

      return var0.timerQueryBegin();
   }

   private static void closeScene() {
      if (sceneView != null) {
         sceneView.close();
         sceneView = null;
      }

      if (scene != null) {
         scene.close();
         scene = null;
      }
   }

   public static void close() {
      closeScene();

      for (int var0 = 0; var0 < 2; var0++) {
         if (domeViews[var0] != null) {
            domeViews[var0].close();
            domeViews[var0] = null;
         }

         if (domes[var0] != null) {
            domes[var0].close();
            domes[var0] = null;
         }
      }

      if (uniforms != null) {
         uniforms.close();
         uniforms = null;
      }

      if (staging != null) {
         MemoryUtil.memFree(staging);
         staging = null;
      }

      if (pendingQuery != null) {
         pendingQuery.close();
         pendingQuery = null;
      }

      MAP.close();
      lastLevel = null;
      drawn = 0;
      fire = 0.0F;
      snow = 0.0F;
      rain = 0.0F;
      lastNanos = 0L;
   }
}
