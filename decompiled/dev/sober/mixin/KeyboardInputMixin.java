package dev.sober.mixin;

import dev.sober.modules.Boatfly;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class KeyboardInputMixin extends Input {
   @Inject(
      method = {"method_3129"},
      at = {@At("TAIL")}
   )
   private void sober$boatControls(CallbackInfo ci) {
      if (Boatfly.controlling()) {
         PlayerInput input = this.playerInput;
         this.playerInput = new PlayerInput(input.forward(), input.backward(), input.left(), input.right(), false, Boatfly.exitPressed(), false);
      }
   }
}
