package dusk.mix;

import com.mojang.blaze3d.systems.RenderSystem;
import dusk.Dusk;
import dusk.gifts.Prizes;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({RenderSystem.class})
abstract class FinishTexture {
   @ModifyVariable(
      method = {"setShaderTexture(ILnet/minecraft/util/Identifier;)V"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private static Identifier glint(Identifier var0) {
      return Prizes.apply(Dusk.glintTexture(var0), var0);
   }
}
