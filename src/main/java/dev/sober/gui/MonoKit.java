package dev.sober.gui;

import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.KeySetting;
import dev.sober.setting.Setting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_10799;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

final class MonoKit {
   static final String BOLD = "inter-bold.ttf";
   static final String REG = "inter-regular.ttf";
   static final int WHITE = -1;
   static final int T1 = -167772161;
   static final int T2 = -1711276033;
   static final int T3 = 1509949439;
   static final int HAIR = 452984831;
   static final int FILL = 352321535;
   static final int FILL_2 = 620756991;
   private static final float CAP = 0.73F;
   private static final Map<Identifier, Boolean> EXISTS = new HashMap<>();

   private MonoKit() {
   }

   static float w(String var0, String var1, float var2) {
      return CrispText.width(var0, var1, var2, 0.0F);
   }

   static void top(DrawContext var0, String var1, String var2, float var3, float var4, float var5, int var6) {
      CrispText.draw(var0, var1, var2, var3, var4 + var5 * 0.73F, var5, 0.0F, var6);
   }

   static void mid(DrawContext var0, String var1, String var2, float var3, float var4, float var5, int var6) {
      top(var0, var1, var2, var3, var4 - var5 * 0.73F / 2.0F, var5, var6);
   }

   static void midRight(DrawContext var0, String var1, String var2, float var3, float var4, float var5, int var6) {
      mid(var0, var1, var2, var3 - w(var1, var2, var5), var4, var5, var6);
   }

   static void midCenter(DrawContext var0, String var1, String var2, float var3, float var4, float var5, int var6) {
      mid(var0, var1, var2, var3 - w(var1, var2, var5) / 2.0F, var4, var5, var6);
   }

   static String fit(String var0, String var1, float var2, float var3) {
      if (var0 != null && !(var3 <= 4.0F)) {
         if (w(var0, var1, var2) <= var3) {
            return var0;
         } else {
            String var4 = var0;

            while (var4.length() > 1 && w(var4 + "…", var1, var2) > var3) {
               var4 = var4.substring(0, var4.length() - 1);
            }

            return var4.stripTrailing() + "…";
         }
      } else {
         return "";
      }
   }

   static void glass(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      Smooth.shadow(var0, var1, var2, var3, var4, var5, 20, 8, Integer.MIN_VALUE);
      Smooth.frost(var0, var1, var2, var3, var4, var5, 1.0F, var6);
      Smooth.rim(var0, var1, var2, var3, var4, var5, 1.0F);
   }

