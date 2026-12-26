package dusk.cord;

final class BoostPace {
   private long last;
   private boolean pending;

   void cancel() {
      this.pending = false;
   }

   boolean ready(long now, int seconds, boolean checkpoint, boolean detour, double speed, double remaining) {
      if (remaining < 15.0) {
         this.pending = false;
         return false;
      } else {
         if (checkpoint || speed < 0.9 || detour && speed < 1.35) {
            this.pending = true;
         }

         return this.pending && (this.last == 0L || now - this.last >= seconds * 1000000000L);
      }
   }

   void used(long now) {
      this.last = now;
      this.pending = false;
   }
}
