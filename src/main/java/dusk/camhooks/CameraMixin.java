package dusk.camhooks;

import dev.sober.SoberClient;
import dev.sober.modules.Freecam;
import dev.sober.modules.Freelook;
import dusk.Cameras;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Camera.class})
public abstract class CameraMixin {
   @Shadow
   private float field_18722;
   @Shadow
   private float field_18721;

   @Shadow
   protected abstract void method_19325(float var1, float var2);

   @Shadow
   protected abstract void method_19322(Vec3d var1);

   @Shadow
   protected abstract void method_19324(float var1, float var2, float var3);

   @Shadow
   private float method_19318(float var1) {
      throw new AssertionError();
   }

   @Inject(
      method = {"method_19321"},
      at = {@At("TAIL")}
   )
   private void sober$moveCamera(BlockView var1, Entity var2, boolean var3, boolean var4, float var5, CallbackInfo var6) {
      if (var2 == MinecraftClient.getInstance().player) {
         Freecam var7 = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
         if (var7.isActive()) {
            this.method_19325(var7.yaw(), var7.pitch());
            this.method_19322(var7.update());
         } else {
            Freelook var8 = (Freelook)Cameras.lookup(SoberClient.MODULES, Freelook.class);
            if (var8.isActive() || var8.exiting()) {
               this.method_19325(var8.yaw(), var8.pitch());
               this.method_19322(
                  new Vec3d(
                     MathHelper.lerp((double)var5, var2.prevX, var2.getX()),
                     MathHelper.lerp((double)var5, var2.prevY, var2.getY()) + MathHelper.lerp(var5, this.field_18722, this.field_18721),
                     MathHelper.lerp((double)var5, var2.prevZ, var2.getZ())
                  )
               );
               float var9 = (float)var8.distance();
               this.method_19324(-(var8.throughWalls() ? var9 : this.method_19318(var9)), 0.0F, 0.0F);
            }
         }
      }
   }
}
