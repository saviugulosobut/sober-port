package dusk.lighthooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dusk.light.s;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({HeldItemRenderer.class})
public abstract class M1672 {
   @WrapOperation(
      method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
      )}
   )
   private void soberGlow$radianceProvider(HeldItemRenderer renderer, AbstractClientPlayerEntity player, float tickDelta, float pitch,
         Hand hand, float swing, ItemStack stack, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light,
         Operation<Void> original) {
      original.call(new Object[]{renderer, player, tickDelta, pitch, hand, swing, stack, equip, matrices, s.handCollector(consumers), light});
   }

   @WrapOperation(
      method = {"renderFirstPersonItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
      )}
   )
   private void soberGlow$radianceItem(
      HeldItemRenderer var1,
      LivingEntity var2,
      ItemStack var3,
      ModelTransformationMode var4,
      boolean leftHanded,
      MatrixStack var5,
      VertexConsumerProvider var6,
      int var7,
      Operation<Void> var8
   ) {
      s.submittingItem(var3);

      try {
         var8.call(new Object[]{var1, var2, var3, var4, leftHanded, var5, var6, var7});
      } finally {
         s.submittingItem(null);
      }
   }
}
