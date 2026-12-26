package dusk.camhooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.sober.SoberClient;
import dev.sober.modules.Freecam;
import dev.sober.modules.Freelook;
import dusk.Cameras;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Mouse.class})
public abstract class MouseMixin {
   @WrapOperation(
      method = {"method_1606"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_746;method_5872(DD)V"
      )},
      require = 0
   )
   private void sober$look(ClientPlayerEntity var1, double var2, double var4, Operation<Void> var6) {
      Freecam var8 = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
      if (var8 != null && var8.isActive()) {
         var8.turn(var2, var4);
      } else {
         Freelook var9 = (Freelook)Cameras.lookup(SoberClient.MODULES, Freelook.class);
         if (var9 != null && var9.isActive()) {
            var9.turn(var2, var4);
         } else {
            var6.call(new Object[]{var1, var2, var4});
         }
      }
   }

   @Inject(
      method = {"method_1598"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void sober$scroll(long var1, double var3, double var5, CallbackInfo var7) {
      MinecraftClient var8 = MinecraftClient.getInstance();
      if (var8.currentScreen == null && var8.player != null && var5 != 0.0) {
         Freecam var10 = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
         if (var10 == null || !var10.isActive()) {
            Freelook var11 = (Freelook)Cameras.lookup(SoberClient.MODULES, Freelook.class);
            if (var11 != null && var11.isActive()) {
               var11.scroll(var5);
               var7.cancel();
            }
         } else if (var10.scroll(var5)) {
            var7.cancel();
         }
      }
   }
}
