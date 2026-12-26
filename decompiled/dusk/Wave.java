package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.wave.i;
import java.util.Properties;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Wave extends Module {
   public static final Logger LOGGER = LoggerFactory.getLogger("Sober Shockwave");
   public static final Wave SHOCKWAVE = new Wave();
   public final Wave.Choice palette;
   public final Wave.Tint color;
   public final Wave.Amount strength;
   public final Wave.Amount size;
   public final Wave.Amount glow;
   public final Wave.Option steps;
   public final Wave.Option blasts;
   public final Wave.Option others;
   boolean loading;

   private Wave() {
      super("Shockwave", "Send a ripple of light across the ground when you land.", Category.VISUALS);
      this.group("Look");
      EnumSetting var1 = new EnumSetting<>("Palette", "Choose the wave colours.", Wave.Look.Accent);
      this.add(var1);
      this.palette = new Wave.Choice(var1);
      ColorSetting var2 = new ColorSetting("Colour", "Base colour for custom waves.", new Color(98, 173, 255, 255));
      var2.visible(() -> var1.get() == Wave.Look.Custom);
      this.add(var2);
      this.color = new Wave.Tint(var2);
      this.strength = this.amount("Strength (%)", "How deep the blocks sink.", 100, 40, 200);
      this.size = this.amount("Size (%)", "How far the wave spreads.", 100, 50, 200);
      this.glow = this.amount("Glow (%)", "Light between the blocks.", 70, 0, 100);
      this.group("Triggers");
      this.steps = this.option("Footsteps", "Add a smaller wave with each step.", true);
      this.blasts = this.option("Explosions", "Send waves from nearby explosions.", true);
      this.others = this.option("Other players", "Include other players' landings and steps.", false);

      for (Setting var4 : this.getSettings()) {
         var4.onChanged(var1x -> {
            if (!this.loading) {
               Dusk.save();
            }
         });
      }
   }

   private Wave.Amount amount(String var1, String var2, int var3, int var4, int var5) {
      IntSetting var6 = new IntSetting(var1, var2, var3, var4, var5);
      this.add(var6);
      return new Wave.Amount(var6);
   }

   private Wave.Option option(String var1, String var2, boolean var3) {
      BoolSetting var4 = new BoolSetting(var1, var2, var3);
      this.add(var4);
      return new Wave.Option(var4);
   }

   public static void register(ModuleManager var0) {
      var0.add(SHOCKWAVE);
   }

   public static void load(Properties var0) {
      Wave var1 = SHOCKWAVE;
      var1.loading = true;

      try {
         var1.setEnabledSilently(Boolean.parseBoolean(var0.getProperty("wave.enabled", "false")));

         for (Setting var3 : var1.getSettings()) {
            var3.reset();
            String var4 = var0.getProperty("wave." + var3.name);
            if (var4 != null) {
               try {
                  var3.load(JsonParser.parseString(var4));
               } catch (RuntimeException var9) {
               }
            }
         }
      } finally {
         var1.loading = false;
      }
   }

   public static void save(Properties var0) {
      Wave var1 = SHOCKWAVE;
      var0.setProperty("wave.enabled", var1.isActive() + "");

      for (Setting var3 : var1.getSettings()) {
         var0.setProperty("wave." + var3.name, var3.save().toString());
      }
   }

   public static Identifier id(String var0) {
      return Identifier.of("sober", var0);
   }

   public boolean enabled() {
      return this.isActive();
   }

   @Override
   public boolean bindable() {
      return false;
   }

   @Override
   public void onEnable() {
      Dusk.save();
   }

   @Override
   public void onDisable() {
      i.clear();
      Dusk.save();
   }

   public record Amount(IntSetting s) {
      public float floatValue() {
         return this.s.get().intValue() / 100.0F;
      }
   }

   public record Choice(EnumSetting<Wave.Look> s) {
      public Object get() {
         return this.s.get().name();
      }
   }

   static enum Look {
      Accent,
      Sober,
      Dream,
      Custom;
   }

   public record Option(BoolSetting s) {
      public boolean enabled() {
         return this.s.get();
      }
   }

   public static final class Palette {
      public final int first;
      public final int second;
      public final int accent;

      public Palette(int var1, int var2, int var3) {
         this.first = var1;
         this.second = var2;
         this.accent = var3;
      }

      public int first() {
         return this.first;
      }

      public int second() {
         return this.second;
      }

      public int accent() {
         return this.accent;
      }

      public static Wave.Palette resolve(String var0, int var1) {
         return switch (var0) {
            case "Sober" -> new Wave.Palette(9854207, 12607999, 16740054);
            case "Dream" -> new Wave.Palette(16758499, 12890367, 10404095);
            case "Custom" -> new Wave.Palette(
               var1 & 16777215,
               Color.fromPacked(var1).lerp(Color.WHITE, 0.35).packed() & 16777215,
               Color.fromPacked(var1).lerp(Color.WHITE, 0.7).packed() & 16777215
            );
            default -> new Wave.Palette(13481727, 11306751, 15442687);
         };
      }
   }

   public record Tint(ColorSetting s) {
      public int argb() {
         return this.s.get().packed();
      }
   }
}
