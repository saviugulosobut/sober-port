package dusk.mix;

import dusk.Dusk;
import dusk.Panorama;
import dusk.SkyMotion;
import net.minecraft.client.render.SkyRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({SkyRendering.class})
abstract class SkyHook {
   @ModifyVariable(
      method = {"method_62302"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0
   )
   private int soberTint(int var1) {
      int var2 = Dusk.mode(1);
      return var2 >= 0 && var2 < 3 ? SkyMotion.tint(var1) : var1;
   }

   @Inject(
      method = {"method_62302"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberPanorama(int var1, CallbackInfo var2) {
      if (Panorama.active()) {
         Panorama.render();
         var2.cancel();
      }
   }

   @Inject(
      method = {"method_62306", "method_62307"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberLights(CallbackInfo var1) {
      if (Panorama.active()) {
         var1.cancel();
      }
   }

   @Inject(
      method = {"close"},
      at = {@At("HEAD")}
   )
   private void soberRelease(CallbackInfo var1) {
      Panorama.release();
   }
}
