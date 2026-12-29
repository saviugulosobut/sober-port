package dusk.cord.input;

import dusk.cord.ClientWidgets;
import net.minecraft.client.Mouse;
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
   private void sober$widgets(long window, int button, int action, int modifiers, CallbackInfo ci) {
      dev.sober.compat.BotaoInput event = new dev.sober.compat.BotaoInput(button, modifiers);
      ClientWidgets.mouse(window, action, event);
   }
}
