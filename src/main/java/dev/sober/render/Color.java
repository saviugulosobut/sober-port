package dev.sober.render;

public record Color(int r, int g, int b, int a) {
   public static final Color WHITE = new Color(255, 255, 255, 255);

   public Color withAlpha(int var1) {
      return new Color(this.r, this.g, this.b, Math.max(0, Math.min(255, var1)));
   }

   public Color scaleAlpha(double var1) {
      return this.withAlpha((int)(this.a * Math.max(0.0, Math.min(1.0, var1))));
   }

   public Color lerp(Color var1, double var2) {
      return new Color(
         (int)(this.r + (var1.r - this.r) * var2),
         (int)(this.g + (var1.g - this.g) * var2),
         (int)(this.b + (var1.b - this.b) * var2),
         (int)(this.a + (var1.a - this.a) * var2)
      );
   }

   public int packed() {
      return (this.a & 0xFF) << 24 | (this.r & 0xFF) << 16 | (this.g & 0xFF) << 8 | this.b & 0xFF;
   }

   public static Color fromPacked(int var0) {
      return new Color(var0 >> 16 & 0xFF, var0 >> 8 & 0xFF, var0 & 0xFF, var0 >>> 24);
   }

   public Color scaleRgb(double var1) {
      return new Color(clamp(this.r * var1), clamp(this.g * var1), clamp(this.b * var1), this.a);
   }

   public float[] toHsv() {
      float var1 = this.r / 255.0F;
      float var2 = this.g / 255.0F;
      float var3 = this.b / 255.0F;
      float var4 = Math.max(var1, Math.max(var2, var3));
      float var5 = Math.min(var1, Math.min(var2, var3));
      float var6 = var4 - var5;
      float var7;
      if (var6 == 0.0F) {
         var7 = 0.0F;
      } else if (var4 == var1) {
         var7 = (var2 - var3) / var6 % 6.0F;
      } else if (var4 == var2) {
         var7 = (var3 - var1) / var6 + 2.0F;
      } else {
         var7 = (var1 - var2) / var6 + 4.0F;
      }

      var7 /= 6.0F;
      if (var7 < 0.0F) {
         var7++;
      }

      float var8 = var4 == 0.0F ? 0.0F : var6 / var4;
      return new float[]{var7, var8, var4};
   }

   public static Color fromHsv(float var0, float var1, float var2, int var3) {
      float var4 = (var0 - (float)Math.floor(var0)) * 6.0F;
      float var5 = Math.max(0.0F, Math.min(1.0F, var1));
      float var6 = Math.max(0.0F, Math.min(1.0F, var2));
      int var7 = (int)Math.floor(var4);
      float var8 = var4 - var7;
      float var9 = var6 * (1.0F - var5);
      float var10 = var6 * (1.0F - var5 * var8);
      float var11 = var6 * (1.0F - var5 * (1.0F - var8));
      float var12;
      float var13;
      float var14;
      switch (var7 % 6) {
         case 0:
            var12 = var6;
            var13 = var11;
            var14 = var9;
            break;
         case 1:
            var12 = var10;
            var13 = var6;
            var14 = var9;
            break;
         case 2:
            var12 = var9;
            var13 = var6;
            var14 = var11;
            break;
         case 3:
            var12 = var9;
            var13 = var10;
            var14 = var6;
            break;
         case 4:
            var12 = var11;
            var13 = var9;
            var14 = var6;
            break;
         default:
            var12 = var6;
            var13 = var9;
            var14 = var10;
      }

      return new Color(Math.round(var12 * 255.0F), Math.round(var13 * 255.0F), Math.round(var14 * 255.0F), var3);
   }

   public static Color rainbow(double var0, double var2, float var4, float var5, int var6) {
      double var7 = System.currentTimeMillis() / 1000.0 * var2 + var0;
      return fromHsv((float)(var7 - Math.floor(var7)), var4, var5, var6);
   }

   private static int clamp(double var0) {
      return (int)Math.max(0.0, Math.min(255.0, var0));
   }
}
