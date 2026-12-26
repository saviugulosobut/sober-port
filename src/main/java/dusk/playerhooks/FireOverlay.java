package dusk.playerhooks;

import dusk.PlayerTools;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({InGameOverlayRenderer.class})
abstract class FireOverlay {
   @ModifyArg(
      method = {"method_23070"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_4587;method_46416(FFF)V"
      ),
      index = 1
   )
   private static float sober$lowerFlames(float var0) {
      return PlayerTools.offset(var0);
   }
}
