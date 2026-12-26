package dev.sober.mixin.feature;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.sober.modules.BoatNoclip;
import net.minecraft.class_10255;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({class_10255.class})
public abstract class BoatNoclipMixin {
   @ModifyReturnValue(
      method = {"method_30949"},
      at = {@At("RETURN")}
   )
   private boolean sober$boatNoclipCollide(boolean original) {
      if (original && BoatNoclip.active != null) {
         class_10255 boat = (class_10255)this;
         return !boat.method_73183().isClient() || boat.method_5642() != MinecraftClient.getInstance().player;
      } else {
         return original;
      }
   }
}
