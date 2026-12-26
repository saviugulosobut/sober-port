package dusk.lighthooks;

import dusk.ItemGlow;
import dusk.light.s;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
abstract class Hit {
   @Inject(
      method = {"method_49034"},
      at = {@At("TAIL")}
   )
   private void sober$lightHit(EntityDamageS2CPacket var1, CallbackInfo var2) {
      ClientWorld var3 = MinecraftClient.getInstance().world;
      if (var3 != null && ItemGlow.RADIANCE.enabled()) {
         s.onDamage(var3.getEntityById(var1.entityId()), var1.sourceCauseId(), var1.sourceDirectId());
      }
   }
}
