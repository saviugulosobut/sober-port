package dusk.lighthooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dusk.light.s;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameRenderer.class})
public abstract class M1671 {
   @WrapOperation(
      method = {"renderHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"
      )}
   )
   private void soberGlow$radianceHand(HeldItemRenderer renderer, float tickDelta, MatrixStack matrices,
         VertexConsumerProvider.Immediate consumers, ClientPlayerEntity player, int light, Operation<Void> original) {
      s.beginHand();
      original.call(new Object[]{renderer, tickDelta, matrices, consumers, player, light});
      s.drawHandMask();
   }

   @Inject(method = {"renderWorld"}, at = {@At("TAIL")})
   private void soberGlow$radianceLight(RenderTickCounter counter, CallbackInfo ci) {
      s.composite();
   }
}
