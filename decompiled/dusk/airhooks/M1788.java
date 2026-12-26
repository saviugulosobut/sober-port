package dusk.airhooks;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import dusk.air.g;
import dusk.air.t;
import dusk.air.u;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.memory.ObjectAllocator;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
public abstract class M1788 {
   @Shadow
   @Final
   private DefaultFramebufferSet field_53081;

   @Inject(
      method = {"method_22710"},
      at = {@At("HEAD")}
   )
   private void soberAir$weatherView(
      ObjectAllocator var1,
      RenderTickCounter var2,
      boolean var3,
      Camera var4,
      Matrix4f var5,
      Matrix4f var6,
      Matrix4f var7,
      GpuBufferSlice var8,
      Vector4f var9,
      boolean var10,
      CallbackInfo var11
   ) {
      t.capture(var5, var6);
      g.capture(var5, var6);
      u.capture(var5, var6);
   }

   @Inject(
      method = {"method_62201"},
      at = {@At("HEAD")}
   )
   private void soberAir$surfaces(FrameGraphBuilder var1, GpuBufferSlice var2, CallbackInfo var3) {
      t.addPass(var1, this.field_53081, var2);
      g.addPass(var1, this.field_53081, var2);
   }

   @Inject(
      method = {"method_62201"},
      at = {@At("TAIL")}
   )
   private void soberAir$weather(FrameGraphBuilder var1, GpuBufferSlice var2, CallbackInfo var3) {
      u.addPass(var1, this.field_53081, var2);
   }
}
