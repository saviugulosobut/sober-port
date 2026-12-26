package dusk.cord;

import dev.sober.gui.ScWidgets;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public final class ScHudInput {
   private ScHudInput() {
   }

   public static void editor(DrawContext var0, int var1, int var2) {
      try {
         ClientWidgets.editor(var0, var1, var2);
      } catch (RuntimeException var5) {
      }

      try {
         ScWidgets.editor(var0, var1, var2);
      } catch (RuntimeException var4) {
         System.err.println("[Sober] SC HUD editor: " + var4);
      }
   }

   public static boolean grab(int var0, int var1) {
      try {
         if (ScWidgets.grab(var0, var1)) {
            return true;
         }
      } catch (RuntimeException var3) {
      }

      return ClientWidgets.grab(var0, var1);
   }

   public static List<Object> soundsOnly(Object var0, Object var1, Object var2, Object var3, Object var4, Object var5) {
      return List.of(var5);
   }

   public static boolean scroll(int var0, int var1, double var2) {
      try {
         if (ScWidgets.scroll(var0, var1, var2)) {
            return true;
         }
      } catch (RuntimeException var5) {
      }

      return ClientWidgets.scroll(var0, var1, var2);
   }
}
