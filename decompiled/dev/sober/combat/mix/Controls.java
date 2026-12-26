package dev.sober.combat.mix;

import dev.sober.combat.Combat;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MinecraftClient.class})
abstract class Controls {
   @Inject(
      method = {"method_1536"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sober$attack(CallbackInfoReturnable<Boolean> ci) {
      if (Combat.fire("attack")) {
         ci.setReturnValue(false);
      }
   }

   @Inject(
      method = {"method_1583"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sober$use(CallbackInfo ci) {
      if (Combat.fire("use")) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_1590"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sober$mine(boolean active, CallbackInfo ci) {
      if (active && Combat.fire("mine")) {
         ci.cancel();
      }
   }
}
