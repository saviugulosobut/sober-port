package dev.sober.combat;

import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.hit.EntityHitResult;

public final class CrystalOptimizerModule extends SoberModule {
   public CrystalOptimizerModule() {
      super("Crystal Optimizer", "Remove struck crystals locally");
   }

   @Override
   public void packet(Action event) {
      if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof EndCrystalEntity crystal) {
         crystal.remove(RemovalReason.KILLED);
      }
   }
}
