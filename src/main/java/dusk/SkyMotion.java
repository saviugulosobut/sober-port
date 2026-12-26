package dusk;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.IntSetting;
import java.util.Properties;

public final class SkyMotion {
   static boolean clouds = false;
   static int brightness = 100;
   static boolean enabled = true;
   static boolean meteors = true;
   static int speed = 100;
   static long prev;
   static double time;

   public static boolean hideClouds() {
      return !clouds && Dusk.mode(1) >= 0;
   }

   static float light() {
      return brightness * 0.01F;
   }

   public static int tint(int var0) {
      if (brightness == 100) {
         return var0;
      } else {
         int var1 = var0 & 0xFF000000;

         for (byte var2 = 0; var2 < 24; var2 += 8) {
            var1 |= Math.min(255, Math.round((var0 >>> var2 & 0xFF) * light())) << var2;
         }

         return var1;
      }
   }

   static BoolSetting cloudOption() {
      BoolSetting var0 = new BoolSetting("Minecraft Clouds", "Off hides only blocky clouds. On follows Minecraft video settings.", clouds);
      var0.onChanged(var0x -> {
         clouds = var0x;
         Dusk.save();
      });
      return var0;
   }

   static IntSetting brightnessOption() {
      IntSetting var0 = new IntSetting("Brightness", "Sky brightness in percent. 100 restores the original colors.", brightness, 0, 200);
      var0.onChanged(var0x -> {
         brightness = var0x;
         Dusk.save();
      });
      return var0;
   }

   static void load(Properties var0) {
      clouds = Boolean.parseBoolean(var0.getProperty("sky.minecraftClouds", "false"));

      try {
         brightness = Math.max(0, Math.min(200, Integer.parseInt(var0.getProperty("sky.brightness", "100"))));
      } catch (NumberFormatException var3) {
         brightness = 100;
      }

      enabled = Boolean.parseBoolean(var0.getProperty("sky.animations", "true"));
      meteors = Boolean.parseBoolean(var0.getProperty("sky.meteors", "true"));

      try {
         speed = Math.max(0, Math.min(300, Integer.parseInt(var0.getProperty("sky.speed", "100"))));
      } catch (NumberFormatException var2) {
         speed = 100;
      }
   }

   static void save(Properties var0) {
      var0.setProperty("sky.minecraftClouds", clouds + "");
      var0.setProperty("sky.brightness", brightness + "");
      var0.setProperty("sky.animations", enabled + "");
      var0.setProperty("sky.speed", speed + "");
      var0.setProperty("sky.meteors", meteors + "");
   }

   static BoolSetting animations() {
      BoolSetting var0 = new BoolSetting("Animations", "Animate the ten panoramic skies. Turn off to freeze the scene.", enabled);
      var0.onChanged(var0x -> {
         enabled = var0x;
         Dusk.save();
      });
      return var0;
   }

   static BoolSetting stars() {
      BoolSetting var0 = new BoolSetting("Shooting Stars", "Meteor trails in the night skies.", meteors);
      var0.onChanged(var0x -> {
         meteors = var0x;
         Dusk.save();
      });
      return var0;
   }

   static IntSetting rate() {
      IntSetting var0 = new IntSetting("Speed", "Animation speed in percent. 100 is normal, 0 pauses motion.", speed, 0, 300);
      var0.onChanged(var0x -> {
         speed = var0x;
         Dusk.save();
      });
      return var0;
   }

   static double tick(long var0) {
      long var2 = var0 - prev;
      if (prev != 0L && enabled && var2 > 0L && var2 < 1000000000L) {
         time = time + var2 * 1.0E-11 * speed;
      }

      prev = var0;
      return time;
   }
}
