package dev.sober.gui;

import dev.sober.SoberClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class UiSounds {
   private static long lastHover;
   private static int burst;
   private static long lastPlayed;

   private UiSounds() {
   }

   private static MenuOptions gui() {
      return SoberClient.MODULES.get(MenuOptions.class);
   }

   public static boolean playedWithin(long var0) {
      return System.currentTimeMillis() - lastPlayed < var0;
   }

   public static boolean glass() {
      MenuOptions var0 = gui();
      return var0 != null && var0.soundPack.get() == MenuOptions.SoundPack.Glass;
   }

   public static boolean island(String var0) {
      if (!glass()) {
         return false;
      } else {
         lastPlayed = System.currentTimeMillis();
         silk("glass_" + var0, 1.0F, var0.equals("notify") ? 0.55F : 0.45F);
         return true;
      }
   }

   private static boolean silk() {
      return gui().soundPack.get() == MenuOptions.SoundPack.Silk;
   }

   private static boolean pulse() {
      return gui().soundPack.get() == MenuOptions.SoundPack.Pulse || glide();
   }

   private static boolean glide() {
      return gui().soundPack.get() == MenuOptions.SoundPack.Glide;
   }

   private static void play(SoundEvent var0, float var1, float var2) {
      MinecraftClient var3 = MinecraftClient.getInstance();
      float var4 = gui().volume.get().intValue() / 100.0F;
      if (!(var4 <= 0.0F) && var3.getSoundManager() != null) {
         var3.getSoundManager().method_4873(PositionedSoundInstance.master(var0, var1, var2 * var4));
      }
   }

   private static void silk(String var0, float var1, float var2) {
      MinecraftClient var3 = MinecraftClient.getInstance();
      float var4 = gui().volume.get().intValue() / 100.0F;
      if (!(var4 <= 0.0F) && var3.getSoundManager() != null) {
         Identifier var5 = Identifier.of("sober", "ui." + var0);
         var3.getSoundManager()
            .method_4873(
               new PositionedSoundInstance(
                  var5, SoundCategory.field_61058, var2 * var4, var1, SoundInstance.createRandom(), false, 0, AttenuationType.NONE, 0.0, 0.0, 0.0, true
               )
            );
      }
   }

   private static float jitter(float var0) {
      return 1.0F + (float)(Math.random() * var0 * 2.0 - var0);
   }

   public static void open() {
      if (gui().openSound.get()) {
         if (glass()) {
            silk("glass_open", 1.0F, 0.5F);
         } else if (glide()) {
            silk("glide_open", 1.0F, 0.45F);
         } else if (pulse()) {
            silk("pulse_open", 1.0F, 0.3F);
         } else if (silk()) {
            silk("silk_open", 1.0F, 0.55F);
         } else {
            play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.35F, 0.8F);
         }
      }
   }

   public static void close() {
      if (gui().openSound.get()) {
         if (glass()) {
            silk("glass_close", 1.0F, 0.45F);
         } else if (glide()) {
            silk("glide_close", 1.0F, 0.45F);
         } else if (pulse()) {
            silk("pulse_close", 1.0F, 0.3F);
         } else if (silk()) {
            silk("silk_close", 1.0F, 0.45F);
         } else {
            play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.95F, 0.6F);
         }
      }
   }

   public static void hover() {
      long var0 = System.currentTimeMillis();
      if (gui().hoverSound.get()) {
         if (var0 - lastHover > 400L) {
            burst = 0;
         }

         if (var0 - lastHover >= 90L && burst < 4) {
            lastHover = var0;
            burst++;
            hoverSound();
         } else {
            lastHover = var0;
         }
      }
   }

   public static void previewHover() {
      Screen var0 = MinecraftClient.getInstance().currentScreen;
      if (var0 instanceof ModuleMenu) {
         lastHover = System.currentTimeMillis();
         hoverSound();
      }
   }

   private static void hoverSound() {
      float var0 = (float)(Math.random() * 0.08 - 0.04);
      if (glass()) {
         silk("glass_hover", 1.0F + var0 * 0.5F, 0.22F);
      } else {
         switch ((MenuOptions.HoverStyle)gui().hoverStyle.get()) {
            case Glide:
               silk("glide_hover", jitter(0.02F), 0.2F);
               break;
            case Silk:
               silk("silk_hover", jitter(0.03F), 0.35F);
               break;
            case Bubble:
               play(SoundEvents.field_54891, 1.45F + var0, 0.45F);
               break;
            case Crystal:
               play(SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, 1.7F + var0, 0.3F);
               break;
            case Wood:
               play(SoundEvents.BLOCK_BAMBOO_WOOD_BUTTON_CLICK_ON, 1.75F + var0, 0.22F);
               break;
            case Tick:
               play(SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), 1.8F + var0, 0.18F);
               break;
            case Classic:
               play(SoundEvents.UI_BUTTON_CLICK.value(), 1.9F + var0 * 1.5F, 0.2F);
         }
      }
   }

   public static void key(float var0) {
      if (glass()) {
         silk("glass_type", jitter(0.03F), 0.25F * var0 + 0.12F);
      } else if (glide()) {
         silk("glide_type", jitter(0.02F), 0.22F * var0 + 0.1F);
      } else if (!silk() && !pulse()) {
         float var1 = 1.9F + (float)(Math.random() * 0.12 - 0.06);
         play(SoundEvents.UI_BUTTON_CLICK.value(), var1, 0.2F * var0);
      } else {
         silk("silk_type", jitter(0.025F), 0.5F * var0 + 0.15F);
      }
   }

   public static void click() {
      lastPlayed = System.currentTimeMillis();
      if (gui().clickSound.get()) {
         if (glass()) {
            silk("glass_click", jitter(0.015F), 0.42F);
         } else if (glide()) {
            silk("glide_click", 1.0F, 0.4F);
         } else if (pulse()) {
            silk("pulse_swish", 1.0F, 1.0F);
         } else if (silk()) {
            silk("silk_nav", 1.0F, 0.55F);
         } else {
            play(SoundEvents.UI_BUTTON_CLICK.value(), 1.6F, 0.25F);
         }
      }
   }

   public static void select() {
      lastPlayed = System.currentTimeMillis();
      if (gui().clickSound.get()) {
         if (glass()) {
            silk("glass_select", 1.0F, 0.42F);
         } else if (glide()) {
            silk("glide_click", 1.19F, 0.4F);
         } else if (pulse()) {
            silk("pulse_swish", 1.06F, 1.0F);
         } else if (silk()) {
            silk("silk_select", 1.0F, 0.5F);
         } else {
            play(SoundEvents.UI_BUTTON_CLICK.value(), 1.75F, 0.25F);
         }
      }
   }

   public static void keybind(boolean var0) {
      lastPlayed = System.currentTimeMillis();
      if (gui().hoverSound.get()) {
         if (glass()) {
            silk(var0 ? "glass_check_on" : "glass_check_off", 1.0F, 0.4F);
         } else if (glide()) {
            silk("glide_click", var0 ? 1.12F : 0.94F, 0.35F);
         } else if (pulse()) {
            silk("pulse_swish", var0 ? 1.05F : 0.95F, 0.9F);
         } else if (silk()) {
            silk("silk_select", var0 ? 1.06F : 0.94F, 0.45F);
         } else {
            play(SoundEvents.UI_BUTTON_CLICK.value(), var0 ? 1.9F : 1.75F, 0.2F);
         }
      }
   }

   public static void moduleToggle(boolean var0) {
      lastPlayed = System.currentTimeMillis();
      if (gui().moduleSound.get()) {
         if (glass()) {
            silk(var0 ? "glass_check_on" : "glass_check_off", 1.0F, 0.55F);
         } else if (glide()) {
            silk(var0 ? "glide_on" : "glide_off", 1.0F, 0.6F);
         } else if (pulse()) {
            silk(var0 ? "pulse_on" : "pulse_off", 1.0F, 0.6F);
         } else if (silk()) {
            silk(var0 ? "silk_on" : "silk_off", 1.0F, 0.5F);
         } else {
            play(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), var0 ? 1.7F : 1.2F, 0.3F);
         }
      }
   }

   public static void intro() {
      play(SoundEvents.BLOCK_BEACON_ACTIVATE, 1.5F, 0.7F);
   }

   public static void reveal() {
      play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.2F, 0.9F);
   }

   public static void toggle(boolean var0) {
      lastPlayed = System.currentTimeMillis();
      if (gui().clickSound.get()) {
         if (glass()) {
            silk(var0 ? "glass_check_on" : "glass_check_off", 1.0F, 0.45F);
         } else if (glide()) {
            silk(var0 ? "glide_check_on" : "glide_check_off", 1.0F, 0.45F);
         } else if (pulse()) {
            silk("pulse_check", var0 ? 1.04F : 0.94F, 0.6F);
         } else if (silk()) {
            silk(var0 ? "silk_on" : "silk_off", 1.0F, 0.5F);
         } else {
            play(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), var0 ? 1.7F : 1.2F, 0.3F);
         }
      }
   }
}
