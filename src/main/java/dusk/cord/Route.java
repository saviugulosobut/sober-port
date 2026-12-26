package dusk.cord;

final class Route {
   static final double STEP = 25.0;

   static double first(double progress) {
      return 25.0 * (Math.floor(Math.max(0.0, progress) / 25.0) + 1.0);
   }

   static double fade(double distance) {
      double t = Math.clamp((distance - 1.0) / 6.0, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   static boolean touches(double x, double y, double z, double dx, double dy, double dz, double height) {
      double lo = 0.0;
      double hi = 1.0;
      if (Math.abs(dy) < 1.0E-9) {
         if (y < -1.0 || y > height + 0.5) {
            return false;
         }
      } else {
         double a = (-1.0 - y) / dy;
         double b = (height + 0.5 - y) / dy;
         lo = Math.max(lo, Math.min(a, b));
         hi = Math.min(hi, Math.max(a, b));
         if (lo > hi) {
            return false;
         }
      }

      double len = dx * dx + dz * dz;
      double t = len < 1.0E-12 ? lo : Math.clamp(-(x * dx + z * dz) / len, lo, hi);
      x += dx * t;
      z += dz * t;
      return x * x + z * z <= 1.0;
   }

   static final class Checkpoints {
      private int passed;

      void reset() {
         this.passed = 0;
      }

      boolean cross(double progress, double length, int every) {
         int end = (int)Math.ceil((length - 3.0) / 25.0) - 1;
         int index = Math.min(end, (int)Math.floor(progress / 25.0));
         if (index <= this.passed) {
            return false;
         } else {
            boolean due = every > 0 && index / every > this.passed / every;
            this.passed = index;
            return due;
         }
      }
   }
}
