package dusk.wearhooks;

import dusk.feather.d;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityRenderer.class})
public abstract class M1791 {
   @Inject(
      method = {"<init>"},
      at = {@At("TAIL")}
   )
   private void soberWear$wingsLayer(Context var1, boolean var2, CallbackInfo var3) {
      PlayerEntityRenderer var4 = (PlayerEntityRenderer)(Object)this;
      ((M1439)var4).soberWear$addLayer(new d(var4));
   }
}
