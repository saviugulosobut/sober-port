package dusk.mix;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dusk.Plates;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({EntityRenderer.class})
abstract class PlateEntity {
   /** Esconde o nome do jogo (e o texto abaixo dele) quando a placa do Sober assume. */
   @ModifyExpressionValue(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/EntityRenderer;hasLabel(Lnet/minecraft/entity/Entity;)Z"
      )
   )
   private boolean sober$names(boolean original, @Local(argsOnly = true) Entity entity) {
      return original && !Plates.handles(entity);
   }
}
