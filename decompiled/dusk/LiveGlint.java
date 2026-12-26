package dusk;

import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import net.minecraft.client.render.item.KeyedItemRenderState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.joml.Matrix3x2fStack;

public final class LiveGlint {
   private static final Object KEY = new Object();
   private static ItemStack sword;
   private static boolean building;
   private static boolean drawing;

   public static int mode(int var0) {
      return drawing && var0 == 0 ? 0 : Dusk.mode(var0);
   }

   public static boolean sample(Object var0) {
      return building && var0 == sword;
   }

   public static void tag(ItemGuiElementRenderState var0) {
      if (building) {
         var0.state().addModelKey(KEY);
      }
   }

   public static void start(KeyedItemRenderState var0) {
      drawing = var0.getModelKey() instanceof List var1 && !var1.isEmpty() && var1.getLast() == KEY;
   }

   public static void stop() {
      drawing = false;
   }

   public static void draw(DrawContext var0, int var1, int var2, int var3) {
      if (sword == null) {
         sword = new ItemStack(Items.NETHERITE_SWORD);
      }

      Matrix3x2fStack var4 = var0.getMatrices();
      var4.pushMatrix();

      try {
         var4.translate(var1, var2);
         var4.scale(var3 / 16.0F, var3 / 16.0F);
         building = true;
         var0.drawItem(sword, 0, 0);
      } finally {
         building = false;
         var4.popMatrix();
      }
   }
}
