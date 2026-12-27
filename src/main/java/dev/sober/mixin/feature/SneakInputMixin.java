package dev.sober.mixin.feature;

import dev.sober.modules.Sneak;
import dev.sober.compat.Teclas;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class SneakInputMixin {
   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void sober$forceSneak(CallbackInfo ci) {
      Sneak sneak = Sneak.active;
      if (sneak != null && sneak.doVanilla()) {
         Input input = (Input)(Object)this;
         Teclas keys = dev.sober.compat.Teclas.de(input);
         if (!keys.comp_3164()) {
            dev.sober.compat.Teclas.aplicar(input, new Teclas(
               keys.comp_3159(), keys.comp_3160(), keys.comp_3161(), keys.comp_3162(), keys.comp_3163(), true, keys.comp_3165()
            ));
         }
      }
   }
}
