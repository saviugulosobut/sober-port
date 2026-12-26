package dusk.gifts;

import dev.sober.gui.GlassScreen;
import dev.sober.gui.MenuFace;
import dev.sober.module.Category;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public final class Custom {
   public static void tab(DrawContext g, int x, int y) {
      int l = g.getScaledWindowWidth() / 2 - 27;
      int t = g.getScaledWindowHeight() - 25;
      MenuFace.dropdown(g, MinecraftClient.getInstance().textRenderer, "Packs", l + 26, t + 6, -1);
   }

   public static boolean enter(Screen screen, Click e) {
      if (e.button() == 0
         && !(e.x() < screen.width / 2 - 27)
         && !(e.x() >= screen.width / 2 + 27)
         && !(e.y() < screen.height - 25)
         && !(e.y() >= screen.height - 6)) {
         showSidebar();
         return true;
      } else {
         return false;
      }
   }

   private static void showSidebar() {
      MinecraftClient.getInstance().setScreen(GlassScreen.openCategory(Category.PACKS));
   }
}
