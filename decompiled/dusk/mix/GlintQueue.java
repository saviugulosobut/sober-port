package dusk.mix;

import dusk.LiveGlint;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GuiRenderState.class})
abstract class GlintQueue {
   @Inject(
      method = {"method_70920"},
      at = {@At("HEAD")}
   )
   private void soberTagSword(ItemGuiElementRenderState var1, CallbackInfo var2) {
      LiveGlint.tag(var1);
   }
}
