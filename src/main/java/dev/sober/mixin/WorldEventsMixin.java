package dev.sober.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.sober.compat.gpu.GpuBufferSlice;
import dev.sober.event.impl.Render3DEvent;
import dev.sober.util.FoglessLines;
import dev.sober.util.ShaderOverlay;
import dev.sober.util.TracerEngine;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.class_12180.class_12181;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.BackgroundRenderer.FogType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
public abstract class WorldEventsMixin {
   @ModifyArg(
      method = {"method_22710"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_863;method_23099(Lnet/minecraft/class_4604;DDDF)V"
      ),
      index = 0,
      require = 0
   )
   private Frustum sober$renderWorldEvent(
      Frustum frustum, @Local(argsOnly = true,ordinal = 0) Matrix4f viewRotation, @Local(argsOnly = true,ordinal = 1) Matrix4f projection
   ) {
      TracerEngine.beginFrame(viewRotation, projection);
      class_12181 capture = ShaderOverlay.capture();

      try {
         Render3DEvent.dispatch(MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false), frustum);
         FoglessLines.flush();
      } catch (Throwable var8) {
         if (capture != null) {
            try {
               capture.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (capture != null) {
         capture.close();
      }

      return frustum;
   }

   @Inject(
      method = {"method_22710"},
      at = {@At("TAIL")},
      require = 0
   )
   private void sober$overlayAfterShaderPack(
      CallbackInfo ci,
      @Local(argsOnly = true) GpuBufferSlice fog,
      @Local(argsOnly = true) Camera camera,
      @Local(argsOnly = true,ordinal = 0) Matrix4f viewRotation,
      @Local(argsOnly = true,ordinal = 1) Matrix4f projection
   ) {
      if (ShaderOverlay.pending()) {
         ShaderOverlay.render(camera, viewRotation, projection, fog, sober$onTopFog(fog, camera));
      }
   }

   @Unique
   private static GpuBufferSlice sober$onTopFog(GpuBufferSlice fog, Camera camera) {
      return camera.getSubmersionType() == CameraSubmersionType.NONE
         ? fog
         : ((GameRendererAccessor)MinecraftClient.getInstance().gameRenderer).sober$getFogRenderer().method_71109(FogType.field_60101);
   }
}
