package dusk.airhooks;

import dusk.air.Settling;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
abstract class FreshBlock {
   @Inject(
      method = {"method_8413"},
      at = {@At("HEAD")},
      remap = false
   )
   private void sober$fresh(BlockPos var1, BlockState var2, BlockState var3, int var4, CallbackInfo var5) {
      if (var2.getBlock() != var3.getBlock() && !var3.isAir()) {
         Settling.placed((ClientWorld)(Object)this, var1.getX(), var1.getY(), var1.getZ());
      }
   }
}
