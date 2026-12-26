package dev.sober.combat.mix;

import dev.sober.combat.Combat;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerInteractionManager.class})
abstract class Crystals {
   @Inject(
      method = {"method_2918"},
      at = {@At("TAIL")}
   )
   private void sober$crystal(PlayerEntity player, Entity entity, CallbackInfo ci) {
      if (entity instanceof EndCrystalEntity && Combat.optimize()) {
         entity.remove(RemovalReason.KILLED);
      }
   }
}
