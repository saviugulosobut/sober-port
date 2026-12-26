package dev.sober.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;

final class NamedPresets {
   static float width(String var0, float var1, boolean var2) {
      return Math.max(34.0F, MinecraftClient.getInstance().textRenderer.getWidth(var0) * 0.9F + 2.0F);
   }

   static String fit(String var0, float var1, float var2, boolean var3) {
      return var0;
   }

   static void label(SettingsPane var0, DrawContext var1, String var2, float var3, float var4, float var5, int var6, boolean var7) {
      TextRenderer var8 = MinecraftClient.getInstance().textRenderer;
      Matrix3x2fStack var9 = var1.getMatrices();
      float var10 = width(var2, var5, var7);
      float var11 = (var10 - var8.getWidth(var2) * 0.9F) * 0.5F;
      var9.pushMatrix();

      try {
         var9.translate(var3 + var11, var4 - 0.25F);
         var9.scale(0.9F, 0.9F);
         var1.drawTextWithShadow(var8, var2, 0, 0, var6 | 0xFF000000);
      } finally {
         var9.popMatrix();
      }
   }
}
