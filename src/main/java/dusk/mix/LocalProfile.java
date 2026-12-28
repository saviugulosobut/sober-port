package dusk.mix;

import dusk.Username;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerListEntry.class})
abstract class LocalProfile {
   @Inject(
      method = {"method_52810"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void sober$profile(CallbackInfoReturnable<SkinTextures> var1) {
      ClientPlayerEntity var2 = MinecraftClient.getInstance().player;
      if (var2 != null && var2.getGameProfile().getId().equals(((PlayerListEntry)(Object)this).getProfile().getId())) {
         Username.equip(var1);
      }
   }
}
