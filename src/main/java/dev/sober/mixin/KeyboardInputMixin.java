package dev.sober.mixin;

import dev.sober.modules.Boatfly;
import dev.sober.compat.Teclas;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class KeyboardInputMixin extends Input {
   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void sober$boatControls(CallbackInfo ci) {
      if (Boatfly.controlling()) {
         Teclas input = dev.sober.compat.Teclas.de(this);
         dev.sober.compat.Teclas.aplicar(this, new Teclas(input.comp_3159(), input.comp_3160(), input.comp_3161(), input.comp_3162(), false, Boatfly.exitPressed(), false));
      }
   }
}
