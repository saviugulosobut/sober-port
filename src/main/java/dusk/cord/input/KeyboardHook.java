package dusk.cord.input;

import dusk.cord.ClientWidgets;
import net.minecraft.client.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Keyboard.class})
public abstract class KeyboardHook {
   @Inject(
      method = {"method_1466"},
      at = {@At("HEAD")}
   )
   private void sober$widgets(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
      dev.sober.compat.TeclaInput event = new dev.sober.compat.TeclaInput(key, scancode, modifiers);
      ClientWidgets.keyboard(window, action, event);
   }
}
