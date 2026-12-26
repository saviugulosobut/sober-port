package dusk.light;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import dusk.Wave;
import net.minecraft.class_10789;
import net.minecraft.client.render.VertexFormats;

public final class Pipelines {
   public static final RenderPipeline RADIANCE_MASK = RenderPipeline.builder(new Snippet[0])
      .withLocation(Wave.id("pipeline/radiance_mask"))
      .withVertexShader(Wave.id("core/radiance_mask"))
      .withFragmentShader(Wave.id("core/radiance_mask"))
      .withUniform("DynamicTransforms", class_10789.field_60031)
      .withUniform("Projection", class_10789.field_60031)
      .withSampler("Sampler0")
      .withoutBlend()
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthBias(-1.0F, -10.0F)
      .withCull(false)
      .withVertexFormat(VertexFormats.field_1585, class_5596.field_27382)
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
         .withUniform("SoberRadiance", class_10789.field_60031)
         .withUniform("SoberRadianceSlots", class_10789.field_60031);

      for (String var6 : var1) {
         var2.withSampler(var6);
      }

      if (var0.equals("radiance_flood")) {
         var2.withUniform("RadianceStep", class_10789.field_60031);
      }

      if (var0.equals("radiance")) {
         var2.withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA);
      } else {
         var2.withoutBlend();
      }

      return var2.withDepthWrite(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withCull(false)
         .withVertexFormat(VertexFormats.field_60033, class_5596.field_27379)
         .build();
   }
}
