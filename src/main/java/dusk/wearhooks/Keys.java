package dusk.wearhooks;

import dusk.Wardrobe;
import net.minecraft.client.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Keyboard.class})
abstract class Keys {
   @Inject(
      method = {"method_1466"},
      at = {@At("HEAD")}
   )
   private void sober$press(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
      Wardrobe.key(window, action, key);
   }
}
