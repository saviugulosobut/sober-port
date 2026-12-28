package dev.sober.combat.mix;

import dev.sober.combat.Combat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
abstract class Targeting {
   @Inject(
      method = {"method_5871"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sober$margin(CallbackInfoReturnable<Float> ci) {
      if ((Object)this instanceof PlayerEntity p && p.getWorld().isClient()) {
         Combat.margin(p, ci);
      }
   }
}
