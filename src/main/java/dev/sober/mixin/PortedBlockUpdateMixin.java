package dev.sober.mixin;

import dusk.bridge.BaseFindingPort;
import dusk.bridge.Eventos;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
public abstract class PortedBlockUpdateMixin {
   @Inject(
      method = {"method_41928"},
      at = {@At("HEAD")}
   )
   private void sober$onBlockUpdate(BlockPos pos, BlockState state, int flags, CallbackInfo ci) {
      BlockState var5 = ((ClientWorld)(Object)this).getBlockState(pos);
      if (var5 != state) {
         BaseFindingPort.onBlockUpdate(pos.toImmutable(), var5, state);
         Eventos.blockUpdate(pos.toImmutable(), var5, state);
      }
   }
}
