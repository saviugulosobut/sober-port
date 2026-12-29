package dev.sober.mixin.feature;

import dev.sober.modules.Speed;
import net.minecraft.client.render.RenderTickCounter.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Dynamic.class})
public abstract class TimerMixin {
   @Shadow
   private float field_51958;

   @Inject(
      method = {"beginRenderTick(J)I"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/class_9779$class_9781;field_51962:J",
         opcode = 181
      )}
   )
   private void sober$speedTimer(long time, CallbackInfoReturnable<Integer> cir) {
      float multiplier = Speed.timerMultiplier;
      if (multiplier != 1.0F) {
         this.field_51958 *= multiplier;
      }
   }
}
