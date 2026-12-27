package dusk.cord;

import dev.sober.compat.gpu.Sistema;
import dev.sober.compat.gpu.BlendFunction;
import dev.sober.compat.gpu.RenderPipeline;
import dev.sober.compat.gpu.RenderPipeline.Snippet;
import dev.sober.compat.gpu.DepthTestFunction;
import dev.sober.compat.gpu.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.sober.compat.gpu.FilterMode;
import net.minecraft.client.render.VertexFormat.DrawMode;
import dusk.cord.input.GlassAccess;
import dev.sober.compat.gpu.UniformType;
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
                  .withVertexShader("sober:core/gpu_position_tex_color")
                  .withFragmentShader(Identifier.of("sobercord", "core/liquid"))
                  .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                  .withUniform("Projection", UniformType.UNIFORM_BUFFER)
                  .withSampler("Sampler0")
                  .withBlend(BlendFunction.TRANSLUCENT)
                  .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                  .withDepthWrite(false)
                  .withCull(false)
                  .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                  .build();
            }

            GpuDevice gpu = Sistema.getDevice();
            if (!gpu.precompilePipeline(this.pipe).isValid()) {
               throw new IllegalStateException("Glass compilation failed");
            }

            Framebuffer target = MinecraftClient.getInstance().getFramebuffer();
            if (this.copy == null) {
               this.copy = new SimpleFramebuffer(target.textureWidth, target.textureHeight, false, net.minecraft.client.MinecraftClient.IS_SYSTEM_MAC);
            } else if (this.copy.textureWidth != target.textureWidth || this.copy.textureHeight != target.textureHeight) {
               this.copy.resize(target.textureWidth, target.textureHeight, false);
            }

            gpu.createCommandEncoder()
               .copyTextureToTexture(dev.sober.compat.gpu.Alvo.texCor(target), dev.sober.compat.gpu.Alvo.texCor(this.copy), 0, 0, 0, 0, 0, target.textureWidth, target.textureHeight);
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
               dev.sober.compat.gpu.Alvo.cor(this.copy),
               Sistema.getSamplerCache().method_75294(FilterMode.LINEAR),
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
