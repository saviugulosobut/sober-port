package dusk.cord.input;

import dusk.cord.FieldKit;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
abstract class FieldUpdates {
   @Inject(
      method = {"method_11094"},
      at = {@At("RETURN")}
   )
   private void sober$inspect(BlockEntityUpdateS2CPacket packet, CallbackInfo ci) {
      FieldKit.update(packet);
   }
}
