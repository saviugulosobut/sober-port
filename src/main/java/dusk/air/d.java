package dusk.air;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import dusk.Atmosphere;
import net.minecraft.class_10789;

final class d {
   static final RenderPipeline PARTICLES = RenderPipeline.builder(new Snippet[0])
      .withLocation(Atmosphere.id("pipeline/drops"))
      .withVertexShader(Atmosphere.id("core/weather_particles"))
      .withFragmentShader(Atmosphere.id("core/weather_particles"))
      .withUniform("DynamicTransforms", class_10789.field_60031)
      .withUniform("Projection", class_10789.field_60031)
      .withUniform("Fog", class_10789.field_60031)
      .withUniform("SoberWeatherParticles", class_10789.field_60031)
      .withSampler("DepthSampler")
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(Format.AMBIENCE, class_5596.field_27382)
      .build();
   static final RenderPipeline PARTICLES_MASKED = RenderPipeline.builder(new Snippet[0])
      .withLocation(Atmosphere.id("pipeline/drops_masked"))
      .withVertexShader(Atmosphere.id("core/weather_particles"))
      .withFragmentShader(Atmosphere.id("core/weather_particles"))
      .withShaderDefine("MASKED")
      .withUniform("DynamicTransforms", class_10789.field_60031)
      .withUniform("Projection", class_10789.field_60031)
      .withUniform("Fog", class_10789.field_60031)
      .withUniform("SoberWeatherParticles", class_10789.field_60031)
      .withSampler("DepthSampler")
      .withSampler("HandMaskSampler")
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(Format.AMBIENCE, class_5596.field_27382)
      .build();

   private d() {
   }
}
