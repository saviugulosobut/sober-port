package dev.sober.gui;

public final class Drift {
   public static int cols(int var0) {
      return var0 >= 300 ? 2 : 1;
   }

   public static int rows(int var0, int var1) {
      int var2 = cols(var1);
      return (var0 + var2 - 1) / var2;
   }

   public static int row(int var0, int var1) {
      return var0 / cols(var1);
   }

   public static int left(int var0, int var1, int var2) {
      return var0 + var1 % cols(var2) * (var2 / cols(var2));
   }

   public static int width(int var0) {
      return var0 / cols(var0);
   }

   public static boolean hover(boolean var0, int var1, int var2, int var3, int var4) {
      return var0 && var1 >= left(var3, var2, var4) && var1 < left(var3, var2, var4) + width(var4);
   }

   public static float drift(float var0, double var1, int var3, int var4) {
      return var0 + (float)(var3 * (var4 == 0 ? 0.012 * Math.sin(var1 * 0.61) : 0.015 * Math.sin(var1 * 0.94) + 0.003 * Math.sin(var1 * 1.88)));
   }

   public static int mono(int var0) {
      int var1 = ((var0 >> 16 & 0xFF) * 3 + (var0 >> 8 & 0xFF) * 6 + (var0 & 0xFF)) / 10;
      return var0 & 0xFF000000 | var1 * 65793;
   }
}
