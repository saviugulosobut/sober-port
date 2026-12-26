package dusk.mix;

import dusk.Dusk;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({GameRenderer.class})
abstract class Strength {
   @ModifyArg(
      method = {"method_3192"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_11284;method_71116(IIDJLnet/minecraft/class_9779;ILnet/minecraft/class_4184;Z)V"
      ),
      index = 2
   )
   private double amount(double var1) {
      return Dusk.mode(0) < 0 ? var1 : (Dusk.mode(0) == 2 ? 0.0 : Dusk.strength / 100.0);
   }
}
