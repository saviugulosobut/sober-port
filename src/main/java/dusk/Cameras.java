package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.modules.Freecam;
import dev.sober.modules.Freelook;
import dev.sober.setting.Setting;
import java.util.Properties;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

public final class Cameras {
   static final Freelook look = new Freelook();
   static final Freecam fly = new Freecam();
   static final Module[] both = new Module[]{look, fly};
   static boolean loading;
   static final int[] previous = new int[]{-1, -1};
   static final boolean[] down = new boolean[2];

   public static Module lookup(ModuleManager var0, Class<?> var1) {
      return (Module)(var1 == Freecam.class ? fly : look);
   }

   public static void exclusive(Module var0) {
      if (var0 == fly) {
         look.onGameLeft();
      } else if (fly.isActive()) {
         fly.onGameLeft();
      }
   }

   static void register(ModuleManager var0) {
      for (Module var4 : both) {
         var0.add(var4);
      }
   }

   static void load(Properties var0) {
      loading = true;

      try {
         for (Module var4 : both) {
            String var5 = "camera." + var4.name + ".";

            try {
               var4.setKey(Integer.parseInt(var0.getProperty(var5 + "key", "-1")));
            } catch (NumberFormatException var15) {
            }

            for (Setting var7 : var4.getSettings()) {
               String var8 = var0.getProperty(var5 + var7.name);
               if (var8 != null) {
                  try {
                     var7.load(JsonParser.parseString(var8));
                  } catch (RuntimeException var14) {
                  }
               }
            }
         }
      } finally {
         loading = false;
      }
   }

   static void save(Properties var0) {
      for (Module var4 : both) {
         String var5 = "camera." + var4.name + ".";
         var0.setProperty(var5 + "key", var4.getKey() + "");

         for (Setting var7 : var4.getSettings()) {
            var0.setProperty(var5 + var7.name, var7.save().toString());
         }
      }
   }

   public static void tick(MinecraftClient var0) {
      boolean var1 = false;
      if (var0.player != null && var0.world != null) {
         for (int var2 = 0; var2 < 2; var2++) {
            Module var3 = both[var2];
            int var4 = var3.getKey();
            boolean var5 = var4 >= 32 && var4 <= 348 && InputUtil.isKeyPressed(var0.getWindow().getHandle(), var4);
            if (previous[var2] != var4) {
               previous[var2] = var4;
               var1 = true;
            } else if (var5 && !down[var2] && var0.currentScreen == null && var0.isWindowFocused()) {
               var3.toggle();
            }

            down[var2] = var5;
         }

         if (var1) {
            Dusk.save();
         }
      } else {
         if (fly.isActive()) {
            fly.onGameLeft();
         }

         if (look.isActive() || look.exiting()) {
            look.onGameLeft();
         }
      }
   }

   static {
      for (Module var3 : both) {
         for (Setting var5 : var3.getSettings()) {
            var5.onChanged(var0 -> {
               if (!loading) {
                  Dusk.save();
               }
            });
         }
      }
   }
}
