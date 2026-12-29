package dusk.mix;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.systems.RenderSystem;
import dusk.Dusk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = {RenderSystem.class}, remap = false)
abstract class Strength {
   @ModifyReturnValue(
      method = {"getShaderGlintAlpha"},
      at = {@At("RETURN")},
      remap = false
   )
   private static float amount(float original) {
      return Dusk.mode(0) < 0 ? original : (float)(Dusk.mode(0) == 2 ? 0.0 : Dusk.strength / 100.0);
   }
}
