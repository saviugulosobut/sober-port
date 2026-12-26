package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
abstract class BlastDebris {
   @Inject(
      method = {"method_73228"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void sober$debris(CallbackInfo var1) {
      if (VisualTrio.clear()) {
         var1.cancel();
      }
   }
}
