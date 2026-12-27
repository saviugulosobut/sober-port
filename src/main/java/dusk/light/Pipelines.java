package dusk.light;

import dev.sober.compat.gpu.BlendFunction;
import dev.sober.compat.gpu.RenderPipeline;
import dev.sober.compat.gpu.RenderPipeline.Builder;
import dev.sober.compat.gpu.RenderPipeline.Snippet;
import dev.sober.compat.gpu.DepthTestFunction;
import net.minecraft.client.render.VertexFormat.DrawMode;
import dusk.Wave;
import dev.sober.compat.gpu.UniformType;
import net.minecraft.client.render.VertexFormats;

public final class Pipelines {
   public static final RenderPipeline RADIANCE_MASK = RenderPipeline.builder(new Snippet[0])
      .withLocation(Wave.id("pipeline/radiance_mask"))
      .withVertexShader(Wave.id("core/radiance_mask"))
      .withFragmentShader(Wave.id("core/radiance_mask"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withSampler("Sampler0")
      .withoutBlend()
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthBias(-1.0F, -10.0F)
      .withCull(false)
      .withVertexFormat(VertexFormats.POSITION_TEXTURE, DrawMode.QUADS)
      .build();
   public static final RenderPipeline RADIANCE_SEED = radiance("radiance_seed", "MaskSampler");
   public static final RenderPipeline RADIANCE_FLOOD = radiance("radiance_flood", "FloodSampler");
   public static final RenderPipeline RADIANCE_REFINE = radiance("radiance_refine", "MaskSampler", "FloodSampler");
   public static final RenderPipeline RADIANCE = radiance("radiance", "MaskSampler", "FieldSampler");

   private static RenderPipeline radiance(String var0, String... var1) {
      Builder var2 = RenderPipeline.builder(new Snippet[0])
         .withLocation(Wave.id("pipeline/" + var0))
         .withVertexShader(Wave.id("core/radiance_rect"))
         .withFragmentShader(Wave.id("core/" + var0))
         .withUniform("SoberRadiance", UniformType.UNIFORM_BUFFER)
         .withUniform("SoberRadianceSlots", UniformType.UNIFORM_BUFFER);

      for (String var6 : var1) {
         var2.withSampler(var6);
      }

      if (var0.equals("radiance_flood")) {
         var2.withUniform("RadianceStep", UniformType.UNIFORM_BUFFER);
      }

      if (var0.equals("radiance")) {
         var2.withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA);
      } else {
         var2.withoutBlend();
      }

      return var2.withDepthWrite(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withCull(false)
         .withVertexFormat(null, DrawMode.TRIANGLES)
         .build();
   }
}
