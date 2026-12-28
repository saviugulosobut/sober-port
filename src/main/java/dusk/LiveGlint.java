package dusk;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Na 1.21.1 o item da interface e desenhado na hora, entao basta marcar a chamada. */
public final class LiveGlint {
   private static ItemStack sword;
   private static boolean drawing;

   public static int mode(int var0) {
      return drawing && var0 == 0 ? 0 : Dusk.mode(var0);
   }

   public static boolean sample(Object var0) {
      return drawing && var0 == sword;
   }

   public static void draw(DrawContext var0, int var1, int var2, int var3) {
      if (sword == null) {
         sword = new ItemStack(Items.NETHERITE_SWORD);
      }

      dev.sober.compat.Matriz2D var4 = dev.sober.compat.Matriz2D.of(var0);
      var4.pushMatrix();

      try {
         var4.translate(var1, var2);
         var4.scale(var3 / 16.0F, var3 / 16.0F);
         drawing = true;
         var0.drawItem(sword, 0, 0);
      } finally {
         drawing = false;
         var4.popMatrix();
      }
   }
}
