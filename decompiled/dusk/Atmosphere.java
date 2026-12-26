package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.module.Presets;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.cord.ClearView;
import java.util.Properties;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Atmosphere extends Module implements Presets {
   public static final Logger LOGGER = LoggerFactory.getLogger("Sober Atmosphere");
   public final Atmosphere.Choice mode = new Atmosphere.Choice(new EnumSetting<>("Precipitation", "Select a preset.", Atmosphere.Type.Rain));
   public final Atmosphere.Amount intensity;
   public final Atmosphere.Amount wind;
   public final Atmosphere.Amount size;
   public final Atmosphere.Amount range;
   public final Atmosphere.Amount coverage;
   public final Atmosphere.Amount lightning;
   public final Atmosphere.Amount volume;
   public final Wave.Option ground;
   public final Wave.Option reflections;
   public final Wave.Option storm;
   public final Wave.Option sound;
   static boolean loading;
   public static final Atmosphere WEATHER = new Atmosphere();

   public static Identifier id(String var0) {
      return Identifier.of("soberair", var0);
   }

   private Atmosphere.Amount pct(String var1, String var2, int var3, int var4, int var5) {
      return new Atmosphere.Amount((IntSetting)this.<Integer>add(new IntSetting(var1 + " (%)", var2, var3, var4, var5)), 0.01);
   }

   private Wave.Option flag(String var1, String var2, boolean var3) {
      return new Wave.Option((BoolSetting)this.<Boolean>add(new BoolSetting(var1, var2, var3)));
   }

   private Atmosphere() {
      super("Atmosphere", "Local rain or snowfall with wind and ground effects.", Category.VISUALS);
      this.add(this.mode.setting.visible(() -> false));
      this.group("Precipitation");
      this.intensity = this.pct("Intensity", "How much rain or snow falls.", 100, 10, 200);
      this.wind = this.pct("Wind", "Strength of passing gusts.", 45, 0, 200);
      this.size = this.pct("Particle size", "Size of drops and snowflakes.", 100, 50, 200);
      this.range = new Atmosphere.Amount((IntSetting)this.<Integer>add(new IntSetting("Range", "Distance in blocks.", 24, 8, 40)), 1.0);
      this.group("Surfaces");
      this.ground = this.flag("Ground effects", "Wet surfaces or snow cover.", true);
      this.coverage = this.pct("Coverage", "How much of the exposed ground is covered.", 85, 0, 100);
      this.coverage.setting.visible(this.ground::enabled);
      this.reflections = this.flag("Reflections", "Reflect scenery in the rain.", true);
      this.reflections.s().visible(() -> this.ground.enabled() && this.mode.is("Rain"));
      this.group("Storm");
      this.storm = this.flag("Thunderstorm", "Add lightning and distant thunder during rain.", false);
      this.storm.s().visible(() -> this.mode.is("Rain"));
      this.lightning = this.pct("Lightning", "Flash brightness. Set to zero to disable.", 65, 0, 100);
      this.lightning.setting.visible(() -> this.mode.is("Rain") && this.storm.enabled());
      this.group("Sound");
      this.sound = this.flag("Ambient sounds", "Rain, snow and wind.", true);
      this.volume = this.pct("Volume", "Also follows the Minecraft weather volume.", 65, 0, 100);
      this.volume.setting.visible(this.sound::enabled);

      for (Setting var2 : this.getSettings()) {
         var2.onChanged(var0 -> {
            if (!loading) {
               Dusk.save();
            }
         });
      }
   }

   public boolean enabled() {
      return ClearView.weather(this.isActive(), this.mode.get());
   }

   @Override
   public boolean bindable() {
      return false;
   }

   @Override
   public int presetCount() {
      return 2;
   }

   @Override
   public String presetName(int var1) {
      return Atmosphere.Type.values()[var1].name();
   }

   @Override
   public int presetColor(int var1) {
      return var1 == 0 ? -10444801 : -1639681;
   }

   @Override
   public boolean presetActive(int var1) {
      return this.mode.setting.get().ordinal() == var1;
   }

   @Override
   public String presetDescription() {
      return "Choose rain or snow.";
   }

   @Override
   public void selectPreset(int var1) {
      if (var1 >= 0 && var1 < 2) {
         this.mode.setting.set(Atmosphere.Type.values()[var1]);
      }
   }

   @Override
   public void onEnable() {
      Dusk.save();
   }

   @Override
   public void onDisable() {
      Dusk.save();
   }

   static void register(ModuleManager var0) {
      var0.add(WEATHER);
   }

   static void load(Properties var0) {
      loading = true;

      try {
         WEATHER.setEnabledSilently(Boolean.parseBoolean(var0.getProperty("air.enabled", "false")));

         for (Setting var2 : WEATHER.getSettings()) {
            String var3 = var0.getProperty("air." + var2.name);
            if (var3 != null) {
               try {
                  var2.load(JsonParser.parseString(var3));
               } catch (RuntimeException var8) {
               }
            }
         }
      } finally {
         loading = false;
      }
   }

   static void save(Properties var0) {
      var0.setProperty("air.enabled", WEATHER.enabled() + "");

      for (Setting var2 : WEATHER.getSettings()) {
         var0.setProperty("air." + var2.name, var2.save().toString());
      }
   }

   public record Amount(IntSetting setting, double factor) {
      public float floatValue() {
         return (float)(this.setting.get().intValue() * this.factor);
      }

      public Object get() {
         return this.setting.get().intValue() * this.factor;
      }
   }

   public record Choice(EnumSetting<Atmosphere.Type> setting) {
      public boolean is(String var1) {
         return this.setting.get().name().equals(var1);
      }

      public Object get() {
         return this.setting.get().name();
      }
   }

   public static enum Type {
      Rain,
      Snow;
   }
}
