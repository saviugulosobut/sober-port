package dusk.mix;

import dusk.Plates;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityRenderer.class})
abstract class PlateEntity {
   @Inject(
      method = {"method_62425"},
      at = {@At("RETURN")}
   )
   private void sober$names(Entity var1, float var2, CallbackInfoReturnable<EntityRenderState> var3) {
      if (Plates.handles(var1)) {
         EntityRenderState var4 = (EntityRenderState)var3.getReturnValue();
         var4.displayName = null;
         if (var4 instanceof PlayerEntityRenderState var5) {
            var5.playerName = null;
         }
      }
   }
}
