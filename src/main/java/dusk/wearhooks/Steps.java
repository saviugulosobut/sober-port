package dusk.wearhooks;

import dusk.Dance;
import net.minecraft.class_10055;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityModel.class})
abstract class Steps {
   @Inject(
      method = {"method_62110(Lnet/minecraft/class_10055;)V"},
      at = {@At("TAIL")}
   )
   private void sober$step(class_10055 var1, CallbackInfo var2) {
      Dance.pose((PlayerEntityModel)(Object)this, var1);
   }
}
