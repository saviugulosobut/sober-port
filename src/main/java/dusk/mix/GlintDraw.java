package dusk.mix;

import dusk.LiveGlint;
import net.minecraft.class_11228;
import net.minecraft.class_11540;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_11228.class})
abstract class GlintDraw {
   @Inject(
      method = {"method_70889"},
      at = {@At("HEAD")}
   )
   private void soberBeginSword(class_11540 var1, MatrixStack var2, int var3, int var4, int var5, CallbackInfo var6) {
      LiveGlint.start(var1);
   }

   @Inject(
      method = {"method_70889"},
      at = {@At("RETURN")}
   )
   private void soberEndSword(CallbackInfo var1) {
      LiveGlint.stop();
   }
}
