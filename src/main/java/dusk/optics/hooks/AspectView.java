package dusk.optics.hooks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dusk.optics.VisualTrio;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({GameRenderer.class})
abstract class AspectView {
   @ModifyExpressionValue(
      method = {"method_3196"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Integer;intValue()I",
         remap = false
      )},
      remap = false
   )
   private int sober$fov(int var1) {
      return VisualTrio.baseFov(var1);
   }
}
