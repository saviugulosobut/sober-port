package dev.sober.combat;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class AutoJumpResetModule extends SoberModule {
   public AutoJumpResetModule() {
      super("Auto Jump Reset", "Time jumps after combat hits");
   }

   @Override
   public void tick(Action event) {
      if (mc.player != null
         && !(mc.currentScreen instanceof HandledScreen)
         && !mc.player.isBlocking()
         && !mc.player.isUsingItem()
         && !mc.player.isTouchingWater()) {
         LivingEntity attacker = mc.player.getAttacker();
         if (attacker instanceof PlayerEntity
            && attacker.isOnGround()
            && attacker.hurtTime > 0
            && attacker.hurtTime < 10
            && attacker.hurtTime == attacker.maxHurtTime - 1
            && !attacker.isOnFire()) {
            mc.player.jump();
         }
      }
   }
}
