package dusk.airhooks;

import dusk.air.Powder;
import dusk.optics.VisualTrio;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
abstract class SnowBlast {
   @Inject(
      method = {"method_11124(Lnet/minecraft/class_2664;)V"},
      at = {@At("TAIL")},
      remap = false
   )
   private void sober$powder(ExplosionS2CPacket var1, CallbackInfo var2) {
      if (!VisualTrio.clear()) {
         Vec3d var3 = new net.minecraft.util.math.Vec3d(var1.getX(), var1.getY(), var1.getZ());
         Powder.blast(var3.x, var3.y, var3.z, var1.getRadius());
      }
   }
}
