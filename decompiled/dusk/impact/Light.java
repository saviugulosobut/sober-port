package dusk.impact;

import dusk.Fullbright;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({LightmapTextureManager.class})
abstract class Light {
   @ModifyArg(
      method = {"method_3313"},
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;",
         ordinal = 0
      ),
      index = 0
   )
   private float sober$ambient(float var1) {
      return Fullbright.lift(var1);
   }

   @ModifyArg(
      method = {"method_3313"},
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;",
         ordinal = 3
      ),
      index = 0
   )
   private float sober$vision(float var1) {
      return Fullbright.lift(var1);
   }
}
