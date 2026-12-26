package dusk.cord.input;

import dusk.cord.ClearView;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InGameOverlayRenderer.class})
abstract class ClearOverlay {
   @Inject(
      method = {"method_23069"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void soberWater(CallbackInfo var0) {
      if (ClearView.on()) {
         var0.cancel();
      }
   }

   @Inject(
      method = {"method_23070"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void soberFlames(CallbackInfo var0) {
      ClientPlayerEntity var1 = MinecraftClient.getInstance().player;
      if (var1 != null && var1.isInLava() ? ClearView.lava() : ClearView.flames()) {
         var0.cancel();
      }
   }
}