   static void rect(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var3 > 0 && var4 > 0) {
         Smooth.rect(var0, var1, var2, var3, var4, var5, var6);
      }
   }

   static void hair(DrawContext var0, int var1, int var2, int var3) {
      var0.fill(var1, var2, var1 + var3, var2 + 1, 452984831);
   }

   static void moduleIcon(DrawContext var0, Module var1, int var2, int var3, int var4) {
      Identifier var5 = ModuleIcons.of(var1);
      if (var5 != null) {
         dev.sober.compat.Matriz2D.of(var0).pushMatrix();
         dev.sober.compat.Matriz2D.of(var0).translate(var2, var3);
         dev.sober.compat.Matriz2D.of(var0).scale(var4 / 64.0F, var4 / 64.0F);
         var0.method_25293(class_10799.field_56883, var5, 0, 0, 0.0F, 0.0F, 64, 64, 64, 64, 64, 64, -1);
         dev.sober.compat.Matriz2D.of(var0).popMatrix();
      } else {
         rect(var0, var2, var3, var4, var4, var4 / 4, -14935010);
         Icons.draw(var0, MenuKit.icon(var1), var2 + var4 / 5, var3 + var4 / 5, var4 - var4 * 2 / 5, -1);
      }
   }

   static void phosphor(DrawContext var0, Module var1, String var2, int var3, int var4, int var5, int var6) {
      String var7 = var1.name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
      Identifier var8 = Identifier.of("sober", "textures/modicons2/" + var2 + "/" + var7 + ".png");
      dev.sober.compat.Matriz2D.of(var0).pushMatrix();
      dev.sober.compat.Matriz2D.of(var0).translate(var3, var4);
      dev.sober.compat.Matriz2D.of(var0).scale(var5 / 128.0F, var5 / 128.0F);
      var0.method_25293(class_10799.field_56883, var8, 0, 0, 0.0F, 0.0F, 128, 128, 128, 128, 128, 128, var6);
      dev.sober.compat.Matriz2D.of(var0).popMatrix();
   }

   static void mcIcon(DrawContext var0, String var1, int var2, int var3, int var4) {
      Identifier var5 = Identifier.of("sober", "textures/modicons2/mc_color/" + var1 + ".png");
      dev.sober.compat.Matriz2D.of(var0).pushMatrix();
      dev.sober.compat.Matriz2D.of(var0).translate(var2, var3);
      dev.sober.compat.Matriz2D.of(var0).scale(var4 / 16.0F, var4 / 16.0F);
      var0.method_25293(class_10799.field_56883, var5, 0, 0, 0.0F, 0.0F, 16, 16, 16, 16, 16, 16, -1);
      dev.sober.compat.Matriz2D.of(var0).popMatrix();
   }

   static void iconFile(DrawContext var0, String var1, String var2, int var3, int var4, int var5, int var6) {
      Identifier var7 = Identifier.of("sober", "textures/modicons2/" + var1 + "/" + var2 + ".png");
      if (!EXISTS.computeIfAbsent(var7, var0x -> MinecraftClient.getInstance().getResourceManager().getResource(var0x).isPresent())) {
         var7 = Identifier.of("sober", "textures/modicons2/" + var1 + "/block_esp.png");
      }

      dev.sober.compat.Matriz2D.of(var0).pushMatrix();
      dev.sober.compat.Matriz2D.of(var0).translate(var3, var4);
      dev.sober.compat.Matriz2D.of(var0).scale(var5 / 128.0F, var5 / 128.0F);
      var0.method_25293(class_10799.field_56883, var7, 0, 0, 0.0F, 0.0F, 128, 128, 128, 128, 128, 128, var6);
      dev.sober.compat.Matriz2D.of(var0).popMatrix();
   }

   static String slug(Module var0) {
      return var0.name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
   }

   static void glyph(DrawContext var0, Module var1, int var2, int var3, int var4, int var5) {
      Icons.draw(var0, MenuKit.icon(var1), var2, var3, var4, var5);
   }

   static void toggle(DrawContext var0, int var1, int var2, boolean var3) {
      byte var4 = 22;
      byte var5 = 13;
      rect(var0, var1, var2, var4, var5, var5 / 2, var3 ? -218103809 : 956301311);
      int var6 = var5 - 4;
      int var7 = var3 ? var1 + var4 - var6 - 2 : var1 + 2;
      rect(var0, var7, var2 + 2, var6, var6, var6 / 2, var3 ? -14935010 : -1);
   }

   static void chevronRight(DrawContext var0, float var1, float var2, int var3) {
      Smooth.polyline(
         var0,
         new float[]{var1 - 1.5F, var1 + 1.5F, var1 - 1.5F},
         new float[]{var2 - 3.0F, var2, var2 + 3.0F},
         new float[]{1.2F, 1.2F, 1.2F},
         new int[]{var3, var3, var3},
         3
      );
   }

   static void chevronDown(DrawContext var0, float var1, float var2, int var3) {
      Smooth.polyline(
         var0,
         new float[]{var1 - 3.0F, var1, var1 + 3.0F},
         new float[]{var2 - 1.5F, var2 + 1.5F, var2 - 1.5F},
         new float[]{1.2F, 1.2F, 1.2F},
         new int[]{var3, var3, var3},
         3
      );
   }

   static void chevronLeft(DrawContext var0, float var1, float var2, int var3) {
      Smooth.polyline(
         var0,
         new float[]{var1 + 1.5F, var1 - 1.5F, var1 + 1.5F},
         new float[]{var2 - 3.0F, var2, var2 + 3.0F},
         new float[]{1.3F, 1.3F, 1.3F},
         new int[]{var3, var3, var3},
         3
      );
   }

   static int keyCap(DrawContext var0, String var1, int var2, int var3, float var4) {
      int var5 = Math.max(Math.round(var4) + 6, Math.round(w(var1, "inter-bold.ttf", var4)) + 7);
      int var6 = Math.round(var4) + 5;
      rect(var0, var2, var3 - var6 / 2, var5, var6, 3, 654311423);
      midCenter(var0, var1, "inter-bold.ttf", var2 + var5 / 2.0F, var3, var4, -1711276033);
      return var5;
   }

   static int setting(DrawContext var0, Setting<?> var1, int var2, int var3, int var4, float var5) {
      int var6 = var1 instanceof IntSetting ? 24 : 18;
      float var7 = var3 + 9;
      mid(var0, fit(var1.name, "inter-regular.ttf", var5, var4 * 0.45F), "inter-regular.ttf", var2, var7, var5, -167772161);
      int var8 = var2 + var4;
      if (var1 instanceof BoolSetting var9) {
         toggle(var0, var8 - 22, Math.round(var7) - 6, var9.get());
      } else if (var1 instanceof IntSetting var10) {
         midRight(var0, var10.display(), "inter-regular.ttf", var8, var7, var5, -1711276033);
         float var14 = var10.max == var10.min ? 0.0F : (float)(var10.get() - var10.min) / (var10.max - var10.min);
         int var15 = var3 + 19;
         rect(var0, var2, var15, var4, 2, 1, 788529151);
         rect(var0, var2, var15, Math.max(2, Math.round(var4 * var14)), 2, 1, -419430401);
         int var16 = var2 + Math.round(var4 * var14);
         rect(var0, var16 - 4, var15 - 3, 8, 8, 4, -1);
      } else if (var1 instanceof EnumSetting var11) {
         String var17 = var11.display();
         int var19 = Math.round(w(var17, "inter-regular.ttf", var5)) + 24;
         rect(var0, var8 - var19, Math.round(var7) - 7, var19, 14, 7, 620756991);
         mid(var0, var17, "inter-regular.ttf", var8 - var19 + 8, var7, var5, -167772161);
         chevronDown(var0, var8 - 8, var7, -1711276033);
      } else if (var1 instanceof ColorSetting var12) {
         rect(var0, var8 - 12, Math.round(var7) - 6, 12, 12, 6, var12.get().packed() | 0xFF000000);
         Smooth.outline(var0, var8 - 12, Math.round(var7) - 6, 12, 12, 6, 1308622847);
      } else if (var1 instanceof KeySetting var13) {
         String var18 = var13.display();
         keyCap(var0, var18, var8 - Math.max(Math.round(var5) + 6, Math.round(w(var18, "inter-bold.ttf", var5)) + 7), Math.round(var7), var5);
      } else {
         midRight(
            var0,
            fit(var1.display().isEmpty() ? "—" : var1.display(), "inter-regular.ttf", var5, var4 * 0.45F),
            "inter-regular.ttf",
            var8,
            var7,
            var5,
            -1711276033
         );
      }

      return var6;
   }

   static List<Setting<?>> visible(Module var0) {
      ArrayList var1 = new ArrayList();

      for (Setting var3 : var0.getSettings()) {
         if (var3.isVisible()) {
            var1.add(var3);
         }
      }

      return var1;
   }

   static String bind(Module var0) {
      return var0.getKey() < 0 ? "" : MenuKit.keyName(var0.getKey()).toUpperCase(Locale.ROOT);
   }
}
