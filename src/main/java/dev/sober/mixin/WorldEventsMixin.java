package dev.sober.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.sober.event.impl.Render3DEvent;
import dev.sober.util.FoglessLines;
import dev.sober.util.ShaderOverlay;
import dev.sober.util.TracerEngine;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
public abstract class WorldEventsMixin {
   @Shadow
   private Frustum frustum;

   @Inject(
      method = {"method_22710"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_863;method_23099(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;DDD)V"
      ),
      require = 0
   )
   private void sober$renderWorldEvent(
      CallbackInfo ci, @Local(argsOnly = true,ordinal = 0) Matrix4f viewRotation, @Local(argsOnly = true,ordinal = 1) Matrix4f projection
   ) {
      TracerEngine.beginFrame(viewRotation, projection);
      Render3DEvent.dispatch(MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false), this.frustum);
      if (!ShaderOverlay.shaderPackInUse()) {
         FoglessLines.flush();
      }
   }

   @Inject(
      method = {"method_22710"},
      at = {@At("TAIL")},
      require = 0
   )
   private void sober$overlayAfterShaderPack(
      CallbackInfo ci,
      @Local(argsOnly = true,ordinal = 0) Matrix4f viewRotation,
      @Local(argsOnly = true,ordinal = 1) Matrix4f projection
   ) {
      if (ShaderOverlay.shaderPackInUse()) {
         ShaderOverlay.render(viewRotation, projection);
      }
   }
}
