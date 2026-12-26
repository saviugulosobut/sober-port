package dusk;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.setting.IntSetting;
import java.util.Properties;

public final class Fullbright extends Module {
   public static final Fullbright instance = new Fullbright();
   final IntSetting strength = new IntSetting("Brightness", "Minimum light level in dark areas.", 100, 0, 100);
   private boolean restoring;

   private Fullbright() {
      super("Fullbright", "Brighten dark areas without changing video settings.", Category.VISUALS);
      this.strength.onChanged(var1 -> {
         if (!this.restoring) {
            Dusk.save();
         }
      });
      this.add(this.strength);
   }

   static void load(Properties var0) {
      Fullbright var1 = instance;
      var1.restoring = true;

      try {
         var1.setEnabledSilently(Boolean.parseBoolean(var0.getProperty("fullbright.enabled", "false")));
         var1.strength.set(Integer.parseInt(var0.getProperty("fullbright.strength", "100")));
      } catch (NumberFormatException var6) {
      } finally {
         var1.restoring = false;
      }
   }

   static void save(Properties var0) {
      var0.setProperty("fullbright.enabled", instance.isActive() + "");
      var0.setProperty("fullbright.strength", instance.strength.get() + "");
   }

   public static void register(ModuleManager var0) {
      var0.add(instance);
   }

   public static float lift(float var0) {
      return instance.isActive() ? Math.max(var0, instance.strength.get().intValue() / 100.0F) : var0;
   }

   @Override
   public void onEnable() {
      Dusk.save();
   }

   @Override
   public void onDisable() {
      Dusk.save();
   }

   @Override
   public boolean bindable() {
      return false;
   }
}
