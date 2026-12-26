package dev.sober.gui;

import net.minecraft.class_10799;
import net.minecraft.client.gui.DrawContext;

public final class SoberScreen {
   static void image(DrawContext var0, BrandTextures.Sprite var1, float var2, float var3, float var4, float var5, int var6) {
      if (var1 != null) {
         dev.sober.compat.Matriz2D var7 = dev.sober.compat.Matriz2D.of(var0);
         var7.pushMatrix();
         var7.translate(var2, var3);
         var7.scale(var4 / var1.width(), var5 / var1.height());
         var0.method_25293(
            class_10799.field_56883, var1.id(), 0, 0, 0.0F, 0.0F, var1.width(), var1.height(), var1.width(), var1.height(), var1.width(), var1.height(), var6
         );
         var7.popMatrix();
      }
   }
}
