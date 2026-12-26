package dusk.cord.input;

import dusk.cord.ClearView;
import net.minecraft.class_12077;
import net.minecraft.class_9976;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_9976.class})
abstract class ClearRain {
   @Inject(
      method = {"method_62320"},
      at = {@At("HEAD")}
   )
   private void soberRain(VertexConsumerProvider out, Vec3d pos, class_12077 state, CallbackInfo ci) {
      if (ClearView.rain()) {
         state.field_63101.clear();
      }
   }

   @Inject(
      method = {"method_62319"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberDrops(CallbackInfo ci) {
      if (ClearView.rain()) {
         ci.cancel();
      }
   }
}
