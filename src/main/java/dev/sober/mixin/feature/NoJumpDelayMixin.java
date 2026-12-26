package dev.sober.mixin.feature;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.sober.modules.NoJumpDelay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({LivingEntity.class})
public abstract class NoJumpDelayMixin {
   @Shadow
   private int field_6228;

   @WrapOperation(
      method = {"method_6007"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/class_1309;field_6228:I",
         opcode = 181
      )}
   )
   private void sober$noJumpDelay(LivingEntity self, int ticks, Operation<Void> original) {
      NoJumpDelay module = NoJumpDelay.active;
      if (module != null && ticks > this.field_6228 && self == MinecraftClient.getInstance().player) {
         ticks = module.rearm(ticks);
      }

      original.call(new Object[]{self, ticks});
   }
}
