package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.module.Presets;
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.feather.f;
import dusk.festive.i;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Wardrobe extends Module {
   public static final Logger LOGGER = LoggerFactory.getLogger("Sober Cosmetics");
   static boolean loading;
   static final Wardrobe instance = new Wardrobe();
   public static final Wardrobe.Wings WINGS = new Wardrobe.Wings();
   public static final Wardrobe.Hat CHRISTMAS_HAT = new Wardrobe.Hat();
   static final Wardrobe.Keys keys = new Wardrobe.Keys();
   final BoolSetting wings = new BoolSetting("Wings", "Animated wings on your back.", true);
   final EnumSetting<Wardrobe.Design> design = new EnumSetting<>("Wing design", "Choose the shape of your wings.", Wardrobe.Design.Seraph);
   final ColorSetting wingColour = new ColorSetting("Wing colour", "Tint your wings.", Color.fromPacked(-4222985));
   final IntSetting size = new IntSetting("Size (%)", "Wingspan.", 100, 50, 160);
   final IntSetting brightness = new IntSetting("Glow (%)", "Wing brightness in the dark.", 70, 0, 100);
   final EnumSetting<Wardrobe.Rest> rest = new EnumSetting<>("At rest", "How your wings rest.", Wardrobe.Rest.Folded);
   final BoolSetting jump = new BoolSetting("Beat on jump", "Beat your wings twice when jumping.", true);
   final BoolSetting replace = new BoolSetting("Replace elytra", "Show wings in place of the elytra.", true);
   final BoolSetting hat = new BoolSetting("Christmas Hat", "Wear a festive hat.", true);
   final EnumSetting<Wardrobe.Cap> cap = new EnumSetting<>("Hat design", "Choose your festive hat.", Wardrobe.Cap.Santa);
   final ColorSetting hatColour = new ColorSetting("Hat colour", "Tint Frost or Beanie.", Color.fromPacked(-4222985));
   final BoolSetting swing = new BoolSetting("Floppy", "Let the tip and pompom swing.", true);

   private Wardrobe() {
      super("Cosmetics", "Wear animated wings and festive hats on your player.", Category.VISUALS);
      this.group("Wings");
      this.add(this.wings);
      this.add(this.design);
      this.add(this.wingColour);
      this.add(this.size);
      this.add(this.brightness);
      this.add(this.rest);
      this.add(this.jump);
      this.add(this.replace);

      for (Setting var2 : this.getSettings()) {
         if (var2 != this.wings) {
            var2.visible(this.wings::get);
         }
      }

      this.group("Christmas");
      this.add(this.hat);
      this.add(this.cap.visible(this.hat::get));
      this.add(this.hatColour.visible(() -> this.hat.get() && CHRISTMAS_HAT.selected().tinted));
      this.add(this.swing.visible(this.hat::get));

      for (Setting var4 : this.getSettings()) {
         var4.onChanged(var0 -> {
            if (!loading) {
               Dusk.save();
            }
         });
      }
   }

   public static void key(long var0, int var2, int var3) {
      if (keys.isActive() && var3 >= 0 && (var2 == 0 || var2 == 1)) {
         MinecraftClient var4 = MinecraftClient.getInstance();
         if (var4.getWindow().getHandle() == var0) {
            keys.play(var3, var2);
         }
      }
   }

   public static void register(ModuleManager var0) {
      var0.add(keys);
      var0.add(instance);
      var0.add(Dance.kick);
      var0.add(Dance.bounce);
      var0.add(Dance.wave);
      var0.add(Dance.slide);
      Choreo.register(var0);
   }

   public static void load(Properties var0) {
      loading = true;

      try {
         for (Module var2 : List.of(keys, instance)) {
            String var3 = "extras." + var2.name + ".";
            var2.setEnabledSilently(Boolean.parseBoolean(var0.getProperty(var3 + "enabled", "false")));

            for (Setting var5 : var2.getSettings()) {
               var5.reset();
               String var6 = var0.getProperty(var3 + var5.name);
               if (var6 != null) {
                  try {
                     var5.load(JsonParser.parseString(var6));
                  } catch (RuntimeException var11) {
                  }
               }
            }
         }
      } finally {
         loading = false;
      }
   }

   public static void save(Properties var0) {
      for (Module var2 : List.of(keys, instance)) {
         String var3 = "extras." + var2.name + ".";
         var0.setProperty(var3 + "enabled", var2.isActive() + "");

         for (Setting var5 : var2.getSettings()) {
            var0.setProperty(var3 + var5.name, var5.save().toString());
         }
      }
   }

   public static Identifier id(String var0) {
      return Identifier.of("sober", var0);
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

   public record Amount(IntSetting s) {
      public Object get() {
         return this.s.get().intValue() / 100.0;
      }
   }

   static enum Cap {
      Santa,
      Elf,
      Frost,
      Reindeer,
      Beanie;
   }

   static enum Design {
      Seraph,
      Raven,
      Phoenix,
      Dragon,
      Butterfly;
   }

   public static class Hat {
      public final Wardrobe.Tint colour = new Wardrobe.Tint(Wardrobe.instance.hatColour);
      public final Wave.Option floppy = new Wave.Option(Wardrobe.instance.swing);

      public boolean wearing() {
         return Wardrobe.instance.isActive() && Wardrobe.instance.hat.get();
      }

      public i selected() {
         return i.values()[Wardrobe.instance.cap.get().ordinal()];
      }
   }

   public static class Keys extends Module implements Presets {
      final EnumSetting<Wardrobe.Keys.Voice> style = new EnumSetting<>("Sound style", "Keyboard sound.", Wardrobe.Keys.Voice.Creamy);
      final IntSetting volume = new IntSetting("Keyboard volume (%)", "Key press volume.", 70, 0, 100);
      final IntSetting release = new IntSetting("Release volume (%)", "Relative to the press.", 85, 0, 100);
      final IntSetting pitch = new IntSetting("Pitch (%)", "Lower or brighten the sound.", 100, 88, 112);
      final IntSetting variation = new IntSetting("Variation (%)", "Small changes in pitch.", 2, 0, 8);
      static final String[] names = new String[]{"Creamy", "Clacky", "Thocky", "Honey Cream"};
      static final String[] files = new String[]{"creamy", "clacky", "thocky", "honey_creamy"};

      Keys() {
         super("Creamy Keys", "Keyboard press and release sounds.", Category.VISUALS);
         this.add(this.style.visible(() -> false));
         this.add(this.volume);
         this.add(this.release);
         this.add(this.pitch);
         this.add(this.variation);

         for (Setting var2 : this.getSettings()) {
            var2.onChanged(var0 -> {
               if (!Wardrobe.loading) {
                  Dusk.save();
               }
            });
         }
      }

      @Override
      public int presetCount() {
         return 4;
      }

      @Override
      public String presetName(int var1) {
         return names[var1];
      }

      @Override
      public int presetColor(int var1) {
         return new int[]{-5164, -7744769, -4873473, -16560}[var1];
      }

      @Override
      public boolean presetActive(int var1) {
         return this.style.get().ordinal() == var1;
      }

      @Override
      public String presetDescription() {
         return "Select a sound to hear a sample.";
      }

      @Override
      public void selectPreset(int var1) {
         if (var1 >= 0 && var1 < 4) {
            this.style.set(Wardrobe.Keys.Voice.values()[var1]);
            this.play(65, 1);
         }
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

      String sound(int var1, int var2, int var3) {
         int var4 = var1 == 32 ? 13 : (var1 != 257 && var1 != 335 ? var3 : 14);
         return "creamy_keys/" + files[this.style.get().ordinal()] + (var2 == 1 ? "/press_" : "/release_") + (var4 < 10 ? "0" : "") + var4;
      }

      void play(int var1, int var2) {
         MinecraftClient var3 = MinecraftClient.getInstance();
         if (var3 != null && var3.isWindowFocused()) {
            ThreadLocalRandom var4 = ThreadLocalRandom.current();
            float var5 = this.volume.get().intValue() * 0.01F * (var2 == 1 ? 1.0F : this.release.get().intValue() * 0.01F);
            if (!(var5 <= 0.0F)) {
               float var6 = (this.pitch.get().intValue() + (var4.nextFloat() * 2.0F - 1.0F) * this.variation.get().intValue()) * 0.01F;
               SoundEvent var7 = SoundEvent.of(Identifier.of("soberkeys", this.sound(var1, var2, var4.nextInt(1, 13))));
               var3.getSoundManager().method_4873(PositionedSoundInstance.master(var7, var6, var5));
            }
         }
      }

      static enum Voice {
         Creamy,
         Clacky,
         Thocky,
         HoneyCream;
      }
   }

   static enum Rest {
      Folded,
      Unfolded;
   }

   public record Tint(ColorSetting s) {
      public Integer get() {
         return this.s.get().packed();
      }
   }

   public static class Wings {
      public final Wardrobe.Tint colour = new Wardrobe.Tint(Wardrobe.instance.wingColour);
      public final Wardrobe.Amount glow = new Wardrobe.Amount(Wardrobe.instance.brightness);
      public final Wave.Option elytra = new Wave.Option(Wardrobe.instance.replace);

      public boolean enabled() {
         return Wardrobe.instance.isActive() && Wardrobe.instance.wings.get();
      }

      public boolean restsOpen() {
         return Wardrobe.instance.rest.get() == Wardrobe.Rest.Unfolded;
      }

      public boolean flapOnJump() {
         return Wardrobe.instance.jump.get();
      }

      public float size() {
         return Wardrobe.instance.size.get().intValue() * 0.01F;
      }

      public f selected() {
         return f.values()[Wardrobe.instance.design.get().ordinal()];
      }
   }
}
