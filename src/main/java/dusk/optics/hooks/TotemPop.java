package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({GameRenderer.class})
abstract class TotemPop {
   @Shadow
   private ItemStack floatingItem;

   @ModifyArgs(
      method = {"renderFloatingItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"
      )}
   )
   private void sober$pop(Args var1) {
      float var2 = VisualTrio.size(this.floatingItem);
      if (var2 != 1.0F) {
         for (int var3 = 0; var3 < 3; var3++) {
            var1.set(var3, (Float)var1.get(var3) * var2);
         }
      }
   }
}
