package dev.sober.mixin.feature;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.sober.modules.BoatNoclip;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({AbstractBoatEntity.class})
public abstract class BoatNoclipMixin {
   @ModifyReturnValue(
      method = {"method_30949"},
      at = {@At("RETURN")}
   )
   private boolean sober$boatNoclipCollide(boolean original) {
      if (original && BoatNoclip.active != null) {
         AbstractBoatEntity boat = (AbstractBoatEntity)this;
         return !boat.getEntityWorld().isClient() || boat.getControllingPassenger() != MinecraftClient.getInstance().player;
      } else {
         return original;
      }
   }
}
