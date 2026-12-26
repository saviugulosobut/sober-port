package dusk.cord.input;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({DrawContext.class})
public interface GlassAccess {
   @Invoker("method_70847")
   void sober$glass(
      RenderPipeline var1,
      GpuTextureView var2,
      GpuSampler var3,
      int var4,
      int var5,
      int var6,
      int var7,
      float var8,
      float var9,
      float var10,
      float var11,
      int var12
   );
}
