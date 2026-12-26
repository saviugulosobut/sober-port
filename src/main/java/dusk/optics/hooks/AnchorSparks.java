package dusk.optics.hooks;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dusk.optics.VisualTrio;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({RespawnAnchorBlock.class})
abstract class AnchorSparks {
   @WrapWithCondition(
      method = {"method_9496"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1937;method_8406(Lnet/minecraft/class_2394;DDDDDD)V"
      )},
      remap = false
   )
   private boolean sober$anchor(World var1, ParticleEffect var2, double var3, double var5, double var7, double var9, double var11, double var13) {
      return !VisualTrio.clear();
   }
}
