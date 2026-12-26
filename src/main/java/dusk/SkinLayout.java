package dusk;

public final class SkinLayout {
   public static float trim(String var0, float var1, float var2, int var3) {
      return "Custom Skins".equals(var0) && !(var1 <= 0.0F) ? Math.min(Math.max(0.0F, var1 - 36.0F), Math.max(0.0F, var2 - var3 + 2.0F)) : 0.0F;
   }
}
