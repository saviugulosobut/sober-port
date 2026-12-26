package dusk.wearhooks;

import dusk.Wardrobe;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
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
   private void sober$press(long var1, int var3, KeyInput var4, CallbackInfo var5) {
      var4.key();
      Wardrobe.key(var1, var3, var4.key());
   }
}
