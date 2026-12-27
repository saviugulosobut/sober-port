package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftClient.class})
abstract class VisualUpdate {
   @Inject(
      method = {"method_1574"},
      at = {@At("TAIL")},
      remap = false
   )
   private void sober$updateOptics(CallbackInfo var1) {
      VisualTrio.tick((MinecraftClient)(Object)this);
   }
}
