package dev.sober.gui;

import dev.sober.SoberClient;

public final class UiTheme {
   private UiTheme() {
   }

   public static UiTheme.Preset preset() {
      MenuOptions var0 = SoberClient.MODULES == null ? null : SoberClient.MODULES.get(MenuOptions.class);
      return var0 == null ? UiTheme.Preset.Frost : var0.theme.get();
   }

   public static int accent() {
      return LivePalette.rgb();
   }

   public static int tint() {
      UiTheme.Preset var0 = preset();
      return var0 == UiTheme.Preset.Custom ? mixRgb(accent(), 0, 0.25F) : var0.tint;
   }

   public static int deep() {
      UiTheme.Preset var0 = preset();
      return var0 == UiTheme.Preset.Custom ? mixRgb(accent(), 0, 0.88F) : var0.deep;
   }

   public static int text() {
      return preset().text;
   }

   public static boolean colored() {
      return preset().colored;
   }

   public static int argb(int var0, float var1) {
      int var2 = Math.round(Math.max(0.0F, Math.min(1.0F, var1)) * 255.0F);
      return var2 << 24 | var0 & 16777215;
   }

   public static int mixRgb(int var0, int var1, float var2) {
      var2 = Math.max(0.0F, Math.min(1.0F, var2));
      int var3 = Math.round((var0 >> 16 & 0xFF) + ((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * var2);
      int var4 = Math.round((var0 >> 8 & 0xFF) + ((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * var2);
      int var5 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      return var3 << 16 | var4 << 8 | var5;
   }

   public static enum Preset {
      Frost("Frost", 15922431, 16777215, 790036, 16119807, false),
      Sakura("Sakura", 16757721, 15240128, 2756126, 16774394, true),
      Lilac("Lilac", 13219327, 10322674, 1511212, 16249855, true),
      Midnight("Midnight", 9417983, 4482776, 461854, 15791615, true),
      Mint("Mint", 10483154, 4179866, 399892, 15794169, true),
      Ember("Ember", 16757642, 15231034, 2099716, 16774896, true),
      Noir("Noir", 16777215, 2894896, 0, 16777215, true),
      Custom("Custom", 16777215, 16777215, 790036, 16777215, true);

      public final String title;
      public final int accent;
      public final int tint;
      public final int deep;
      public final int text;
      public final boolean colored;

      private Preset(String var3, int var4, int var5, int var6, int var7, boolean var8) {
         this.title = var3;
         this.accent = var4;
         this.tint = var5;
         this.deep = var6;
         this.text = var7;
         this.colored = var8;
      }

      @Override
      public String toString() {
         return this.title;
      }
   }
}
