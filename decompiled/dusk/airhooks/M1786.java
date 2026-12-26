package dusk.airhooks;

import dusk.Atmosphere;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.render.state.WeatherRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WeatherRendering.class})
public abstract class M1786 {
   @Inject(
      method = {"method_62315"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberAir$precipitation(World var1, int var2, float var3, Vec3d var4, WeatherRenderState var5, CallbackInfo var6) {
      if (Atmosphere.WEATHER.enabled() && true) {
         var5.intensity = 0.0F;
         var5.rainPieces.clear();
         var5.snowPieces.clear();
         var6.cancel();
      }
   }

   @Inject(
      method = {"method_62319"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void soberAir$rainSound(ClientWorld var1, Camera var2, int var3, ParticlesMode var4, int var5, CallbackInfo var6) {
      if (Atmosphere.WEATHER.enabled()) {
         var6.cancel();
      }
   }
}
