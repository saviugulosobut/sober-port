package dev.sober.gui;

import dev.sober.SoberClient;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_10799;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;

public final class Avatars {
   private static final int SIZE = 64;
   private static final Map<Identifier, Identifier> CACHE = new HashMap<>();

   private Avatars() {
   }

   public static void draw(DrawContext var0, SkinTextures var1, int var2, int var3, int var4) {
      Identifier var5 = face(var1.comp_1626().comp_3627());
      if (var5 == null) {
         PlayerSkinDrawer.draw(var0, var1, var2, var3, var4);
      } else {
         dev.sober.compat.Gui2D.textura(var0, var5, var2, var3, 0.0F, 0.0F, var4, var4, 64, 64, 64, 64, -1);
      }
   }

   private static Identifier face(Identifier var0) {
      if (CACHE.containsKey(var0)) {
         return CACHE.get(var0);
      } else {
         Identifier var1 = null;
         NativeImage var2 = null;
         boolean var3 = false;

         try {
            MinecraftClient var4 = MinecraftClient.getInstance();
            if (var4.getTextureManager().getTexture(var0) instanceof NativeImageBackedTexture var5) {
               var2 = var5.getImage();
            }

            if (var2 == null) {
               try (InputStream var20 = var4.getResourceManager().open(var0)) {
                  var2 = NativeImage.read(var20);
                  var3 = true;
               }
            }

            if (var2 != null && var2.getWidth() >= 64) {
               int var21 = var2.getWidth() / 64;
               int[] var22 = new int[64];

               for (int var7 = 0; var7 < 8; var7++) {
                  for (int var8 = 0; var8 < 8; var8++) {
                     int var9 = dev.sober.compat.Imagem.lerArgb(var2, (8 + var8) * var21, (8 + var7) * var21) | 0xFF000000;
                     int var10 = dev.sober.compat.Imagem.lerArgb(var2, (40 + var8) * var21, (8 + var7) * var21);
                     var22[var7 * 8 + var8] = blend(var9, var10);
                  }
               }

               int[] var23 = var22;

               for (byte var24 = 8; var24 < 64; var24 *= 2) {
                  var23 = scale2x(var23, var24);
               }

               NativeImage var25 = new NativeImage(64, 64, false);

               for (int var26 = 0; var26 < 64; var26++) {
                  for (int var27 = 0; var27 < 64; var27++) {
                     dev.sober.compat.Imagem.gravarArgb(var25, var27, var26, var23[var26 * 64 + var27]);
                  }
               }

               var1 = Identifier.of("sober", "dynamic/avatar_" + Integer.toHexString(var0.hashCode()));
               Smooth.register(var1, var25);
            }
         } catch (Exception var18) {
            SoberClient.LOG.debug("Could not build avatar for {}", var0, var18);
         } finally {
            if (var3 && var2 != null) {
               var2.close();
            }
         }

         CACHE.put(var0, var1);
         return var1;
      }
   }

   private static int blend(int var0, int var1) {
      int var2 = var1 >>> 24;
      if (var2 == 0) {
         return var0;
      } else if (var2 == 255) {
         return var1;
      } else {
         int var3 = ((var1 >> 16 & 0xFF) * var2 + (var0 >> 16 & 0xFF) * (255 - var2)) / 255;
         int var4 = ((var1 >> 8 & 0xFF) * var2 + (var0 >> 8 & 0xFF) * (255 - var2)) / 255;
         int var5 = ((var1 & 0xFF) * var2 + (var0 & 0xFF) * (255 - var2)) / 255;
         return 0xFF000000 | var3 << 16 | var4 << 8 | var5;
      }
   }

   private static int[] scale2x(int[] var0, int var1) {
      int var2 = var1 * 2;
      int[] var3 = new int[var2 * var2];

      for (int var4 = 0; var4 < var1; var4++) {
         for (int var5 = 0; var5 < var1; var5++) {
            int var6 = var0[var4 * var1 + var5];
            int var7 = var0[Math.max(0, var4 - 1) * var1 + var5];
            int var8 = var0[var4 * var1 + Math.min(var1 - 1, var5 + 1)];
            int var9 = var0[var4 * var1 + Math.max(0, var5 - 1)];
            int var10 = var0[Math.min(var1 - 1, var4 + 1) * var1 + var5];
            var3[var4 * 2 * var2 + var5 * 2] = var9 == var7 && var9 != var10 && var7 != var8 ? var7 : var6;
            var3[var4 * 2 * var2 + var5 * 2 + 1] = var7 == var8 && var7 != var9 && var8 != var10 ? var8 : var6;
            var3[(var4 * 2 + 1) * var2 + var5 * 2] = var10 == var9 && var10 != var8 && var9 != var7 ? var9 : var6;
            var3[(var4 * 2 + 1) * var2 + var5 * 2 + 1] = var8 == var10 && var8 != var7 && var10 != var9 ? var10 : var6;
         }
      }

      return var3;
   }
}
