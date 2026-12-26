package dev.sober.modules;

import dev.sober.module.Category;
import dev.sober.module.Module;

public class AutoMine extends Module {
   public AutoMine() {
      super(
         "Auto Mine",
         "Keeps mining the block you look at, like holding left click, until you turn the module off. Pauses while a menu is open.",
         Category.DONUT
      );
   }

   @Override
   public void onTick() {
      if (mc.player != null) {
         mc.options.attackKey.setPressed(mc.currentScreen == null);
      }
   }

   @Override
   public void onDisable() {
      if (mc.options != null) {
         mc.options.attackKey.setPressed(false);
      }
   }
}
