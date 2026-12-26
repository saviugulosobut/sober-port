package dev.sober.mixin.feature;

import dev.sober.modules.Sneak;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class SneakInputMixin {
   @Inject(
      method = {"method_3129"},
      at = {@At("TAIL")}
   )
   private void sober$forceSneak(CallbackInfo ci) {
      Sneak sneak = Sneak.active;
      if (sneak != null && sneak.doVanilla()) {
         Input input = (Input)this;
         PlayerInput keys = input.playerInput;
         if (!keys.sneak()) {
            input.playerInput = new PlayerInput(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), true, keys.sprint());
         }
      }
   }
}
