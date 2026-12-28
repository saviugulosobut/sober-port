package dusk.cord.input;

import dusk.cord.ClearView;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
abstract class ClearRain {
   /** So a chuva some; a neve continua. */
   @Redirect(
      method = {"renderWeather"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/biome/Biome;getPrecipitation(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/world/biome/Biome$Precipitation;"
      )
   )
   private Biome.Precipitation soberRain(Biome biome, BlockPos pos) {
      Biome.Precipitation kind = biome.getPrecipitation(pos);
      return ClearView.rain() && kind == Biome.Precipitation.RAIN ? Biome.Precipitation.NONE : kind;
   }

   @Inject(
      method = {"tickRainSplashing"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberDrops(CallbackInfo ci) {
      if (ClearView.rain()) {
         ci.cancel();
      }
   }
}
