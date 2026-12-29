package dev.sober.mixin.feature;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.sober.modules.entitycontrol.EntityControlVehicleHook;
import net.minecraft.entity.vehicle.BoatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BoatEntity.class})
public abstract class EntityControlBoatMixin {
   @ModifyExpressionValue(
      method = {"updatePaddles"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/entity/vehicle/BoatEntity;pressingLeft:Z",
         opcode = 180
      )}
   )
   private boolean sober$entityControlInputLeft(boolean original) {
      return original && !EntityControlVehicleHook.locksBoatTurning((BoatEntity)(Object)this);
   }

   @ModifyExpressionValue(
      method = {"updatePaddles"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/entity/vehicle/BoatEntity;pressingRight:Z",
         opcode = 180
      )}
   )
   private boolean sober$entityControlInputRight(boolean original) {
      return original && !EntityControlVehicleHook.locksBoatTurning((BoatEntity)(Object)this);
   }
}
