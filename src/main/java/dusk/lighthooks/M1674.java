package dusk.lighthooks;

import dusk.light.s;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({OutlineVertexConsumerProvider.class})
public abstract class M1674 {
   @Shadow
   private int field_61740;

   @Inject(
      method = {"method_73477"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberGlow$radianceMask(RenderLayer var1, CallbackInfoReturnable<VertexConsumer> var2) {
      VertexConsumer var3 = s.maskBuffer(this.field_61740, var1);
      if (var3 != null) {
         var2.setReturnValue(var3);
      }
   }
}
