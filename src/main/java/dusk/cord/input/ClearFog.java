package dusk.cord.input;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dusk.cord.ClearView;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BackgroundRenderer.class})
abstract class ClearFog {
   @ModifyExpressionValue(
      method = {"method_3210", "method_3211"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_4184;method_19334()Lnet/minecraft/class_5636;"
      )}
   )
   private static CameraSubmersionType soberClear(CameraSubmersionType type) {
      boolean clear = type == CameraSubmersionType.WATER && ClearView.on() || type == CameraSubmersionType.LAVA && ClearView.lava();
      return clear ? CameraSubmersionType.NONE : type;
   }
}
