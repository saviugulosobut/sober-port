package dusk.impact;

import dusk.Landing;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
abstract class PearlGone {
   @Inject(
      method = {"method_2945"},
      at = {@At("HEAD")}
   )
   private void sober$removed(int var1, RemovalReason var2, CallbackInfo var3) {
      if (((ClientWorld)(Object)this).getEntityById(var1) instanceof EnderPearlEntity var4) {
         Landing.hit(var4, var4.getX(), var4.getY(), var4.getZ(), true);
      }
   }
}
