package dev.sober.util;

import dev.sober.gui.Notifications;

public final class Chat {
   private Chat() {
   }

   public static void info(String var0, String var1) {
      Notifications.push(var0, var1, Notifications.Type.INFO);
   }

   public static void success(String var0, String var1) {
      Notifications.push(var0, var1, Notifications.Type.SUCCESS);
   }

   public static void warning(String var0, String var1) {
      Notifications.push(var0, var1, Notifications.Type.WARNING);
   }

   public static void error(String var0, String var1) {
      Notifications.push(var0, var1, Notifications.Type.ERROR);
   }
}
