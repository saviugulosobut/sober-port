package dusk.cord.input;

import dusk.cord.FieldKit;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
abstract class FieldSignals {
   @Inject(
      method = {"method_16109"},
      at = {@At("HEAD")}
   )
   private void sober$signal(BlockPos pos, BlockState old, BlockState next, CallbackInfo ci) {
      FieldKit.change(pos, old, next);
   }
}
