package dusk.camhooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.sober.SoberClient;
import dev.sober.modules.Freecam;
import dusk.Cameras;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({GameRenderer.class})
public abstract class GameRendererMixin {
   @WrapOperation(
      method = {"method_3172"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_5498;method_31034()Z"
      )},
      require = 0
   )
   private boolean sober$freecamHands(Perspective var1, Operation<Boolean> var2) {
      if ((Boolean)var2.call(new Object[]{var1})) {
         return true;
      } else {
         Freecam var3 = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
         return var3 != null && var3.showsHands();
      }
   }
}
