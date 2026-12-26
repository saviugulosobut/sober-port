package dusk;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.module.Presets;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dusk.gifts.PackLoot;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;

public final class Dusk {
   static final String[] titles = new String[]{
      "Custom Glint", "Custom Sky", "Custom Totems", "Custom Pearls", "Custom Name Tags", "Custom Skins", "Custom Weapons"
   };
   static final String[][] choices;
   public static final int[] colors = new int[]{-4679169, -26511, -9834788};
   static final boolean[] enabled = new boolean[7];
   static final int[] modes = new int[7];
   static Path path;
   public static final String[] files = new String[]{
      "aqua",
      "borealis_xxvi",
      "copper",
      "fancy",
      "fire",
      "galaxy",
      "gamma",
      "golden",
      "ice",
      "jade",
      "mirror",
      "pink",
      "purple_default",
      "rainbow",
      "scarlet_crimson",
      "shockblue",
      "summer",
      "sunset"
   };
   public static int speed = 100;
   public static int strength = 100;
   public static Dusk.Finish finish = Dusk.Finish.Galaxy;
   static final String[] info = new String[]{
      "Choose which items show an enchantment shimmer.",
      "Choose a sky color or a panoramic scene.",
      "Choose a totem design.",
      "Choose an ender pearl design.",
      "Color player name tags.",
      "Change your own skin on this client.",
      "Choose a sword design."
   };

   public static void install(ModuleManager var0, Path var1) {
      path = var1;
      Properties var2 = new Properties();
      if (Files.isRegularFile(path)) {
         try (InputStream var3 = Files.newInputStream(path)) {
            var2.load(var3);
            Atmosphere.load(var2);
            SkyMotion.load(var2);
            Plates.load(var2);
            PlayerTools.load(var2);
            Cameras.load(var2);
            Wardrobe.load(var2);
            ItemGlow.load(var2);
            Wave.load(var2);
            Username.load(var2);
            Landing.load(var2);
            GlintFilter.load(var2);
            speed = Math.clamp((long)Integer.parseInt(var2.getProperty("glint.speed", "100")), 0, 200);
            strength = Math.clamp((long)Integer.parseInt(var2.getProperty("glint.strength", "100")), 0, 100);

            try {
               finish = Dusk.Finish.valueOf(var2.getProperty("glint.texture", "Galaxy"));
            } catch (IllegalArgumentException var7) {
               finish = Dusk.Finish.Galaxy;
            }

            for (int var4 = 0; var4 < 7; var4++) {
               enabled[var4] = Boolean.parseBoolean(var2.getProperty(titles[var4]));
               modes[var4] = Math.floorMod(
                  Landing.decode(Integer.parseInt(var2.getProperty(titles[var4] + ".style", "0")), var4),
                  var4 == 2 ? Dusk.Totem.values().length : Dusk.Pearl.count(var4)
               );
            }
         } catch (Exception var9) {
         }
      }

      add(var0, 0, Dusk.Glint.values());
      add(var0, 1, Dusk.Sky.values());
      add(var0, 2, Dusk.Totem.values());
      add(var0, 3, Dusk.Pearl.values());
      Plates.add(var0, 4, Dusk.Tags.values());
      add(var0, 5, Dusk.Skin.values());
      PlayerTools.register(var0);
      Cameras.register(var0);
      Wardrobe.register(var0);
      ItemGlow.register(var0);
      Wave.register(var0);
      Fullbright.register(var0);
      Atmosphere.register(var0);
   }

   public static int mode(int var0) {
      return enabled[var0] ? modes[var0] : -1;
   }

   static void save() {
      Properties var0 = new Properties();
      Atmosphere.save(var0);

      for (int var1 = 0; var1 < 7; var1++) {
         var0.setProperty(titles[var1], enabled[var1] + "");
         var0.setProperty(titles[var1] + ".style", Landing.encode(modes[var1], var1) + "");
      }

      SkyMotion.save(var0);
      Plates.save(var0);
      PlayerTools.save(var0);
      Cameras.save(var0);
      Wardrobe.save(var0);
      ItemGlow.save(var0);
      Wave.save(var0);
      Username.save(var0);
      Landing.save(var0);
      GlintFilter.save(var0);
      var0.setProperty("glint.speed", speed + "");
      var0.setProperty("glint.strength", strength + "");
      var0.setProperty("glint.texture", finish.name());

      try (OutputStream var7 = Files.newOutputStream(path)) {
         var0.store(var7, "Dusk Visuals");
      } catch (IOException var6) {
         System.err.println(var6);
      }
   }

