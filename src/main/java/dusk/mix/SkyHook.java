package dusk.mix;

import dusk.Dusk;
import dusk.Panorama;
import dusk.SkyMotion;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
abstract class SkyHook {
   @Redirect(
      method = {"renderSky"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/world/ClientWorld;getSkyColor(Lnet/minecraft/util/math/Vec3d;F)Lnet/minecraft/util/math/Vec3d;"
      )
   )
   private Vec3d soberTint(ClientWorld world, Vec3d camera, float delta) {
      Vec3d color = world.getSkyColor(camera, delta);
      int mode = Dusk.mode(1);
      if (mode < 0 || mode >= 3) {
         return color;
      }

      int packed = 0xFF000000 | (int)(color.x * 255.0) << 16 | (int)(color.y * 255.0) << 8 | (int)(color.z * 255.0);
      int tinted = SkyMotion.tint(packed);
      return new Vec3d((tinted >> 16 & 0xFF) / 255.0, (tinted >> 8 & 0xFF) / 255.0, (tinted & 0xFF) / 255.0);
   }

   // Na 1.21.1 sol, lua, estrelas e por do sol ficam dentro de renderSky
   @Inject(
      method = {"renderSky"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberPanorama(CallbackInfo info) {
      if (Panorama.active()) {
         Panorama.render();
         info.cancel();
      }
   }

   @Inject(
      method = {"close"},
      at = {@At("HEAD")}
   )
   private void soberRelease(CallbackInfo info) {
      Panorama.release();
   }
}
