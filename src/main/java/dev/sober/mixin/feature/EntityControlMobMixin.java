package dev.sober.mixin.feature;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.sober.modules.EntityControl;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.StriderEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({PigEntity.class, StriderEntity.class, AbstractHorseEntity.class})
public abstract class EntityControlMobMixin {
   @ModifyReturnValue(
      method = {"isSaddled"},
      at = {@At("RETURN")}
   )
   private boolean sober$entityControlSpoofSaddle(boolean original) {
      return original || EntityControl.spoofSaddle();
   }
}
