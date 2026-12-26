package dusk.mix;

import dusk.Plates;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityRenderer.class})
abstract class PlateEntity {
   @Inject(
      method = {"method_62425"},
      at = {@At("RETURN")}
   )
   private void sober$names(Entity var1, float var2, CallbackInfoReturnable<class_10017> var3) {
      if (Plates.handles(var1)) {
         class_10017 var4 = (class_10017)var3.getReturnValue();
         var4.field_53337 = null;
         if (var4 instanceof class_10055 var5) {
            var5.field_53525 = null;
         }
      }
   }
}
