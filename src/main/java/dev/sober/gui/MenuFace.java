package dev.sober.gui;

import dev.sober.module.Module;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class MenuFace {
   public static List<?> rows(Module var0) {
      return var0 instanceof MenuOptions ? List.of() : var0.getSettings();
   }

   public static boolean binding(Module var0) {
      return !(var0 instanceof MenuOptions) && var0.bindable();
   }

   public static String header(Module var0) {
      return var0 instanceof MenuOptions ? "THEMES" : "PRESETS";
   }

   private static float width(String var0) {
      return CrispText.width(var0, "xuong-regular.ttf", 10.0F, 0.0F);
   }

   public static void skin(DrawContext var0, String var1, int var2, int var3, int var4, int var5, boolean var6) {
      if (width(var1) > var4) {
         while (!var1.isEmpty() && width(var1 + "..") > var4) {
            var1 = var1.substring(0, var1.offsetByCodePoints(var1.length(), -1));
         }

         var1 = var1 + "..";
      }

      float var7 = var2 + (var6 ? (var4 - width(var1)) * 0.5F : 0.0F);
      if (var5 != -15724528) {
         CrispText.draw(var0, var1, "xuong-regular.ttf", var7 + 0.55F, var3 + 8.55F, 10.0F, 0.0F, -1728053248);
      }

      CrispText.draw(var0, var1, "xuong-regular.ttf", var7, var3 + 8.0F, 10.0F, 0.0F, var5);
   }

   public static void dropdown(DrawContext var0, TextRenderer var1, String var2, int var3, int var4, int var5) {
      centered(var0, var2, var3, var4, var5);
   }

   public static void centered(DrawContext var0, String var1, int var2, int var3, int var4) {
      float var5 = var2 - width(var1) * 0.5F;
      CrispText.draw(var0, var1, "xuong-regular.ttf", var5 + 0.55F, var3 + 8.55F, 10.0F, 0.0F, -1728053248);
      CrispText.draw(var0, var1, "xuong-regular.ttf", var5, var3 + 8, 10.0F, 0.0F, var4);
   }
}
