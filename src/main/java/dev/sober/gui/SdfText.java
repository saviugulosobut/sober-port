package dev.sober.gui;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import net.minecraft.class_10789;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

public final class SdfText {
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.of("sober", "sdf_text"))
      .withVertexShader(Identifier.ofVanilla("core/position_tex_color"))
      .withFragmentShader(Identifier.of("sober", "sdf_text"))
      .withUniform("DynamicTransforms", class_10789.field_60031)
      .withUniform("Projection", class_10789.field_60031)
      .withSampler("Sampler0")
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withVertexFormat(VertexFormats.field_1575, class_5596.field_27382)
      .build();
   private static final Identifier ATLAS = Identifier.of("sober", "textures/font/xuong_regular_sdf.png");
   private static final GuiBatch BATCH = new GuiBatch();
   private static final int[] ADVANCES = new int[]{
      2,
      2,
      3,
      7,
      6,
      6,
      7,
      2,
      2,
      2,
      4,
      4,
      2,
      4,
      2,
      3,
      6,
      4,
      6,
      5,
      6,
      5,
      6,
      5,
      6,
      6,
      2,
      2,
      4,
      4,
      4,
      5,
      8,
      6,
      6,
      6,
      6,
      6,
      5,
      6,
      6,
      2,
      5,
      6,
      4,
      7,
      6,
      6,
      6,
      6,
      5,
      6,
      5,
      6,
      6,
      9,
      6,
      5,
      6,
      2,
      3,
      2,
      6,
      4,
      4,
      6,
      6,
      6,
      6,
      6,
      5,
      6,
      6,
      2,
      5,
      6,
      4,
      7,
      6,
      6,
      6,
      6,
      5,
      6,
      5,
      6,
      6,
      9,
      6,
      5,
      6,
      3,
      2,
      3,
      5
   };

   private SdfText() {
   }

   public static boolean supports(String var0) {
      return var0.codePoints().allMatch(var0x -> var0x >= 32 && var0x < 127);
   }

   public static int width(String var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         var1 += var3 >= ' ' && var3 < 127 ? ADVANCES[var3 - ' '] : 6;
      }

      return var1;
   }

   public static void draw(DrawContext var0, String var1, int var2, int var3, int var4) {
      if (var4 >>> 24 != 0) {
         GuiBatch var5 = BATCH.reset();
         int var6 = var2;

         for (int var7 = 0; var7 < var1.length(); var7++) {
            char var8 = var1.charAt(var7);
            if (var8 >= ' ' && var8 < 127) {
               int var9 = var8 - ' ';
               if (var8 != ' ') {
                  float var10 = var9 % 16 * 96.0F;
                  float var11 = var9 / 16 * 96.0F;
                  var5.quad(
                     var6 - 1,
                     var3 - 5,
                     var6 + 15,
                     var3 + 11,
                     (var10 + 0.0F) / 1536.0F,
                     (var11 + 0.0F) / 576.0F,
                     (var10 + 96.0F) / 1536.0F,
                     (var11 + 96.0F) / 576.0F
                  );
               }

               var6 += ADVANCES[var9];
            } else {
               var6 += 6;
            }
         }

         var5.submitTextured(var0, PIPELINE, ATLAS, var4);
      }
   }
}
