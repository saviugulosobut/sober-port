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
import java.util.Locale;
import java.util.Properties;

public final class ItemGlow extends Module {
   public static final ItemGlow RADIANCE = new ItemGlow();
   public final ItemGlow.Choice style;
   public final ItemGlow.Choice palette;
   public final ItemGlow.Choice mobs;
   public final Wave.Tint color;
   public final Wave.Option hand;
   public final Wave.Option items;
   public final Wave.Option players;
   public final Wave.Option drops;
   public final Wave.Option sparkles;
   public final Wave.Option hits;
   public final Wave.Option health;
   public final Wave.Option rarity;
   public final ItemGlow.Amount width;
   public final ItemGlow.Amount glow;
   public final ItemGlow.Amount fill;
   public final ItemGlow.Amount speed;
   public final ItemGlow.Amount range;
   boolean loading;

   private ItemGlow() {
      super("Item Glow", "Light up held items, hands, dropped items and creatures.", Category.VISUALS);
      this.group("Look");
      this.style = this.choose("Style", "Glow, rising aura or a clean outline.", ItemGlow.Style.Glow);
      this.palette = this.choose("Palette", "Choose the light colours.", Wave.Look.Accent);
      ColorSetting var1 = new ColorSetting("Colour", "Base colour for custom glow.", new Color(98, 173, 255, 255));
      var1.visible(() -> this.palette.get().equals("Custom"));
      this.add(var1);
      this.color = new Wave.Tint(var1);
      this.group("What glows");
      this.hand = this.option("Your hand", "Your first-person arm.", true);
      this.items = this.option("Held items", "Items in either hand.", true);
      this.players = this.option("Players", "Other players and your third-person model.", true);
      this.mobs = this.choose("Mobs", "All creatures, monsters only or none.", ItemGlow.Mobs.All);
      this.drops = this.option("Dropped items", "Items lying on the ground.", true);
      this.group("Fine-tuning");
      this.width = this.amount("Line width", "Width of the edge in pixels.", 4, 1, 8, 2);
      this.glow = this.amount("Glow (%)", "Reach of the soft light.", 60, 5, 100, 100);
      this.glow.s().visible(() -> !this.style.get().equals("Outline"));
      this.fill = this.amount("Fill (%)", "Tint inside the outline.", 20, 0, 100, 100);
      this.speed = this.amount("Animation speed (%)", "Set to zero for still colours.", 100, 0, 300, 100);
      this.range = this.amount("Range", "Maximum distance in blocks.", 48, 8, 128, 1);
      this.group("Extras");
      this.sparkles = this.option("Sparkles", "Twinkling lights along the edge.", true);
      this.hits = this.option("Hit flash", "Flash and ripple when hit.", true);
      this.health = this.option("Health colours", "Warmer colours at lower health.", false);
      this.rarity = this.option("Rarity colours", "Colour rare items by rarity.", false);

      for (Setting var3 : this.getSettings()) {
         var3.onChanged(var1x -> {
            if (!this.loading) {
               Dusk.save();
            }
         });
      }
   }

   private <T extends Enum<T>> ItemGlow.Choice choose(String var1, String var2, T var3) {
      EnumSetting var4 = new EnumSetting(var1, var2, var3);
      this.add(var4);
      return new ItemGlow.Choice(var4);
   }

   private ItemGlow.Amount amount(String var1, String var2, int var3, int var4, int var5, final int var6) {
      IntSetting var7 = new IntSetting(var1, var2, var3, var4, var5) {
         @Override
         public String display() {
            return var6 == 2 ? String.format(Locale.ROOT, "%.1f px", this.get().intValue() / 2.0F) : super.display();
         }
      };
      this.add(var7);
      return new ItemGlow.Amount(var7, var6);
   }

   private Wave.Option option(String var1, String var2, boolean var3) {
      BoolSetting var4 = new BoolSetting(var1, var2, var3);
      this.add(var4);
      return new Wave.Option(var4);
   }

   public static void register(ModuleManager var0) {
      var0.add(RADIANCE);
   }

   public static void load(Properties var0) {
      ItemGlow var1 = RADIANCE;
      var1.loading = true;

      try {
         var1.setEnabledSilently(Boolean.parseBoolean(var0.getProperty("itemGlow.enabled", "false")));

         for (Setting var3 : var1.getSettings()) {
            var3.reset();
            String var4 = var0.getProperty("itemGlow." + var3.name);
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
      ItemGlow var1 = RADIANCE;
      var0.setProperty("itemGlow.enabled", var1.isActive() + "");

      for (Setting var3 : var1.getSettings()) {
         var0.setProperty("itemGlow." + var3.name, var3.save().toString());
      }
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
      Dusk.save();
   }

   public record Amount(IntSetting s, float unit) {
      public float floatValue() {
         return this.s.get().intValue() / this.unit;
      }
   }

   public record Choice(EnumSetting<?> s) {
      public Object get() {
         return this.s.get().name();
      }
   }

   public static enum Mobs {
      Off,
      Monsters,
      All;
   }

   public static enum Style {
      Glow,
      Aura,
      Outline;
   }
}
