package dusk.cord;

import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class ClearView extends Module implements ClientModInitializer {
   static ClearView instance;
   Path file;
   boolean ready;
   final BoolSetting rain = this.choice("Rain", "Hide rain and rain splashes, including Atmosphere rain.", true);
   final BoolSetting water = this.choice("Water", "Remove underwater haze, tint and screen overlay.", true);
   final BoolSetting lava = this.choice("Lava", "Clear the view while submerged in lava.", true);
   final BoolSetting flames = this.choice("Fire overlay", "Hide first-person flames while burning outside lava.", true);

   private BoolSetting choice(String var1, String var2, boolean var3) {
      BoolSetting var4 = new BoolSetting(var1, var2, var3);
      this.add(var4);
      var4.onChanged(var1x -> this.save());
      return var4;
   }

   public ClearView() {
      super("Clear View", "Choose which weather and fluid effects to clear.", Category.VISUALS);
   }

   public void onInitializeClient() {
      instance = this;
      SoberClient.MODULES.add(this);
      Path var1 = FabricLoader.getInstance().getConfigDir();
      Path var2 = var1.resolve("sober-clear-view.txt");
      this.file = var1.resolve("sober-clear-view.properties");
      Properties var3 = new Properties();

      try {
         if (Files.exists(this.file)) {
            try (InputStream var4 = Files.newInputStream(this.file)) {
               var3.load(var4);
            }
         } else if (Files.isRegularFile(var2)) {
            var3.setProperty("enabled", Files.readString(var2).strip());
         }

         for (BoolSetting var7 : new BoolSetting[]{this.rain, this.water, this.lava, this.flames}) {
            var7.set(Boolean.parseBoolean(var3.getProperty(var7.name, "true")));
         }

         this.setEnabledSilently(Boolean.parseBoolean(var3.getProperty("enabled")));
      } catch (Exception var10) {
         System.err.println(var10);
      }

      this.ready = true;
   }

   public static boolean on() {
      return instance != null && instance.isActive() && instance.water.get();
   }

   public static boolean rain() {
      return instance != null && instance.isActive() && instance.rain.get();
   }

   public static boolean lava() {
      return instance != null && instance.isActive() && instance.lava.get();
   }

   public static boolean flames() {
      return instance != null && instance.isActive() && instance.flames.get();
   }

   public static boolean weather(boolean var0, Object var1) {
      return var0 && (!rain() || !"Rain".equals(String.valueOf(var1)));
   }

   void save() {
      if (this.ready) {
         Properties var1 = new Properties();
         var1.setProperty("enabled", String.valueOf(this.isActive()));

         for (BoolSetting var5 : new BoolSetting[]{this.rain, this.water, this.lava, this.flames}) {
            var1.setProperty(var5.name, var5.get() + "");
         }

         try (OutputStream var9 = Files.newOutputStream(this.file)) {
            var1.store(var9, "Clear View");
         } catch (Exception var8) {
            System.err.println(var8);
         }
      }
   }

   @Override
   public void onEnable() {
      this.save();
   }

   @Override
   public void onDisable() {
      this.save();
   }
}
