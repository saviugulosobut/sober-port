package dusk.camhooks;

import dev.sober.SoberClient;
import dev.sober.modules.Freecam;
import dev.sober.modules.Freelook;
import dusk.Cameras;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class})
public abstract class EntityLookMixin {
   @Inject(
      method = {"method_5872"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void sober$cameraLook(double var1, double var3, CallbackInfo var5) {
      if ((Object)this == MinecraftClient.getInstance().player) {
         Freecam var6 = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
         if (var6 != null && var6.isActive()) {
            var6.turn(var1, var3);
            var5.cancel();
         } else {
            Freelook var7 = (Freelook)Cameras.lookup(SoberClient.MODULES, Freelook.class);
            if (var7 != null && var7.isActive()) {
               var7.turn(var1, var3);
               var5.cancel();
            }
         }
      }
   }
}
