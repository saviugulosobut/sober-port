package dev.sober.mixin;

import dev.sober.util.LightLeak;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.LightUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class PortedLightFeedMixin {
   @Inject(
      method = {"method_11143"},
      at = {@At("HEAD")},
      require = 0
   )
   private void sober$onLight(LightUpdateS2CPacket packet, CallbackInfo ci) {
      if (MinecraftClient.getInstance().isOnThread() && MinecraftClient.getInstance().world != null) {
         LightLeak.update(packet.getChunkX(), packet.getChunkZ(), packet.getData(), MinecraftClient.getInstance().world.getBottomSectionCoord());
      }
   }
}
