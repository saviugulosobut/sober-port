package dusk.mix;

import dusk.Dusk;
import dusk.LiveGlint;
import net.minecraft.client.render.RenderPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({RenderPhase.class})
abstract class Speed {
   @Redirect(
      method = {"setupGlintTexturing"},
      at = @At(
         value = "INVOKE",
         target = "Ljava/lang/Double;doubleValue()D"
      )
   )
   private static double rate(Double var0) {
      return LiveGlint.mode(0) < 0 ? var0 : Dusk.speed / 100.0;
   }
}
