package dusk.wavehooks;

import dusk.Wave;
import dusk.wave.i;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class})
public abstract class M1692 {
   private static final String FALL_ON = "Lnet/minecraft/world/level/block/Block;fallOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;D)V";

   @Inject(
      method = {"method_5623"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_2248;method_9554(Lnet/minecraft/class_1937;Lnet/minecraft/class_2680;Lnet/minecraft/class_2338;Lnet/minecraft/class_1297;D)V"
      )}
   )
   private void sober$shockwaveLand(double var1, boolean var3, BlockState var4, BlockPos var5, CallbackInfo var6) {
      if (Wave.SHOCKWAVE.enabled()) {
         Entity var7 = (Entity)(Object)this;
         i.onLand(var7, var7.fallDistance);
      }
   }

   @Inject(
      method = {"method_51297"},
      at = {@At("HEAD")}
   )
   private void sober$shockwaveStep(BlockPos var1, BlockState var2, CallbackInfo var3) {
      if (Wave.SHOCKWAVE.enabled()) {
         i.onStep((Entity)(Object)this);
      }
   }
}
