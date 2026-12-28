package dev.sober.combat.mix;

import dev.sober.combat.Combat;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntity.class})
abstract class Standing {
   @Inject(
      method = {"method_55694"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sober$static(EntityPose pose, CallbackInfoReturnable<EntityDimensions> ci) {
      if ((Object)this instanceof PlayerEntity p && p.getWorld().isClient() && !p.isMainPlayer() && Combat.standing()) {
         ci.setReturnValue(EntityDimensions.changing(0.6F, 1.8F).withEyeHeight(1.62F));
      }
   }
}
