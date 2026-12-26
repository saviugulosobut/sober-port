package dev.sober.mixin.feature;

import dev.sober.event.impl.PacketReceiveEvent;
import dev.sober.event.impl.PacketReceiveNettyEvent;
import dev.sober.event.impl.PacketSendEvent;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import java.util.function.BooleanSupplier;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientConnection.class})
public abstract class PacketEventsMixin {
   @Unique
   private final BooleanSupplier sober$connectionActive = this::method_10758;

   @Shadow
   public abstract boolean method_10758();

   @Shadow
   public abstract NetworkSide method_36121();

   @Inject(
      method = {"method_10770(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/class_2596;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sober$onPacketReceive(ChannelHandlerContext ctx, Packet<?> packet, CallbackInfo ci) {
      if (this.method_36121() == NetworkSide.CLIENTBOUND) {
         if (PacketReceiveNettyEvent.dispatchSync(packet)) {
            ci.cancel();
         } else {
            PacketReceiveEvent.dispatchAsync(packet, this.sober$connectionActive);
         }
      }
   }

   @Inject(
      method = {"method_52906(Lnet/minecraft/class_2596;Lio/netty/channel/ChannelFutureListener;Z)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sober$onPacketSend(Packet<?> packet, ChannelFutureListener listener, boolean flush, CallbackInfo ci) {
      if (this.method_36121() == NetworkSide.CLIENTBOUND && PacketSendEvent.dispatchSync(packet)) {
         ci.cancel();
      }
   }
}
