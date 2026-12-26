package dev.sober.mixin;

import dev.sober.event.impl.MouseInputEvent;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Mouse.class})
public abstract class MouseEventsMixin {
   @Inject(
      method = {"method_1601"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void sober$mouseButtonEvent(long window, MouseInput input, int action, CallbackInfo ci) {
      if (MouseInputEvent.dispatch(window, input.button(), action, input.modifiers())) {
         ci.cancel();
      }
   }
}
