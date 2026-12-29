package dusk.impact;

import dusk.Fullbright;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({LightmapTextureManager.class})
abstract class Light {
   /* Na 1.21.1 o mapa de luz e calculado na CPU: aplica o minimo em cada canal da cor final. */
   @ModifyArg(
      method = {"method_3313"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1011;method_4305(III)V"
      ),
      index = 2
   )
   private int sober$lift(int color) {
      int result = color & 0xFF000000;
      for (int shift = 0; shift < 24; shift += 8) {
         int channel = (int)(Fullbright.lift((color >> shift & 0xFF) / 255.0F) * 255.0F);
         result |= channel << shift;
      }
      return result;
   }
}
