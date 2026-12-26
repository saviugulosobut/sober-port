package dusk.lighthooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dusk.light.s;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityRenderManager.class})
public abstract class M1670 {
   private static final String RENDERER_SUBMIT = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V";

   @Inject(
      method = {"method_72977"},
      at = {@At("RETURN")}
   )
   private void soberGlow$radianceExtract(Entity var1, float var2, CallbackInfoReturnable<EntityRenderState> var3) {
      s.extract(var1, (EntityRenderState)var3.getReturnValue());
   }

   @WrapOperation(
      method = {"method_72976"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_897;method_3936(Lnet/minecraft/class_10017;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"
      )}
   )
   private void soberGlow$radiance(
      EntityRenderer<?, ?> var1, EntityRenderState var2, MatrixStack var3, OrderedRenderCommandQueue var4, CameraRenderState var5, Operation<Void> var6
   ) {
      var6.call(new Object[]{var1, var2, var3, s.collector(var2, var4), var5});
   }
}
