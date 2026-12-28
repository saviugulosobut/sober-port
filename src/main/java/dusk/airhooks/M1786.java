package dusk.airhooks;

import dusk.Atmosphere;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
public abstract class M1786 {
   @Inject(
      method = {"renderWeather", "tickRainSplashing"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberAir$precipitation(CallbackInfo ci) {
      if (Atmosphere.WEATHER.enabled()) {
         ci.cancel();
      }
   }
}
