package dusk.mix;

import dusk.Dusk;
import dusk.LiveGlint;
import net.minecraft.client.render.TextureTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({TextureTransform.class})
abstract class Speed {
   @Redirect(
      method = {"method_76031"},
      at = @At(
         value = "INVOKE",
         target = "Ljava/lang/Double;doubleValue()D"
      )
   )
   private static double rate(Double var0) {
      return LiveGlint.mode(0) < 0 ? var0 : Dusk.speed / 100.0;
   }
}
