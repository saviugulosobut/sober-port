package dusk.camhooks;

import dev.sober.SoberClient;
import dev.sober.modules.Freecam;
import dusk.Cameras;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.math.Vec2f;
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
   private void sober$freezePlayer(CallbackInfo var1) {
      Freecam var2 = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
      if (var2.isActive()) {
         dev.sober.compat.Teclas.aplicar(this, var2.frozenInput());
         ((net.minecraft.client.input.Input)(Object)this).movementForward = 0.0F;
      ((net.minecraft.client.input.Input)(Object)this).movementSideways = 0.0F;
      }
   }
}
