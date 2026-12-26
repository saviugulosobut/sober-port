package dusk.cord.input;

import dusk.cord.ClearView;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.render.state.WeatherRenderState;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WeatherRendering.class})
abstract class ClearRain {
   @Inject(
      method = {"method_62320"},
      at = {@At("HEAD")}
   )
   private void soberRain(VertexConsumerProvider out, Vec3d pos, WeatherRenderState state, CallbackInfo ci) {
      if (ClearView.rain()) {
         state.rainPieces.clear();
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
