package dusk.wearhooks;

import dev.sober.compat.Boneco;
import dusk.feather.e;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ElytraFeatureRenderer.class})
public abstract class M1790 {
   @Inject(
      method = {"render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberWear$wingsInstead(
      MatrixStack matrices, VertexConsumerProvider buffers, int light, LivingEntity entity,
      float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch, CallbackInfo ci
   ) {
      if (entity instanceof AbstractClientPlayerEntity player && e.hidesElytra(Boneco.de(player, tickDelta, light))) {
         ci.cancel();
      }
   }
}
