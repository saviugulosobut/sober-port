package dusk.mix;

import dusk.Dusk;
import dusk.gifts.Prizes;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({RenderSetup.class})
abstract class FinishTexture {
   @ModifyArg(
      method = {"method_75926"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1060;method_4619(Lnet/minecraft/class_2960;)Lnet/minecraft/class_1044;"
      ),
      index = 0
   )
   private Identifier glint(Identifier var1) {
      return Prizes.apply(Dusk.glintTexture(var1), var1);
   }
}
