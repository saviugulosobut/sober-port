package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.render.Color;
import java.util.Locale;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextVisitFactory;

public final class Theme {
   private static final Color[] GALAXY = new Color[]{
      new Color(120, 60, 255, 255), new Color(60, 140, 255, 255), new Color(220, 80, 220, 255), new Color(90, 40, 200, 255)
   };
   private static final int DEFAULT_PANEL = 1777187;
   private static final int DEFAULT_OPACITY = 88;
   private static MenuOptions gui;

   private Theme() {
   }

   private static MenuOptions gui() {
      if (gui == null) {
         gui = SoberClient.MODULES.get(MenuOptions.class);
      }

      return gui;
   }

   public static int accent() {
      return accent(0.0);
   }

   public static int accent(double var0) {
      MenuOptions var2 = gui();
      double var3 = var2.accentSpeed.get().intValue() * 0.04;

      return neon(switch ((MenuOptions.AccentMode)var2.accentMode.get()) {
         case Static -> 0xFF000000 | var2.accent.get().packed();
         case Rainbow -> Color.rainbow(var0, var3, 0.7F, 1.0F, 255).packed();
         case Galaxy -> galaxy(System.currentTimeMillis() / 1000.0 * var3 + var0).packed();
      });
   }

   public static int neon(int var0) {
      float var1 = (var0 >> 16 & 0xFF) / 255.0F;
      float var2 = (var0 >> 8 & 0xFF) / 255.0F;
      float var3 = (var0 & 0xFF) / 255.0F;
      float var4 = Math.max(var1, Math.max(var2, var3));
      float var5 = Math.min(var1, Math.min(var2, var3));
      if (!(var4 <= 0.001F) && !(var4 - var5 <= 0.001F)) {
         float var6 = (var4 - var5) / var4;
         if (var6 < 0.12F) {
            return var0;
         } else {
            float var7 = Math.max(var4, 0.97F);
            float var8 = Math.min(var6, Math.max(0.3F, Math.min(0.62F, var6 * 0.62F + 0.08F)));
            int var9 = Math.round(var7 * (1.0F - var8 * (1.0F - (var1 - var5) / (var4 - var5))) * 255.0F);
            int var10 = Math.round(var7 * (1.0F - var8 * (1.0F - (var2 - var5) / (var4 - var5))) * 255.0F);
            int var11 = Math.round(var7 * (1.0F - var8 * (1.0F - (var3 - var5) / (var4 - var5))) * 255.0F);
            return var0 & 0xFF000000 | var9 << 16 | var10 << 8 | var11;
         }
      } else {
         return var0;
      }
   }

   public static Color galaxy(double var0) {
      double var2 = (var0 % 1.0 + 1.0) % 1.0 * GALAXY.length;
      int var4 = (int)Math.floor(var2);
      double var5 = var2 - var4;
      var5 = var5 * var5 * (3.0 - 2.0 * var5);
      return GALAXY[var4 % GALAXY.length].lerp(GALAXY[(var4 + 1) % GALAXY.length], var5);
   }

   public static int panel() {
      MenuOptions var0 = gui();
      int var1 = Math.round(var0.panelOpacity.get().intValue() / 100.0F * 255.0F);
      return var1 << 24 | var0.panelColor.get().packed() & 16777215;
   }

   public static boolean liquidGlass() {
      MenuOptions var0 = gui();
      return var0 != null && var0.format.get() == MenuOptions.Format.LiquidGlass;
   }

   public static boolean shimmer() {
      MenuOptions var0 = gui();
      return var0 != null && var0.format.get() == MenuOptions.Format.LiquidGlass && var0.shimmer.get();
   }

   public static int glassTint() {
      MenuOptions var0 = gui();
      float var1 = var0 == null ? 0.0F : var0.glassTint.get().intValue() / 100.0F * 0.6F;
      return mix(724241, accent(), var1);
   }

   public static int glassRim() {
      MenuOptions var0 = gui();
      float var1 = var0 == null ? 0.0F : Math.min(1.0F, var0.glassTint.get().intValue() / 100.0F + 0.15F) * 0.5F;
      return mix(16777215, accent(), var1);
   }