   public static Identifier item(Identifier var0) {
      if (var0 != null && var0.getNamespace().equals("minecraft")) {
         String var1 = var0.getPath();
         int var2 = var1.equals("totem_of_undying") ? 2 : (var1.equals("ender_pearl") ? 3 : (var1.endsWith("_sword") ? -1 : -1));
         return var2 >= 0 && mode(var2) >= 0 ? Identifier.of("dusk", "v" + var2 + "_" + mode(var2)) : var0;
      } else {
         return var0;
      }
   }

   public static String textureName() {
      return files[finish.ordinal()];
   }

   public static Identifier glintTexture(Identifier var0) {
      if (LiveGlint.mode(0) >= 0 && LiveGlint.mode(0) != 2 && var0 != null && var0.getNamespace().equals("minecraft")) {
         String var1 = var0.getPath();
         return !var1.equals("textures/misc/enchanted_glint_item.png") && !var1.equals("textures/misc/enchanted_glint_armor.png")
            ? var0
            : Identifier.of("dusk", "textures/glints/" + textureName() + ".png");
      } else {
         return var0;
      }
   }

   static <E extends Enum<E>> void add(ModuleManager var0, int var1, E[] var2) {
      var0.add(new Dusk.Visual(var1, (E[])var2));
   }

   public static void register(ModuleManager var0) {
      install(var0, FabricLoader.getInstance().getConfigDir().resolve("dusk-visuals.properties"));
   }

   static {
      String[][] var10000 = new String[][]{
         {"All items", "Swords only", "No glint"},
         {"", "", ""},
         {
               "Moth",
               "Ember",
               "Mint",
               "Void Knight",
               "Prism Shadow",
               "Arctic Glow",
               "Amethyst",
               "Midnight",
               "Rainbow Eyes",
               "Dark Angel",
               "Rose",
               "Sunburst",
               "Gold Mask",
               "Cotton Candy",
               "Red Alert",
               "Glacier",
               "Crimson",
               "Silver Gilt",
               "Moonstone",
               "Batman",
               "Holiday",
               "Wire Cat",
               "Blue Orbit"
         },
         {"Purple", "Amber", "Arctic"},
         {"Lilac", "Coral", "Aqua"},
         {"Nightfall", "Solar", "Glacier"},
         {"Amethyst", "Sunfire", "Frost"}
      };
      var10000[2] = new String[]{
         "Rose Eclipse",
         "Frostbite",
         "Deep Sea",
         "Black Gold",
         "Dusk Rose",
         "Pink Lemonade",
         "Blue Ice",
         "Snow Ghost",
         "Ruby Glow",
         "Lavender",
         "Lilac Dawn",
         "Hot Pink",
         "Amethyst",
         "Garnet",
         "Purple",
         "Orchid",
         "Sky Blue",
         "Sapphire",
         "Copper",
         "Blush",
         "Ocean",
         "Emerald",
         "Aqua",
         "Magenta",
         "Peach",
         "Honey",
         "Ember",
         "Purple Haze",
         "Bubblegum",
         "Cotton Candy",
         "Glacier",
         "Rainbow Eyes",
         "Moonstone",
         "Sunburst",
         "Gold Mask",
         "Holiday",
         "Shadow Iris",
         "Dark Ruby"
      };
      var10000[1] = Panorama.labels();
      choices = var10000;
      Dusk.Pearl.labels(choices);
   }

   public static enum Finish {
      Aqua,
      BorealisXXVI,
      Copper,
      Fancy,
      Fire,
      Galaxy,
      Gamma,
      Golden,
      Ice,
      Jade,
      Mirror,
      Pink,
      PurpleDefault,
      Rainbow,
      ScarletCrimson,
      Shockblue,
      Summer,
      Sunset;
   }

   public static enum Glint {
      AllItems,
      SwordsOnly,
      NoGlint;
   }

   public static enum Pearl {
      P03,
      P04,
      P09,
      P10,
      P12,
      P13,
      P18,
      P20,
      P23,
      P27,
      P33,
      P40,
      P42,
      P63,
      P75;

