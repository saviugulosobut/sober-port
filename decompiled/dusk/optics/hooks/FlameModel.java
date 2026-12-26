package dusk.optics.hooks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dusk.optics.VisualTrio;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.block.BlockModels;
import net.minecraft.client.render.model.BlockStateModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BlockModels.class})
abstract class FlameModel {
   @ModifyReturnValue(
      method = {"method_3335"},
      at = {@At("RETURN")},
      remap = false
   )
   private BlockStateModel sober$flames(BlockStateModel var1, BlockState var2) {
      return VisualTrio.fireModel(var1, var2);
   }
}
