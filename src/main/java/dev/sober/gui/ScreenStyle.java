package dev.sober.gui;

import dev.sober.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextVisitFactory;
import org.joml.Matrix3x2fStack;

public final class ScreenStyle {
   private static final int CARD = 2895926;
   private static final int CARD_HOVER = 3817287;
   private static final int DEEP = 1777187;
   private static final int ACCENT = 14014942;
   static final int SOBER_R = 4;

   private ScreenStyle() {
   }

   private static Module menu() {
      return null;
   }

   public static boolean screens() {
      return false;
   }

   public static boolean widgets() {
      return false;
   }

   public static int color() {
      return 0;
   }

   private static int tint() {
      return 0;
   }

   static int alpha(int var0, float var1) {
      return 0;
   }

   static int mix(int var0, int var1, float var2) {
      return 0;
   }

   private static float hash(int var0) {
      return 0.0F;
   }

   private static float animate(Object var0, boolean var1) {
      return 0.0F;
   }

   public static void primary(Object var0) {
   }

   public static boolean glassMenu() {
      return false;
   }

   public static boolean glass(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6) {
      return false;
   }

   public static void shadow(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6) {
   }

   public static void flat(Object var0) {
   }

   public static void sdf(DrawContext var0, String var1, float var2, float var3, float var4, int var5) {
   }

   public static void sdf(DrawContext var0, String var1, float var2, float var3, float var4, int var5, boolean var6) {
   }

   public static boolean label(DrawContext var0, Object var1, Text var2, int var3, int var4, int var5, int var6, boolean var7, float var8) {
      return false;
   }

   public static boolean consumeLabel() {
      return false;
   }

   public static int readable(int var0) {
      return 0;
   }

   public static void neon(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6, float var7) {
   }

   public static void topLight(DrawContext var0, int var1, int var2, int var3, int var4, float var5) {
   }

   public static boolean vanillaPlus() {
      return false;
   }

   public static boolean home() {
      return false;
   }

   public static boolean soberStyle() {
      return false;
   }

   private static int accent() {
      return 0;
   }

   public static void crispPanel(DrawContext var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7) {
   }

   public static void soberPill(DrawContext var0, int var1, int var2, int var3, int var4, float var5, boolean var6, float var7) {
   }

   public static void soberPanel(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8) {
   }

   public static float intro(long var0, MinecraftClient var2, Screen var3) {
      return 0.0F;
   }

   public static void introVeil(DrawContext var0, int var1, int var2, float var3) {
   }

   private static void homeBackdrop(DrawContext var0, int var1, int var2, float var3) {
   }

   public static void backdrop(DrawContext var0, int var1, int var2) {
   }

   public static void serverIconOverlay(DrawContext var0, int var1, int var2) {
   }

   public static void serverIconSprite(DrawContext var0, int var1, int var2, String var3) {
   }

   public static void darkening(DrawContext var0, int var1, int var2, int var3, int var4) {
   }

   public static void button(DrawContext var0, Object var1, int var2, int var3, int var4, int var5, boolean var6, boolean var7, float var8) {
   }

   private static void plainButton(DrawContext var0, Object var1, int var2, int var3, int var4, int var5, boolean var6, boolean var7, float var8) {
   }

   private static int mixAlpha(int var0, int var1, float var2, float var3) {
      return 0;
   }

   private static void homeButton(DrawContext var0, Object var1, int var2, int var3, int var4, int var5, boolean var6, boolean var7, float var8) {
   }

   public static void textField(DrawContext var0, Object var1, int var2, int var3, int var4, int var5, boolean var6) {
   }

   public static void sliderTrack(DrawContext var0, int var1, int var2, int var3, int var4, float var5) {
   }

   public static void sliderHandle(DrawContext var0, int var1, int var2, int var3, int var4, boolean var5, float var6) {
   }

   public static void listBackground(DrawContext var0, int var1, int var2, int var3, int var4) {
   }

   public static void separators(DrawContext var0, int var1, int var2, int var3, int var4) {
   }

   public static void selection(DrawContext var0, int var1, int var2, int var3, int var4, boolean var5) {
   }

   public static void scrollTrack(DrawContext var0, int var1, int var2, int var3, int var4) {
   }

   public static void scrollThumb(DrawContext var0, int var1, int var2, int var3, int var4) {
   }

   public static void crisp(DrawContext var0, String var1, float var2, float var3, float var4, int var5, boolean var6) {
      if (var1 != null && !var1.isEmpty() && var5 >>> 24 != 0) {
         if (!formatted(var1)) {
            String var7 = Theme.crispFile(var6);
            if (!CrispText.canDisplay(var1, var7)) {
               Matrix3x2fStack var8 = var0.method_51448();
               var8.pushMatrix();
               var8.translate(var2, var3);
               var8.scale(var4, var4);
               var0.method_51433(MinecraftClient.getInstance().textRenderer, var1, 0, 0, var5, false);
               var8.popMatrix();
            } else {
               float var11 = 9.4F * var4 * Theme.crispScale();
               float var9 = var3 + 7.6F * var4;
               CrispText.draw(var0, var1, var7, var2, var9, var11, 0.0F, var5);
            }
         } else {
            float var10 = var2;

            for (ScreenStyle.Run var13 : runs(StringVisitable.plain(var1), var5)) {
               crisp(var0, var13.text(), var10, var3, var4, var13.color(), var6);
               var10 += crispWidth(var13.text(), var4, var6);
            }
         }
      }
   }

   public static float crispWidth(String var0, float var1, boolean var2) {
      if (var0 == null || var0.isEmpty()) {
         return 0.0F;
      } else if (!formatted(var0)) {
         String var6 = Theme.crispFile(var2);
         return !CrispText.canDisplay(var0, var6)
            ? MinecraftClient.getInstance().textRenderer.getWidth(var0) * var1
            : CrispText.width(var0, var6, 9.4F * var1 * Theme.crispScale(), 0.0F);
      } else {
         float var3 = 0.0F;

         for (ScreenStyle.Run var5 : runs(StringVisitable.plain(var0), -1)) {
            var3 += crispWidth(var5.text(), var1, var2);
         }

         return var3;
      }
   }

   public static List<ScreenStyle.Run> runs(StringVisitable var0, int var1) {
      ArrayList var2 = new ArrayList();
      StringBuilder var3 = new StringBuilder();
      int[] var4 = new int[]{var1};
      TextVisitFactory.visitFormatted(var0, Style.EMPTY, (var4x, var5, var6) -> {
         int var7 = var5.getColor() != null ? var1 & 0xFF000000 | var5.getColor().getRgb() & 16777215 : var1;
         if (var7 != var4[0] && var3.length() > 0) {
            var2.add(new ScreenStyle.Run(var3.toString(), var4[0]));
            var3.setLength(0);
         }

         var4[0] = var7;
         var3.appendCodePoint(var6);
         return true;
      });
      if (var3.length() > 0) {
         var2.add(new ScreenStyle.Run(var3.toString(), var4[0]));
      }

      return var2;
   }

   public static boolean formatted(String var0) {
      return var0.indexOf(167) >= 0;
   }

   public record Run(String text, int color) {
   }
}
