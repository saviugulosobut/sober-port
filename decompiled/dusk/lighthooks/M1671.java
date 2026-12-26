package dusk.lighthooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import dusk.light.s;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.ProjectionMatrix3;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameRenderer.class})
public abstract class M1671 {
   private static final String HANDS = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V";
   private static final String HUD_PROJECTION = "Lnet/minecraft/client/renderer/CachedPerspectiveProjectionMatrixBuffer;getBuffer(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;";
   private static final String SCREEN_EFFECTS = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderScreenEffect(ZFLnet/minecraft/client/renderer/SubmitNodeCollector;)V";

   @WrapOperation(
      method = {"method_3172"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_759;method_22976(FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_746;I)V"
      )}
   )
   private void soberGlow$radianceHand(
      HeldItemRenderer var1, float var2, MatrixStack var3, OrderedRenderCommandQueue var4, ClientPlayerEntity var5, int var6, Operation<Void> var7
   ) {
      var7.call(new Object[]{var1, var2, var3, s.handCollector(var4), var5, var6});
      s.drawHandMask();
   }

   @WrapOperation(
      method = {"method_3188"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_11279;method_71095(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      )}
   )
   private GpuBufferSlice soberGlow$radianceHudProjection(ProjectionMatrix3 var1, int var2, int var3, float var4, Operation<GpuBufferSlice> var5) {
      s.hudProjection(var2, var3, var4);
      return (GpuBufferSlice)var5.call(new Object[]{var1, var2, var3, var4});
   }

   @Inject(
      method = {"method_3188"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_4603;method_23067(ZFLnet/minecraft/class_11659;)V"
      )}
   )
   private void soberGlow$radianceLight(RenderTickCounter var1, CallbackInfo var2) {
      s.composite();
   }
}
