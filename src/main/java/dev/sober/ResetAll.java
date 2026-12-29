package dev.sober;

import com.google.gson.JsonObject;

/** Volta todos os modulos ao padrao (os 5 slots salvos ficam). */
public final class ResetAll {
   private static JsonObject defaults;

   private ResetAll() {
   }

   static void capture() {
      defaults = SoberClient.CONFIG.toJson();
   }

   public static void run() {
      if (defaults != null) {
         SoberClient.CONFIG.resetTo(defaults);
         SoberClient.CONFIG.save();
      }
   }
}
