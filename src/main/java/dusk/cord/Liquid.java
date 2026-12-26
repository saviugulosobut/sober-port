package dusk.cord;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import dusk.cord.input.GlassAccess;
import net.minecraft.class_10789;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

final class Liquid {
   private SimpleFramebuffer copy;
   private boolean failed;
   private RenderPipeline pipe;

   void release() {
      if (this.copy != null) {
         this.copy.delete();
         this.copy = null;
      }
   }

   void capture(boolean enabled) {
      if (enabled && !this.failed) {
         try {
            if (this.pipe == null) {
               this.pipe = RenderPipeline.builder(new Snippet[0])
                  .withLocation(Identifier.of("sobercord", "liquid"))
                  .withVertexShader("core/position_tex_color")
                  .withFragmentShader(Identifier.of("sobercord", "core/liquid"))
                  .withUniform("DynamicTransforms", class_10789.field_60031)
                  .withUniform("Projection", class_10789.field_60031)
                  .withSampler("Sampler0")
                  .withBlend(BlendFunction.TRANSLUCENT)
                  .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                  .withDepthWrite(false)
                  .withCull(false)
                  .withVertexFormat(VertexFormats.field_1575, class_5596.field_27382)
                  .build();
            }

            GpuDevice gpu = RenderSystem.getDevice();
            if (!gpu.precompilePipeline(this.pipe).isValid()) {
               throw new IllegalStateException("Glass compilation failed");
            }

            Framebuffer target = MinecraftClient.getInstance().getFramebuffer();
            if (this.copy == null) {
               this.copy = new SimpleFramebuffer("HUD refraction", target.textureWidth, target.textureHeight, false);
            } else if (this.copy.textureWidth != target.textureWidth || this.copy.textureHeight != target.textureHeight) {
               this.copy.method_1234(target.textureWidth, target.textureHeight);
            }

            gpu.createCommandEncoder()
               .copyTextureToTexture(target.method_30277(), this.copy.method_30277(), 0, 0, 0, 0, 0, target.textureWidth, target.textureHeight);
         } catch (RuntimeException var4) {
            this.failed = true;
            this.release();
            var4.printStackTrace();
         }
      } else {
         this.release();
      }
   }

   int draw(DrawContext g, int y, int width, int height, int alpha) {
      if (this.copy != null && alpha != 0) {
         ((GlassAccess)g)
            .sober$glass(
               this.pipe,
               this.copy.method_71639(),
               RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR),
               0,
               y,
               width,
               y + height,
               0.0F,
               1.0F,
               0.0F,
               1.0F,
               alpha << 24 | width << 16 | height << 8 | 0xFF
            );
         return Math.round(alpha * 0.64F);
      } else {
         return alpha;
      }
   }
}
