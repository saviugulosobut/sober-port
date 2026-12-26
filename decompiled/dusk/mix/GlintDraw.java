package dusk.mix;

import dusk.LiveGlint;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.render.item.KeyedItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GuiRenderer.class})
abstract class GlintDraw {
   @Inject(
      method = {"method_70889"},
      at = {@At("HEAD")}
   )
   private void soberBeginSword(KeyedItemRenderState var1, MatrixStack var2, int var3, int var4, int var5, CallbackInfo var6) {
      LiveGlint.start(var1);
   }

   @Inject(
      method = {"method_70889"},
      at = {@At("RETURN")}
   )
   private void soberEndSword(CallbackInfo var1) {
      LiveGlint.stop();
   }
}
