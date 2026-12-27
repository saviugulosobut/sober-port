package dusk.air;

import dev.sober.compat.gpu.BlendFunction;
import dev.sober.compat.gpu.RenderPipeline;
import dev.sober.compat.gpu.RenderPipeline.Snippet;
import dev.sober.compat.gpu.DepthTestFunction;
import net.minecraft.client.render.VertexFormat.DrawMode;
import dusk.Atmosphere;
import dev.sober.compat.gpu.UniformType;

final class d {
   static final RenderPipeline PARTICLES = RenderPipeline.builder(new Snippet[0])
      .withLocation(Atmosphere.id("pipeline/drops"))
      .withVertexShader(Atmosphere.id("core/weather_particles"))
      .withFragmentShader(Atmosphere.id("core/weather_particles"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withUniform("Fog", UniformType.UNIFORM_BUFFER)
      .withUniform("SoberWeatherParticles", UniformType.UNIFORM_BUFFER)
      .withSampler("DepthSampler")
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(Format.AMBIENCE, DrawMode.QUADS)
      .build();
   static final RenderPipeline PARTICLES_MASKED = RenderPipeline.builder(new Snippet[0])
      .withLocation(Atmosphere.id("pipeline/drops_masked"))
      .withVertexShader(Atmosphere.id("core/weather_particles"))
      .withFragmentShader(Atmosphere.id("core/weather_particles"))
      .withShaderDefine("MASKED")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withUniform("Fog", UniformType.UNIFORM_BUFFER)
      .withUniform("SoberWeatherParticles", UniformType.UNIFORM_BUFFER)
      .withSampler("DepthSampler")
      .withSampler("HandMaskSampler")
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(Format.AMBIENCE, DrawMode.QUADS)
      .build();

   private d() {
   }
}
