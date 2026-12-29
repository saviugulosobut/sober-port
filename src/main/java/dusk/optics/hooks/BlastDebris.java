package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
abstract class BlastDebris {
   /* Os destrocos de explosao nao existem na 1.21.1: require = 0 deixa o gancho inativo. */
   @Inject(
      method = {"method_73228"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false,
      require = 0
   )
   private void sober$debris(CallbackInfo var1) {
      if (VisualTrio.clear()) {
         var1.cancel();
      }
   }
}
