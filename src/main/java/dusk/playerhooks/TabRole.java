package dusk.playerhooks;

import dusk.PlayerTools;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerListHud.class})
abstract class TabRole {
   @Inject(
      method = {"method_1918"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void sober$previewRole(PlayerListEntry var1, CallbackInfoReturnable<Text> var2) {
      Text var3 = (Text)var2.getReturnValue();
      Text var4 = PlayerTools.label(var1, var3);
      if (var3 != var4) {
         var2.setReturnValue(var4);
      }
   }
}
