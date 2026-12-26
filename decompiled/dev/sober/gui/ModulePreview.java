package dev.sober.gui;

import dev.sober.module.Module;
import dev.sober.module.Presets;
import dusk.Dusk;
import dusk.LiveGlint;
import dusk.Username;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class ModulePreview {
   private static final String[] names = new String[]{
      "Custom Glint", "Custom Sky", "Custom Totems", "Custom Pearls", "Custom Name Tags", "Custom Skins", "Custom Weapons"
   };
   private static final Map<String, Identifier> images = new HashMap<>();

   public static float ratio(Module var0) {
      return index(var0) == 0 ? 0.31F : 0.34444445F;
   }

   static int index(Module var0) {
      if (var0 != null) {
         for (int var1 = 0; var1 < names.length; var1++) {
            if (names[var1].equals(var0.name)) {
               return var1;
            }
         }
      }

      return -1;
   }

   public static boolean supports(Module var0) {
      return index(var0) >= 0;
   }

   public static String subtitle(Module var0) {
      if (index(var0) == 2) {
         return Username.title(((Presets)var0).presetName(((Enum)var0.getSettings().getFirst().get()).ordinal()), var0);
      } else {
         return index(var0) == 0 && ((Enum)var0.getSettings().getFirst().get()).ordinal() != 2
            ? Username.title(((Presets)var0).presetName(Dusk.finish.ordinal()), var0)
            : Username.title(supports(var0) ? var0.getSettings().getFirst().display() : "", var0);
      }
   }

   static String file(Module var0) {
      return "v" + index(var0) + "_" + ((Enum)var0.getSettings().getFirst().get()).ordinal();
   }

   static void image(DrawContext var0, String var1, int var2, int var3, int var4, int var5, int var6) {
      Identifier var7 = images.computeIfAbsent(var1, var0x -> Identifier.of("dusk", "textures/preview/" + var0x + ".png"));
      var0.drawTexture(RenderPipelines.GUI_TEXTURED, var7, var2, var3, 0.0F, 0.0F, var4, var5, 1, 1, 1, 1, var6);
   }

   public static void draw(DrawContext var0, Module var1, float var2, float var3, float var4, float var5, float var6) {
      if (!Username.draw(var0, var1, var2, var3, var4, var5, var6)) {
         if (supports(var1) && !(var4 < 1.0F) && !(var5 < 1.0F)) {
            int var7 = Math.round(var2);
            int var8 = Math.round(var3);
            int var9 = Math.round(var4);
            int var10 = Math.round(var5);
            int var11 = Math.clamp((long)Math.round(var6 * 255.0F), 0, 255) << 24 | 16777215;
            if (index(var1) != 0) {
               image(var0, file(var1), var7, var8, var9, var10, var11);
            } else {
               int var12 = var11 >>> 24;
               Smooth.rect(var0, var7, var8, var9, var10, Math.max(3, Math.round(var10 * 0.09F)), var12 << 24 | 1052438);
               int var13 = Math.round(var10 * 0.8F);
               int var14 = var7 + (var9 - var13) / 2;
               int var15 = var8 + (var10 - var13) / 2;
               Smooth.glow(var0, var7 + var9 / 2, var8 + var10 / 2, var10 / 2, var12 / 5 << 24 | 9996270);
               LiveGlint.draw(var0, var14, var15, var13);
            }
         }
      }
   }
}
