package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.block.Blocks;
import net.minecraft.client.color.block.BlockColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BlockColors.class})
abstract class FirePalette {
   @Inject(
      method = {"method_1689"},
      at = {@At("RETURN")},
      remap = false
   )
   private static void sober$registerFlames(CallbackInfoReturnable<BlockColors> var0) {
      ((BlockColors)var0.getReturnValue()).registerColorProvider((var0x, var1, var2, var3) -> VisualTrio.color(), Blocks.FIRE, Blocks.SOUL_FIRE);
   }
}
