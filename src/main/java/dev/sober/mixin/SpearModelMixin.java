package dev.sober.mixin;

import dev.sober.render.SpearModels;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemRenderer.class})
public abstract class SpearModelMixin {
   @Inject(
      method = {"method_4019"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void sober$spear(ItemStack stack, World world, LivingEntity entity, int seed, CallbackInfoReturnable<BakedModel> cir) {
      BakedModel spear = SpearModels.find(stack);
      if (spear != null) {
         cir.setReturnValue(spear);
      }
   }
}
