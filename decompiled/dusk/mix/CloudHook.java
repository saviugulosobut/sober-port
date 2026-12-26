package dusk.mix;

import dusk.SkyMotion;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({GameOptions.class})
abstract class CloudHook {
   @Inject(
      method = {"method_1632"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberMinecraftClouds(CallbackInfoReturnable<CloudRenderMode> var1) {
      if (SkyMotion.hideClouds()) {
         var1.setReturnValue(CloudRenderMode.OFF);
      }
   }
}