      @Override
      public String toString() {
         return switch (this) {
            case P03 -> "Onyx";
            case P04 -> "Mulberry";
            case P09 -> "Lilac";
            case P10 -> "Bronze";
            case P12 -> "Mauve";
            case P13 -> "Graphite";
            case P18 -> "Lavender";
            case P20 -> "Tide";
            case P23 -> "Gold";
            case P27 -> "Solar";
            case P33 -> "Disco";
            case P40 -> "Candy";
            case P42 -> "Slate";
            case P63 -> "Snow";
            case P75 -> "Eclipse";
         };
      }

      public static int count(int var0) {
         return var0 == 3 ? values().length : Panorama.count(var0);
      }

      public static void labels(String[][] var0) {
         Dusk.Pearl[] var1 = values();
         String[] var2 = new String[var1.length];

         for (int var3 = 0; var3 < var1.length; var3++) {
            var2[var3] = var1[var3].toString();
         }

         var0[3] = var2;
      }
   }

   public static enum Skin {
      Nightfall,
      Solar,
      Glacier;
   }

   public static enum Sky {
      WinterVeil,
      Andromeda,
      SolarParade,
      AuroraFjord,
      PeachSorbet,
      BloodEclipse,
      JadeTempest,
      SakuraMoon,
      OceanofStars,
      GoldenHour;

      private static final String[] TITLES = Panorama.labels();

      @Override
      public String toString() {
         return TITLES[this.ordinal()];
      }
   }

   public static enum Tags {
      Lilac,
      Coral,
      Aqua;
   }

   public static enum Totem {
      Chill77,
      Chill75,
      Chill78,
      Chill72,
      Chill71,
      Chill70,
      Chill65,
      Chill69,
      Chill64,
      Chill49,
      Chill50,
      Chill90,
      Chill89,
      Chill96,
      Chill95,
      Chill94,
      Chill93,
      Chill92,
      Chill91,
      Chill52,
      Chill43,
      Chill42,
      Chill47,
      Chill37,
      Chill29,
      Chill28,
      Chill26,
      Chill25,
      Chill23,
      Chill11,
      Chill13,
      Chill06,
      Chill16,
      Chill09,
      Chill10,
      Chill18,
      Chill62,
      Chill81;

      private static final String[] titles = new String[]{
         "Rose Eclipse",
         "Frostbite",
         "Deep Sea",
         "Black Gold",
         "Dusk Rose",
         "Pink Lemonade",
         "Blue Ice",
         "Snow Ghost",
         "Ruby Glow",
         "Lavender",
         "Lilac Dawn",
         "Hot Pink",
         "Amethyst",
         "Garnet",
         "Purple",
         "Orchid",
         "Sky Blue",
         "Sapphire",
         "Copper",
         "Blush",
         "Ocean",
         "Emerald",
         "Aqua",
         "Magenta",
         "Peach",
         "Honey",
         "Ember",
         "Purple Haze",
         "Bubblegum",
         "Cotton Candy",
         "Glacier",
         "Rainbow Eyes",
         "Moonstone",
         "Sunburst",
         "Gold Mask",
         "Holiday",
         "Shadow Iris",
         "Dark Ruby"
      };

      @Override
      public String toString() {
         return titles[this.ordinal()];
      }
   }

   static final class Visual<E extends Enum<E>> extends Module implements Presets {
      final E[] variants;
      final EnumSetting<E> style;
      EnumSetting<Dusk.Finish> effect;
      final int index;

      public int baseCount() {
         return Username.count(this.index == 0 ? Dusk.Finish.values().length : this.variants.length, this.index);
      }

      public String basepresetName(int var1) {
         return this.index == 0
            ? Dusk.Finish.values()[var1]
               .name()
               .replace("BorealisXXVI", "Borealis XXVI")
               .replace("PurpleDefault", "Purple Default")
               .replace("ScarletCrimson", "Scarlet Crimson")
            : Dusk.choices[this.index][var1];
      }

      @Override
      public int presetColor(int var1) {
         return -15362049;
      }

      public boolean basepresetActive(int var1) {
         return Username.active(this.index == 0 ? Dusk.finish.ordinal() == var1 : Dusk.modes[this.index] == var1, this.index);
      }

