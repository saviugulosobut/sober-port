package dusk.impact;

import dusk.Landing;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EnderPearlEntity.class})
abstract class PearlHit {
   @Inject(
      method = {"method_7488"},
      at = {@At("HEAD")}
   )
   private void sober$hit(HitResult var1, CallbackInfo var2) {
      Vec3d var3 = var1.getPos();
      Landing.hit((EnderPearlEntity)(Object)this, var3.getX(), var3.getY(), var3.getZ(), false);
   }
}
