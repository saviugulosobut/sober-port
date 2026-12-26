package dusk.cord.input;

import dusk.cord.ClientWidgets;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
abstract class HudClock {
   @Inject(
      method = {"method_11079"},
      at = {@At("RETURN")}
   )
   private void sober$time(WorldTimeUpdateS2CPacket packet, CallbackInfo ci) {
      ClientWidgets.timeSample(this, packet.comp_3219());
   }
}