      public void baseselectPreset(int var1) {
         Username.preset(this.index);
         if (var1 >= 0 && var1 < this.presetCount()) {
            if (this.index == 0) {
               this.effect.set(Dusk.Finish.values()[var1]);
               if (Dusk.modes[0] == 2) {
                  ((BoolSetting)this.getSettings().get(5)).set(false);
               }
            } else {
               this.style.set(this.variants[var1]);
            }
         }
      }

      @Override
      public String presetDescription() {
         return Dusk.info[this.index];
      }

      Visual(int var1, E[] var2) {
         super(Dusk.titles[var1], Dusk.info[var1], Category.VISUALS);
         this.index = var1;
         this.variants = (E[])var2;
         this.style = new EnumSetting<>(var1 == 0 ? "Apply to" : "Style", Dusk.info[var1], (E)var2[0]);
         this.style.set((E)var2[Dusk.modes[var1]]);
         this.style.onChanged(var1x -> {
            Dusk.modes[var1] = var1x.ordinal();
            Dusk.save();
         });
         this.style.visible(() -> false);
         this.add(this.style);
         if (var1 == 1) {
            this.add(SkyMotion.animations());
            this.add(SkyMotion.rate());
            this.add(SkyMotion.stars());
            this.add(SkyMotion.cloudOption());
            this.add(SkyMotion.brightnessOption());
         }

         if (var1 == 0) {
            this.effect = new EnumSetting<>("Glint", "Choose the shimmer texture.", Dusk.Finish.Galaxy);
            this.effect.set(Dusk.finish);
            this.effect.onChanged(var0 -> {
               Dusk.finish = var0;
               Dusk.save();
            });
            this.effect.visible(() -> false);
            this.add(this.effect);
            this.group("Glint");
            IntSetting var3 = new IntSetting("Glint Speed", "Animation speed, from still to double speed.", Dusk.speed, 0, 200);
            var3.onChanged(var0 -> {
               Dusk.speed = var0;
               Dusk.save();
            });
            this.add(var3);
            IntSetting var4 = new IntSetting("Glint Strength", "Intensity of the enchantment shimmer.", Dusk.strength, 0, 100);
            var4.onChanged(var0 -> {
               Dusk.strength = var0;
               Dusk.save();
            });
            this.add(var4);
            BoolSetting var5 = new BoolSetting("Swords Only", "Restrict the shimmer to swords.", Dusk.modes[0] == 1);
            var5.onChanged(var1x -> this.style.set(this.variants[var1x ? 1 : 0]));
            this.add(var5);
            BoolSetting var6 = new BoolSetting("Hide Glint", "Hide the shimmer while this module is enabled.", Dusk.modes[0] == 2);
            var6.onChanged(var2x -> this.style.set(this.variants[var2x ? 2 : (var5.get() ? 1 : 0)]));
            this.add(var6);
            this.add(GlintFilter.option());
            var5.visible(() -> !var6.get());
         }

         this.setEnabledSilently(Dusk.enabled[var1]);
         this.addLanding();
         this.addSearch();
      }

      @Override
      public void onEnable() {
         Dusk.enabled[this.index] = true;
         Dusk.save();
      }

      @Override
      public void onDisable() {
         PackLoot.disabled(this.index);
         Dusk.enabled[this.index] = false;
         Dusk.save();
      }

      @Override
      public boolean bindable() {
         return false;
      }

      private void addLanding() {
         if (this.index == 3) {
            this.group("Landing");
            this.add(Landing.burst);
            this.add(Landing.sound);
         }
      }

      private void addSearch() {
         if (this.index == 5) {
            Username.owner = this;
            this.group("Press Enter to equip");
            this.add(Username.field);
         }
      }

      @Override
      public int presetCount() {
         return PackLoot.count(this.baseCount(), this.index);
      }

      @Override
      public String presetName(int var1) {
         int var2 = PackLoot.entry(this.index, this.baseCount(), var1);
         return var2 >= 0 ? PackLoot.label(var2) : this.basepresetName(var1);
      }

      @Override
      public boolean presetActive(int var1) {
         return PackLoot.active(this.index, PackLoot.entry(this.index, this.baseCount(), var1), this.basepresetActive(var1));
      }

      @Override
      public void selectPreset(int var1) {
         if (!PackLoot.select(this.index, PackLoot.entry(this.index, this.baseCount(), var1))) {
            this.baseselectPreset(var1);
         }
      }
   }

   public static enum Weapon {
      Amethyst,
      Sunfire,
      Frost;
   }
}
