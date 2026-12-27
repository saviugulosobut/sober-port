package dusk.mix;

import dusk.Dusk;
import dusk.GlintFilter;
import dusk.LiveGlint;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemStack.class})
abstract class Shine {
   @Inject(
      method = {"method_7958"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void shine(CallbackInfoReturnable<Boolean> var1) {
      if (LiveGlint.sample(this)) {
         var1.setReturnValue(Boolean.TRUE);
      } else {
         int var2 = Dusk.mode(0);
         if (var2 >= 0) {
            var1.setReturnValue(
               GlintFilter.allow(var2 == 0 || var2 == 1 && Registries.ITEM.getId(((ItemStack)(Object)this).getItem()).getPath().endsWith("_sword"), (ItemStack)(Object)this)
            );
         }
      }
   }
}
