package dev.sober.modules;

import dev.sober.module.Category;
import dev.sober.module.Module;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;

public class Gamble extends Module {
   public Gamble() {
      super("Gamble", "Ask to open DonutGlint in your browser.", Category.DONUT);
   }

   @Override
   public void onEnable() {
      this.setEnabledSilently(false);
      ConfirmLinkScreen.open(mc.currentScreen, "https://donutglint.com/");
   }

   @Override
   public boolean showInHud() {
      return false;
   }
}