   private static int mix(int var0, int var1, float var2) {
      int var3 = Math.round((var0 >> 16 & 0xFF) + ((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * var2);
      int var4 = Math.round((var0 >> 8 & 0xFF) + ((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * var2);
      int var5 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      return var3 << 16 | var4 << 8 | var5;
   }

   public static int panelSolid(int var0) {
      return (var0 & 0xFF) << 24 | gui().panelColor.get().packed() & 16777215;
   }

   public static int text() {
      return 0xFF000000 | gui().textColor.get().packed();
   }

   public static int fill(int var0) {
      int var1 = var0 >>> 24;
      int var2 = gui().panelOpacity.get();
      int var3 = var2 <= 88 ? Math.round(var1 * var2 / 88.0F) : Math.round(var1 + (255 - var1) * (var2 - 88) / 12.0F);
      return Math.max(0, Math.min(255, var3)) << 24 | tint(var0) & 16777215;
   }

   public static int opacity(int var0) {
      MenuOptions var1 = gui();
      if (var1 == null) {
         return var0;
      } else {
         int var2 = var0 >>> 24;
         int var3 = var1.panelOpacity.get();
         int var4 = var3 <= 88 ? Math.round(var2 * var3 / 88.0F) : Math.round(var2 + (255 - var2) * (var3 - 88) / 12.0F);
         return Math.max(0, Math.min(255, var4)) << 24 | var0 & 16777215;
      }
   }

   public static int tint(int var0) {
      int var1 = gui().panelColor.get().packed();
      int var2 = shift(var0 >> 16, var1 >> 16, 27);
      int var3 = shift(var0 >> 8, var1 >> 8, 6942);
      int var4 = shift(var0, var1, 1777187);
      return var0 & 0xFF000000 | var2 << 16 | var3 << 8 | var4;
   }

   private static int shift(int var0, int var1, int var2) {
      return Math.max(0, Math.min(255, (var0 & 0xFF) + (var1 & 0xFF) - (var2 & 0xFF)));
   }

   public static int textTint(int var0) {
      int var1 = gui().textColor.get().packed();
      int var2 = (var0 >> 16 & 0xFF) * (var1 >> 16 & 0xFF) / 255;
      int var3 = (var0 >> 8 & 0xFF) * (var1 >> 8 & 0xFF) / 255;
      int var4 = (var0 & 0xFF) * (var1 & 0xFF) / 255;
      return var0 & 0xFF000000 | var2 << 16 | var3 << 8 | var4;
   }

   public static float animationSpeed() {
      return gui().animationSpeed.get().intValue() / 100.0F;
   }

   private static Style styleFor(Fonts.Family var0, Fonts.Weight var1) {
      return switch (var0) {
         case Minecraft -> var1.ordinal() >= Fonts.Weight.Bold.ordinal()
            ? Style.EMPTY.withFont(Fonts.VANILLA).withBold(true)
            : Style.EMPTY.withFont(Fonts.VANILLA);
         case Unifont -> Style.EMPTY.withFont(Fonts.UNIFONT);
         default -> Style.EMPTY.withFont(var0.font(var1));
      };
   }

   public static Style style() {
      gui().font.get();
      return styleFor(Fonts.Family.Xuong, gui().fontWeight.get());
   }

   public static net.minecraft.util.Identifier gameFont(net.minecraft.util.Identifier var0) {
      if (var0 != net.minecraft.text.Style.DEFAULT_FONT_ID && !net.minecraft.text.Style.DEFAULT_FONT_ID.equals(var0)) {
         return var0;
      } else {
         MenuOptions var1 = gui();
         if (var1 == null) {
            return var0;
         } else {
            Fonts.Family var2 = var1.gameFont.get();
            if (var2 == Fonts.Family.Minecraft) {
               return var0;
            } else {
               return var2 == Fonts.Family.Unifont ? Fonts.UNIFONT : var2.font(var1.gameWeight.get());
            }
         }
      }
   }

   private static Fonts.Family cleanFamily() {
      MenuOptions var0 = gui();
      Fonts.Family var10000;
      if (var0 == null) {
         var10000 = Fonts.Family.Ubuntu;
      } else {
         var0.font.get();
         var10000 = Fonts.Family.Xuong;
      }

      Fonts.Family var1 = var10000;
      return var1.custom() ? var1 : Fonts.Family.Ubuntu;
   }

   public static Style crispStyle() {
      return Style.EMPTY.withFont(cleanFamily().large(Fonts.Weight.Medium));
   }

   public static java.util.function.BiFunction<String, Integer, net.minecraft.text.OrderedText> fieldFormatter() {
      return (var0, var1) -> var1x -> TextVisitFactory.visitFormatted(var0, crispStyle(), var1x);
   }

   public static String crispFile(boolean var0) {
      MenuOptions var1 = gui();
      Fonts.Weight var2 = var1 == null ? Fonts.Weight.Medium : var1.fontWeight.get();
      return cleanFamily().file(var0 ? var2.heavier() : var2);
   }

   public static float crispScale() {
      return cleanFamily().scale();
   }

   public static boolean menuCrisp() {
      MenuOptions var0 = gui();
      if (var0 != null) {
         var0.font.get();
         if (Fonts.Family.Xuong.custom()) {
            return true;
         }
      }

      return false;
   }

   public static Text text(String var0) {
      return Text.literal(var0).setStyle(style());
   }

   public static boolean smoothFont(String var0) {
      MenuOptions var1 = gui();
      if (var1 != null) {
         var1.font.get();
         if (Fonts.Family.Xuong != Fonts.Family.Xuong) {
            return false;
         }
      }

      return SdfText.supports(var0);
   }

   public static Text bold(String var0) {
      gui().font.get();
      Fonts.Family var1 = Fonts.Family.Xuong;
      return Text.literal(var0).setStyle(styleFor(var1, var1 == Fonts.Family.Minecraft ? Fonts.Weight.Bold : gui().fontWeight.get().heavier()));
   }

   public static Text large(String var0) {
      gui().font.get();
      Fonts.Family var1 = Fonts.Family.Xuong;
      return (Text)(!var1.custom() ? bold(var0) : Text.literal(var0).setStyle(Style.EMPTY.withFont(var1.large(gui().fontWeight.get().heavier()))));
   }

   public static String label(String var0) {
      return gui().uppercase.get() ? var0.toUpperCase(Locale.ROOT) : var0;
   }
}
