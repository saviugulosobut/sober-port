package dev.sober.mixin.feature;

import dev.sober.event.impl.PacketAppliedEvent;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.LightUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class NetworkEventsMixin {
   @Inject(
      method = {"method_11120"},
      at = {@At("TAIL")}
   )
   private void sober$afterLogin(GameJoinS2CPacket packet, CallbackInfo ci) {
      PacketAppliedEvent.dispatch(packet);
   }

   @Inject(
      method = {"method_11128"},
      at = {@At("TAIL")}
   )
   private void sober$afterChunkData(ChunkDataS2CPacket packet, CallbackInfo ci) {
      PacketAppliedEvent.dispatch(packet);
   }

   @Inject(
      method = {"method_11136"},
      at = {@At("TAIL")}
   )
   private void sober$afterBlockUpdate(BlockUpdateS2CPacket packet, CallbackInfo ci) {
      PacketAppliedEvent.dispatch(packet);
   }

   @Inject(
      method = {"method_11100"},
      at = {@At("TAIL")}
   )
   private void sober$afterSectionUpdate(ChunkDeltaUpdateS2CPacket packet, CallbackInfo ci) {
      PacketAppliedEvent.dispatch(packet);
   }

   @Inject(
      method = {"method_11143"},
      at = {@At("TAIL")}
   )
   private void sober$afterLightUpdate(LightUpdateS2CPacket packet, CallbackInfo ci) {
      PacketAppliedEvent.dispatch(packet);
   }

   @Inject(
      method = {"method_11132"},
      at = {@At("TAIL")}
   )
   private void sober$afterEntityMotion(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
      PacketAppliedEvent.dispatch(packet);
   }
}
