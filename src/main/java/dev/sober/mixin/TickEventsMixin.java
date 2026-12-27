package dev.sober.mixin;

import dev.sober.event.EventBus;
import dev.sober.event.impl.TickEvent;
import dev.sober.util.PerformanceBudget;
import dusk.bridge.Addons;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftClient.class})
public abstract class TickEventsMixin {
   @Inject(
      method = {"method_1574"},
      at = {@At("HEAD")},
      require = 0
   )
   private void sober$tickStart(CallbackInfo ci) {
      EventBus.INSTANCE.drainAsync();
      PerformanceBudget.beginTick();
      TickEvent.dispatch();
   }

   @Inject(
      method = {"method_1574"},
      at = {@At("RETURN")},
      require = 0
   )
   private void sober$tickEnd(CallbackInfo ci) {
      Addons.tick((MinecraftClient)(Object)this);
      TickEvent.dispatchPost();
   }
}
