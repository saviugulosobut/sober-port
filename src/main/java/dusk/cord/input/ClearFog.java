package dusk.cord.input;

import dusk.cord.ClearView;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BackgroundRenderer.class})
abstract class ClearFog {
   @Inject(
      method = {"method_71652"},
      at = {@At("RETURN")},
      cancellable = true,
      remap = false
   )
   private void soberClear(CallbackInfoReturnable<CameraSubmersionType> var1) {
      CameraSubmersionType var2 = (CameraSubmersionType)var1.getReturnValue();
      if (var2 == CameraSubmersionType.WATER && ClearView.on() || var2 == CameraSubmersionType.LAVA && ClearView.lava()) {
         var1.setReturnValue(CameraSubmersionType.field_60563);
      }
   }
}
