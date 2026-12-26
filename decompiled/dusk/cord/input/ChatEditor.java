package dusk.cord.input;

import dusk.cord.ScHudInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ChatScreen.class})
public abstract class ChatEditor {
   @Inject(
      method = {"method_25394"},
      at = {@At("TAIL")}
   )
   private void sober$editor(DrawContext g, int x, int y, float t, CallbackInfo ci) {
      ScHudInput.editor(g, x, y);
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sober$grab(Click event, boolean twice, CallbackInfoReturnable<Boolean> ci) {
      if (event.button() == 0 && ScHudInput.grab((int)event.x(), (int)event.y())) {
         ci.setReturnValue(true);
      }
   }

   @Inject(
      method = {"method_25401"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sober$resize(double x, double y, double horizontal, double vertical, CallbackInfoReturnable<Boolean> ci) {
      if (ScHudInput.scroll((int)x, (int)y, vertical)) {
         ci.setReturnValue(true);
      }
   }
}
