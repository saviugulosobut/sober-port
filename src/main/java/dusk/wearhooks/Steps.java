package dusk.wearhooks;

import dusk.Dance;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityModel.class})
abstract class Steps {
   /** A 1.21.1 nao zera o modelo a cada quadro; sem isto a danca acumula. */
   @Inject(
      method = {"setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V"},
      at = {@At("HEAD")}
   )
   private void sober$reset(LivingEntity entity, float a, float b, float c, float d, float e, CallbackInfo info) {
      PlayerEntityModel<?> model = (PlayerEntityModel<?>)(Object)this;

      for (ModelPart part : new ModelPart[]{model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg}) {
         part.resetTransform();
      }
   }

   @Inject(
      method = {"setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V"},
      at = {@At("TAIL")}
   )
   private void sober$step(LivingEntity entity, float a, float b, float c, float d, float e, CallbackInfo info) {
      Dance.pose((PlayerEntityModel<?>)(Object)this, entity);
   }
}
