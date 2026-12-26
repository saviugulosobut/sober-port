package dusk.mix;

import dusk.LiveGlint;
import net.minecraft.class_11245;
import net.minecraft.class_11246;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_11246.class})
abstract class GlintQueue {
   @Inject(
      method = {"method_70920"},
      at = {@At("HEAD")}
   )
   private void soberTagSword(class_11245 var1, CallbackInfo var2) {
      LiveGlint.tag(var1);
   }
}
