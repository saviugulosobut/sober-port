package dev.sober.mixin.feature;

import dev.sober.modules.Sneak;
import net.minecraft.class_10185;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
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
         Input input = (Input)(Object)this;
         class_10185 keys = input.field_54155;
         if (!keys.comp_3164()) {
            input.field_54155 = new class_10185(
               keys.comp_3159(), keys.comp_3160(), keys.comp_3161(), keys.comp_3162(), keys.comp_3163(), true, keys.comp_3165()
            );
         }
      }
   }
}
