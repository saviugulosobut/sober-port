package dusk.wavehooks;

import dusk.Wave;
import dusk.wave.i;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class M1696 {
   @Inject(
      method = {"method_11124"},
      at = {@At("TAIL")}
   )
   private void sober$shockwaveBlast(ExplosionS2CPacket var1, CallbackInfo var2) {
      if (Wave.SHOCKWAVE.enabled()) {
         i.onBlast(var1.comp_2883(), var1.comp_4594());
      }
   }
}
