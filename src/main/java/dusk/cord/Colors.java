package dusk.cord;

public final class Colors {
   private Colors() {
   }

   public static int a(int c) {
      return c >>> 24;
   }

   public static int r(int c) {
      return c >> 16 & 0xFF;
   }

   public static int g(int c) {
      return c >> 8 & 0xFF;
   }

   public static int b(int c) {
      return c & 0xFF;
   }

   public static int argb(int a, int r, int g, int b) {
      return clamp255(a) << 24 | clamp255(r) << 16 | clamp255(g) << 8 | clamp255(b);
   }

   public static int withAlpha(int c, int alpha) {
      return clamp255(alpha) << 24 | c & 16777215;
   }

   public static int withAlpha(int c, float alpha) {
      return withAlpha(c, Math.round(alpha * 255.0F));
   }

   public static int lerp(int c1, int c2, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      return argb(
         Math.round(a(c1) + (a(c2) - a(c1)) * t),
         Math.round(r(c1) + (r(c2) - r(c1)) * t),
         Math.round(g(c1) + (g(c2) - g(c1)) * t),
         Math.round(b(c1) + (b(c2) - b(c1)) * t)
      );
   }

   public static int scale(int c, float f) {
      return argb(a(c), Math.round(r(c) * f), Math.round(g(c) * f), Math.round(b(c) * f));
   }

   public static float luma(int c) {
      return (0.2126F * r(c) + 0.7152F * g(c) + 0.0722F * b(c)) / 255.0F;
   }

   public static int hsv(float h, float s, float v) {
      h = (h % 360.0F + 360.0F) % 360.0F;
      float c = v * s;
      float x = c * (1.0F - Math.abs(h / 60.0F % 2.0F - 1.0F));
      float m = v - c;
      float r;
      float g;
      float b;
      if (h < 60.0F) {
         r = c;
         g = x;
         b = 0.0F;
      } else if (h < 120.0F) {
         r = x;
         g = c;
         b = 0.0F;
      } else if (h < 180.0F) {
         r = 0.0F;
         g = c;
         b = x;
      } else if (h < 240.0F) {
         r = 0.0F;
         g = x;
         b = c;
      } else if (h < 300.0F) {
         r = x;
         g = 0.0F;
         b = c;
      } else {
         r = c;
         g = 0.0F;
         b = x;
      }

      return argb(255, Math.round((r + m) * 255.0F), Math.round((g + m) * 255.0F), Math.round((b + m) * 255.0F));
   }

   public static int shiftHue(int c, float degrees) {
      if (degrees == 0.0F) {
         return c;
      } else {
         float rf = r(c) / 255.0F;
         float gf = g(c) / 255.0F;
         float bf = b(c) / 255.0F;
         float max = Math.max(rf, Math.max(gf, bf));
         float min = Math.min(rf, Math.min(gf, bf));
         float d = max - min;
         float h;
         if (d == 0.0F) {
            h = 0.0F;
         } else if (max == rf) {
            h = 60.0F * ((gf - bf) / d % 6.0F);
         } else if (max == gf) {
            h = 60.0F * ((bf - rf) / d + 2.0F);
         } else {
            h = 60.0F * ((rf - gf) / d + 4.0F);
         }

         float s = max == 0.0F ? 0.0F : d / max;
         return withAlpha(hsv(h + degrees, s, max), a(c));
      }
   }

   private static int clamp255(int v) {
      return v < 0 ? 0 : Math.min(255, v);
   }
}
