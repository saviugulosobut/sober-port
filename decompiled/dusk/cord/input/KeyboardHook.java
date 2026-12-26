package dusk.cord.input;

import dusk.cord.ClientWidgets;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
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
   private void sober$widgets(long window, int action, KeyInput event, CallbackInfo ci) {
      ClientWidgets.keyboard(window, action, event);
   }
}
