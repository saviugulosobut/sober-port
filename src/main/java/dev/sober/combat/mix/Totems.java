package dev.sober.combat.mix;

import dev.sober.combat.Combat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
abstract class Totems {
   @Inject(
      method = {"method_11148"},
      at = {@At("TAIL")}
   )
   private void sober$totem(EntityStatusS2CPacket packet, CallbackInfo ci) {
      MinecraftClient c = MinecraftClient.getInstance();
      if (packet.getStatus() == 35 && c.world != null && c.player != null && packet.getEntity(c.world) == c.player) {
         Combat.fire("pop");
      }
   }
}
