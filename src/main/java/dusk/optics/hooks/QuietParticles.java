package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ParticleManager.class})
abstract class QuietParticles {
   @Inject(
      method = {"method_3056"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void sober$skip(
      ParticleEffect var1, double var2, double var4, double var6, double var8, double var10, double var12, CallbackInfoReturnable<Particle> var14
   ) {
      if (VisualTrio.clear()) {
         ParticleType var15 = var1.getType();
         if (var15 == ParticleTypes.EXPLOSION_EMITTER
            || var15 == ParticleTypes.EXPLOSION
            || var15 == ParticleTypes.FLAME
            || var15 == ParticleTypes.SOUL_FIRE_FLAME
            || var15 == ParticleTypes.SMALL_FLAME) {
            var14.setReturnValue(null);
         }
      }
   }
}
