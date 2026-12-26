package dusk.cord.input;

import dusk.cord.ClientWidgets;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Mouse.class})
public abstract class MouseHook {
   @Inject(
      method = {"method_1601"},
      at = {@At("HEAD")}
   )
   private void sober$widgets(long window, MouseInput event, int action, CallbackInfo ci) {
      ClientWidgets.mouse(window, action, event);
   }
}
