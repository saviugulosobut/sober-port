package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.module.Module;
import dev.sober.render.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;

public final class LivePalette {
   static boolean loaded;

   public static Enum<?>[] tabs(Enum<?>[] var0) {
      Enum[] var1 = Arrays.copyOf(var0, var0.length - 1);
      int var2 = 0;

      for (Enum var6 : var0) {
         if (!var6.name().equals("HUD")) {
            var1[var2++] = var6;
         }
      }

      return var1;
   }

   static Path path() {
      return FabricLoader.getInstance().getConfigDir().resolve("sober-gui-theme.txt");
   }

   public static void restore() {
      if (!loaded) {
         loaded = true;

         try {
            if (Files.exists(path())) {
               String var0 = Files.readString(path()).strip();

               for (int var1 = 0; var1 < MenuKit.themeCount(); var1++) {
                  if (MenuKit.themeName(var1).equals(var0)) {
                     MenuKit.selectPreset(SoberClient.MENU, var1);
                     break;
                  }
               }
            }
         } catch (IOException var2) {
         }
      }
   }

   public static void choose(Module var0, int var1) {
      if (var0 instanceof MenuOptions var2) {
         var2.themeColor.set(Color.fromPacked(Theme.accent() | 0xFF000000));
         var2.theme.set(UiTheme.Preset.Custom);

         try {
            Files.createDirectories(path().getParent());
            Files.writeString(path(), MenuKit.themeName(var1));
         } catch (IOException var4) {
         }
      }
   }

   public static int rgb() {
      return Theme.accent() & 16777215;
   }

   public static void glass(DrawContext var0, int var1, int var2, int var3, int var4, float var5) {
      Silver.glass(var0, var1, var2, var3, var4, var5);
      int var6 = Theme.accent();
      Smooth.rect(var0, var1 + 1, var2 + 1, var3 - 2, var4 - 2, 17, MenuKit.withAlpha(var6, (int)(52.0F * var5)));
      Smooth.outline(var0, var1 + 1, var2 + 1, var3 - 2, var4 - 2, 17, MenuKit.withAlpha(var6, (int)(156.0F * var5)));
   }
}
