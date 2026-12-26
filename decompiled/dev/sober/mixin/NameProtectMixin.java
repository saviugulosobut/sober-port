package dev.sober.mixin;

import dev.sober.modules.sc.NameProtect;
import net.minecraft.text.TextVisitFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(
   value = {TextVisitFactory.class},
   remap = false
)
public abstract class NameProtectMixin {
   @ModifyVariable(
      method = {"*(Ljava/lang/String;ILnet/minecraft/class_2583;Lnet/minecraft/class_2583;Lnet/minecraft/class_5224;)Z", "method_27479(Ljava/lang/String;Lnet/minecraft/class_2583;Lnet/minecraft/class_5224;)Z"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      require = 0,
      remap = false
   )
   private static String sober$nameProtect(String var0) {
      return NameProtect.replace(var0);
   }
}
