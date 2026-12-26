package dusk.wearhooks;

import dusk.Wardrobe;
import net.minecraft.class_11908;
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
   private void sober$press(long var1, int var3, class_11908 var4, CallbackInfo var5) {
      var4.comp_4795();
      Wardrobe.key(var1, var3, var4.comp_4795());
   }
}
