package dusk.mix;

import dusk.Plates;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InGameHud.class})
abstract class PlateHud {
   @Inject(
      method = {"method_1753"},
      at = {@At("TAIL")}
   )
   private void sober$cards(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
      Plates.render(var1, var2);
   }
}
