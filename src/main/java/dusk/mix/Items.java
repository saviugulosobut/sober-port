package dusk.mix;

import dusk.Dusk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemRenderer.class})
abstract class Items {
   @Inject(method = {"getModel"}, at = {@At("RETURN")}, cancellable = true)
   private void sober$model(ItemStack stack, World world, LivingEntity entity, int seed, CallbackInfoReturnable<BakedModel> cir) {
      Identifier id = Registries.ITEM.getId(stack.getItem());
      Identifier custom = Dusk.item(id);
      if (!custom.equals(id)) {
         Identifier model = Identifier.of(custom.getNamespace(), "item/" + custom.getPath());
         BakedModel baked = MinecraftClient.getInstance().getBakedModelManager().getModel(model);
         if (baked != null) {
            cir.setReturnValue(baked);
         }
      }
   }
}
