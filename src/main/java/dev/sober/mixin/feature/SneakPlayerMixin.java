package dev.sober.mixin.feature;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.sober.modules.Sneak;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({ClientPlayerEntity.class})
public abstract class SneakPlayerMixin {
   // a pe: o agachar vai para o servidor como comando
   @ModifyExpressionValue(
      method = {"sendMovementPackets"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;isSneaking()Z"
      )}
   )
   private boolean sober$packetSneak(boolean original) {
      return soberSneak(original);
   }

   // montado: vai dentro do PlayerInputC2SPacket
   @ModifyExpressionValue(
      method = {"tick"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/input/Input;sneaking:Z",
         opcode = 180
      )},
      require = 0
   )
   private boolean sober$vehicleSneak(boolean original) {
      return soberSneak(original);
   }

   private static boolean soberSneak(boolean original) {
      Sneak sneak = Sneak.active;
      return original || sneak != null && sneak.doPacket();
   }
}
