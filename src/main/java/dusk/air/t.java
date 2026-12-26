package dusk.air;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import dusk.Atmosphere;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.class_10789;
import net.minecraft.class_9909;
import net.minecraft.class_9916;
import net.minecraft.class_9925;
import net.minecraft.class_9960;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;

public final class t {
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Atmosphere.id("pipeline/air"))
      .withVertexShader(Atmosphere.id("core/weather_atmosphere"))
      .withFragmentShader(Atmosphere.id("core/weather_atmosphere"))
      .withUniform("Fog", class_10789.field_60031)
      .withUniform("WeatherAtmosphere", class_10789.field_60031)
      .withSampler("DepthSampler")
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(VertexFormats.field_60033, class_5596.field_27379)
      .build();
   private static final Matrix4f inverse = new Matrix4f();
   private static GpuBuffer uniforms;
   private static ByteBuffer staging;
   private static long lastNanos;
   private static float time;
   private static float rain;
   private static float snow;
   private static float fire;
   private static float storm;
   private static ClientWorld level;
   private static String error;

   private t() {
   }

   public static void capture(Matrix4f var0, Matrix4f var1) {
      inverse.set(var1).mul(var0).invert();
   }

   public static void addPass(class_9909 var0, class_9960 var1, GpuBufferSlice var2) {
      if (true && true) {
         MinecraftClient var3 = MinecraftClient.getInstance();
         long var4 = System.nanoTime();
         float var6 = lastNanos == 0L ? 0.0F : Math.min(0.1F, (float)(var4 - lastNanos) * 1.0E-9F);
         lastNanos = var4;
         if (level != var3.world) {
            storm = 0.0F;
            fire = 0.0F;
            snow = 0.0F;
            rain = 0.0F;
            level = var3.world;
         }

         if (level != null) {
            if (var3.isPaused()) {
               var6 = 0.0F;
            }

            time += var6;
            Atmosphere var7 = Atmosphere.WEATHER;
            boolean var8 = var7.enabled() && var3.gameRenderer.getCamera().getSubmersionType() == CameraSubmersionType.NONE;
            float var9 = 1.0F - (float)Math.exp(-var6 * 1.6);
            rain = rain + ((var8 && var7.mode.is("Rain") ? 1 : 0) - rain) * var9;
            snow = snow + ((var8 && var7.mode.is("Snow") ? 1 : 0) - snow) * var9;
            fire = fire + ((var8 && var7.mode.is("Fire") ? 1 : 0) - fire) * var9;
            storm = storm + ((var8 && var7.mode.is("Rain") && var7.storm.enabled() ? 1 : 0) - storm) * var9;
            if (!(rain + snow + fire < 0.001)) {
               class_9916 var10 = var0.method_61911("soberair_weather_atmosphere");
               var1.field_53091 = var10.method_61933(var1.field_53091);
               class_9925 var11 = var1.field_53091;
               var10.method_61929(
                  () -> {
                     try {
                        Framebuffer var4x = (Framebuffer)var11.get();
                        GpuTextureView var5 = var4x.method_71639();
                        GpuTextureView var6x = var4x.method_71640();
                        if (var5 == null || var6x == null) {
                           return;
                        }

                        GpuDevice var7x = RenderSystem.getDevice();
                        if (!var7x.precompilePipeline(PIPELINE).isValid()) {
                           error = "Atmosphere shader compilation failed";
                           return;
                        }

                        if (uniforms == null) {
                           uniforms = var7x.createBuffer(() -> "Sober weather sky", 136, 128L);
                           staging = MemoryUtil.memAlloc(128);
                        }

                        Vec3d var8x = var3.gameRenderer.getCamera().method_71156();
                        ByteBuffer var9x = Std140Builder.intoBuffer(staging.clear())
                           .putMat4f(inverse)
                           .putVec4(var5.getWidth(0), var5.getHeight(0), time, u.flash())
                           .putVec4(rain, snow, fire, storm)
                           .putVec4((float)(var8x.x % 4096.0), (float)var8x.y, (float)(var8x.z % 4096.0), Math.max(196.0F, (float)var8x.y + 45.0F))
                           .putVec4(Math.max(0.18F, 1.0F - level.getAmbientDarkness() / 15.0F), var7.intensity.floatValue(), 0.0F, 0.0F)
                           .get();
                        CommandEncoder var10x = var7x.createCommandEncoder();
                        var10x.writeToBuffer(uniforms.slice(), var9x);
                        RenderPass var11x = var10x.createRenderPass(() -> "Sober weather atmosphere", var5, OptionalInt.empty());

                        try {
                           var11x.setPipeline(PIPELINE);
                           var11x.setUniform("Fog", var2);
                           var11x.setUniform("WeatherAtmosphere", uniforms);
                           var11x.bindTexture("DepthSampler", var6x, RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST));
                           var11x.draw(0, 3);
                        } catch (Throwable var15) {
                           if (var11x != null) {
                              try {
                                 var11x.close();
                              } catch (Throwable var14) {
                                 var15.addSuppressed(var14);
                              }
                           }

                           throw var15;
                        }

                        if (var11x != null) {
                           var11x.close();
                        }
                     } catch (Exception var16) {
                        if (!var16.toString().equals(error)) {
                           Atmosphere.LOGGER.error("Weather atmosphere rendering failed", var16);
                        }

                        error = var16.toString();
                     }
                  }
               );
            }
         }
      }
   }

   public static String lastError() {
      return error;
   }

   public static float storminess() {
      return storm * (1.0F - 0.0F);
   }

   public static boolean hideVanillaClouds() {
      return storminess() > 0.02F && error == null;
   }

   public static void close() {
      if (uniforms != null) {
         uniforms.close();
         uniforms = null;
      }

      if (staging != null) {
         MemoryUtil.memFree(staging);
         staging = null;
      }

      level = null;
      storm = 0.0F;
      fire = 0.0F;
      snow = 0.0F;
      rain = 0.0F;
      lastNanos = 0L;
   }
}
