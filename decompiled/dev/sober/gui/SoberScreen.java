package dev.sober.gui;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;

public final class SoberScreen {
   static void image(DrawContext var0, BrandTextures.Sprite var1, float var2, float var3, float var4, float var5, int var6) {
      if (var1 != null) {
         Matrix3x2fStack var7 = var0.getMatrices();
         var7.pushMatrix();
         var7.translate(var2, var3);
         var7.scale(var4 / var1.width(), var5 / var1.height());
         var0.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            var1.id(),
            0,
            0,
            0.0F,
            0.0F,
            var1.width(),
            var1.height(),
            var1.width(),
            var1.height(),
            var1.width(),
            var1.height(),
            var6
         );
         var7.popMatrix();
      }
   }
}
