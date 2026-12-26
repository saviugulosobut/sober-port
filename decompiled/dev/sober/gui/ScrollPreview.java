package dev.sober.gui;

import dev.sober.module.Module;
import dusk.Plates;
import net.minecraft.client.gui.DrawContext;

public class ScrollPreview {
   public static void draw(DrawContext var0, Module var1, float var2, float var3, float var4, float var5, float var6) {
      if (var1 instanceof Plates) {
         int var7 = Math.round(var2);
         int var8 = Math.round(var3);
         int var9 = Math.round(var4);
         int var10 = Math.round(var5);
         var0.fill(var7, var8, var7 + var9, var8 + var10, Math.round(var6 * 180.0F) << 24 | 1383469);
         Plates.preview(var0, var7, var8, var9, var10);
      } else {
         ModulePreview.draw(var0, var1, var2, var3, var4, var5, var6);
      }
   }
}
