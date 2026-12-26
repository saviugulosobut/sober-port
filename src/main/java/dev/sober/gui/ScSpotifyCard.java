package dev.sober.gui;

import dev.sober.modules.sc.ScSpotify;
import dev.sober.music.SpotifyLink;
import dev.sober.render.Color;
import dev.sober.setting.Setting;
import dev.sober.util.spotify.AlbumArt;
import java.nio.ByteBuffer;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.system.MemoryUtil;

final class ScSpotifyCard {
   static final String SANS = "geist-semibold.ttf";
   static final String SANS_LIGHT = "geist-medium.ttf";
   static final String MONO = "robotomono-medium.ttf";
   static final String SKY = "inter-bold.ttf";
   static final int W = 172;
   private static final int ART = 32;
   private static final float[][] BUTTONS = new float[5][4];
   private static final float[] VOLUME = new float[4];
   private static final float[] PROGRESS = new float[4];
   private static boolean volumeShown;
   private static boolean buttonsShown;
   private static boolean progressShown;
   private static CardTexture art;
   private static int artVersion = -1;

   private ScSpotifyCard() {
   }

   private static ScSpotifyCard.Layout layout(ScSpotify var0) {
      float var1 = 39.0F;
      float var2 = -1.0F;
      float var3 = -1.0F;
      float var4 = -1.0F;
      if (var0.progress.get()) {
         var3 = var1 + 6.0F;
         var1 += 10.0F;
      }

      if (var0.buttons.get() || var0.volumeBar.get()) {
         var4 = var1 + 10.0F;
         var1 += 19.0F;
      }

      return new ScSpotifyCard.Layout(var2, var3, var4, Math.max(46.0F, var1 + 6.0F));
   }

   static float height(ScSpotify var0) {
      return layout(var0).height();
   }

   static void draw(DrawContext var0, ScSpotify var1, int var2, int var3, float var4) {
      ScSpotifyCard.Layout var5 = layout(var1);
      boolean var6 = SpotifyLink.connected;
      int var7 = color(var1.accentColor);
      int var8 = color(var1.iconColor);
      int var9 = color(var1.artistColor);
      String var10 = var1.mcFont.get() ? "minecraft" : "geist-semibold.ttf";
      String var11 = var1.mcFont.get() ? "minecraft" : "geist-medium.ttf";
      String var12 = var1.mcFont.get() ? "minecraft" : "robotomono-medium.ttf";
      int var13 = color(var1.tintColor);
      if (var13 >>> 24 > 0) {
         Smooth.rect(var0, 0, 0, var2, var3, 10, var13);
      }

      float var14 = 9.0F;
      if (var1.albumArt.get()) {
         refreshArt();
         if (art != null && var6) {
            SoberScreen.image(var0, new BrandTextures.Sprite(art.id(), 128, 128), 7.0F, 7.0F, 32.0F, 32.0F, -1);
            Smooth.outline(var0, 7, 7, 32, 32, 4, 822083583);
         } else {
            Smooth.rect(var0, 7, 7, 32, 32, 5, 956301311);
            note(var0, 23.0F, 23.0F, -1325400065);
         }

         var14 = 47.0F;
      }

      String var15 = var6 ? SpotifyLink.title : "Spotify";
      String var16 = var6 ? SpotifyLink.artist : SpotifyLink.status;
      float var17 = var2 - var14 - (var1.bars.get() ? 22 : 9);
      ScWidgets.shadowed(var0, fit(var15, var10, 8.0F, var17), var10, var14, 17.0F, 8.0F, 0.0F, color(var1.titleColor));
      ScWidgets.shadowed(var0, fit(var16, var11, 6.8F, var17), var11, var14, 28.5F, 6.8F, 0.0F, var9);
      if (var1.bars.get()) {
         bars(var0, var2 - 17, 9.0F, var7, var6 && SpotifyLink.playing);
      }

      progressShown = var5.progressY() > 0.0F;
      if (progressShown) {
         long var18 = SpotifyLink.position();
         long var20 = SpotifyLink.durationMs;
         float var22 = var5.progressY();
         String var23 = time(var18);
         String var24 = time(var20);
         float var25 = Math.max(ScWidgets.width(var23, var12, 5.6F, 0.0F), ScWidgets.width("0:00", var12, 5.6F, 0.0F));
         float var26 = ScWidgets.width(var24, var12, 5.6F, 0.0F);
         ScWidgets.text(var0, var23, var12, 9.0F, var22 + 2.2F, 5.6F, 0.0F, var9);
         ScWidgets.text(var0, var24, var12, var2 - 9 - var26, var22 + 2.2F, 5.6F, 0.0F, var9);
         float var27 = 9.0F + var25 + 5.0F;
         float var28 = var2 - 9 - var26 - 5.0F - var27;
         Smooth.rect(var0, Math.round(var27), Math.round(var22 - 1.0F), Math.round(var28), 2, 1, 1090519039);
         float var29 = var20 > 0L ? Math.min(1.0F, (float)var18 / (float)var20) : 0.0F;
         if (var29 > 0.0F) {
            Smooth.rect(var0, Math.round(var27), Math.round(var22 - 1.0F), Math.max(2, Math.round(var28 * var29)), 2, 1, var7);
         }

         PROGRESS[0] = var27;
         PROGRESS[1] = var22 - 4.0F;
         PROGRESS[2] = var28;
         PROGRESS[3] = 8.0F;
      }

      buttonsShown = var1.buttons.get() && var5.controlsY() > 0.0F;
      volumeShown = var1.volumeBar.get() && var5.controlsY() > 0.0F;
      float var30 = var5.controlsY();
      if (buttonsShown) {
         float var19 = volumeShown ? 46.0F : 0.0F;
         float var33 = 14.0F;
         float var21 = var2 - 12 - var19;
         float var38 = (var21 - var33) / 4.0F;
         float[] var41 = new float[5];

         for (int var43 = 0; var43 < 5; var43++) {
            var41[var43] = var33 + var38 * var43;
         }

         Boolean var44 = SpotifyLink.shuffle;
         shuffleIcon(var0, var41[0], var30, var44 != null && var44 ? var7 : dim(var8, SpotifyLink.canShuffle));
         skipIcon(var0, var41[1], var30, false, var8);
         Smooth.circle(var0, Math.round(var41[2]), Math.round(var30), 8, var7);
         if (var6 && SpotifyLink.playing) {
            Smooth.rect(var0, Math.round(var41[2] - 3.0F), Math.round(var30 - 3.5F), 2, 7, 0, -1);
            Smooth.rect(var0, Math.round(var41[2] + 1.0F), Math.round(var30 - 3.5F), 2, 7, 0, -1);
         } else {
            tri(var0, var41[2] - 2.0F, var30 - 4.0F, var41[2] - 2.0F, var30 + 4.0F, var41[2] + 4.0F, var30, -1);
         }

         skipIcon(var0, var41[3], var30, true, var8);
         int var45 = SpotifyLink.repeat;
         repeatIcon(var0, var41[4], var30, var45 > 0 ? var7 : dim(var8, SpotifyLink.canRepeat), var45 == 1);

         for (int var46 = 0; var46 < 5; var46++) {
            float var47 = var46 == 2 ? 9.0F : 7.0F;
            BUTTONS[var46][0] = var41[var46] - var47;
            BUTTONS[var46][1] = var30 - var47;
            BUTTONS[var46][2] = var47 * 2.0F;
            BUTTONS[var46][3] = var47 * 2.0F;
         }
      } else {
         for (float[] var39 : BUTTONS) {
            var39[2] = 0.0F;
         }
      }

      if (volumeShown) {
         float var32 = buttonsShown ? 46.0F : var2 - 18;
         float var35 = var2 - 9 - var32;
         speaker(var0, var35 + 3.0F, var30, var8);
         float var37 = var35 + 11.0F;
         float var40 = var32 - 11.0F;
         float var42 = SpotifyLink.volume;
         Smooth.rect(var0, Math.round(var37), Math.round(var30 - 1.0F), Math.round(var40), 2, 1, 1090519039);
         if (var42 >= 0.0F) {
            Smooth.rect(var0, Math.round(var37), Math.round(var30 - 1.0F), Math.max(2, Math.round(var40 * var42)), 2, 1, var8);
            Smooth.circle(var0, Math.round(var37 + var40 * var42), Math.round(var30), 2, var8);
         }

         VOLUME[0] = var37 - 2.0F;
         VOLUME[1] = var30 - 6.0F;
         VOLUME[2] = var40 + 4.0F;
         VOLUME[3] = 12.0F;
      }
   }

   static boolean click(ScSpotify var0, float var1, float var2) {
      if (buttonsShown) {
         if (inside(BUTTONS[0], var1, var2)) {
            SpotifyLink.toggleShuffle();
            return true;
         }

         if (inside(BUTTONS[1], var1, var2)) {
            SpotifyLink.previous();
            return true;
         }

         if (inside(BUTTONS[2], var1, var2)) {
            SpotifyLink.togglePlay();
            return true;
         }

         if (inside(BUTTONS[3], var1, var2)) {
            SpotifyLink.next();
            return true;
         }

         if (inside(BUTTONS[4], var1, var2)) {
            SpotifyLink.cycleRepeat();
            return true;
         }
      }

      if (volumeShown && inside(VOLUME, var1, var2)) {
         volumeAt(var1);
         return true;
      } else if (progressShown && inside(PROGRESS, var1, var2) && SpotifyLink.durationMs > 0L) {
         float var3 = Math.max(0.0F, Math.min(1.0F, (var1 - PROGRESS[0]) / PROGRESS[2]));
         SpotifyLink.seek((long)(var3 * (float)SpotifyLink.durationMs));
         return true;
      } else {
         return false;
      }
   }

   static boolean overVolume(float var0, float var1) {
      return volumeShown && inside(VOLUME, var0, var1);
   }

   static void volumeAt(float var0) {
      float var1 = (var0 - (VOLUME[0] + 2.0F)) / (VOLUME[2] - 4.0F);
      SpotifyLink.setVolume(Math.max(0.0F, Math.min(1.0F, var1)));
   }

   static void scrollVolume(ScSpotify var0, double var1) {
      float var3 = Math.max(0.0F, SpotifyLink.volume);
      SpotifyLink.setVolume(var3 + (float)Math.signum(var1) * var0.volumeStep.get().intValue() / 100.0F);
   }

   private static boolean inside(float[] var0, float var1, float var2) {
      return var0[2] > 0.0F && var1 >= var0[0] && var2 >= var0[1] && var1 <= var0[0] + var0[2] && var2 <= var0[1] + var0[3];
   }

   private static void refreshArt() {
      int var0 = SpotifyLink.coverVersion;
      if (var0 != artVersion) {
         artVersion = var0;
         byte[] var1 = SpotifyLink.cover;
         if (var1 != null) {
            try {
               AlbumArt var2 = AlbumArt.decode(var1, 128);
               if (var2 == null) {
                  return;
               }

               ByteBuffer var3 = MemoryUtil.memAlloc(var2.byteSize());

               try {
                  var2.copyTo(var3);
                  var3.flip();
                  CardTexture var4 = CardTexture.fromPixels(var3, var2.size());
                  if (art != null) {
                     art.release();
                  }

                  art = var4;
               } finally {
                  MemoryUtil.memFree(var3);
               }
            } catch (LinkageError | RuntimeException var9) {
            }
         }
      }
   }

   private static void tri(DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      Smooth.polygon(var0, new float[]{var1, var2, var3, var4, var5, var6, var5, var6}, var7);
   }

   private static void skipIcon(DrawContext var0, float var1, float var2, boolean var3, int var4) {
      if (var3) {
         tri(var0, var1 - 3.5F, var2 - 4.0F, var1 - 3.5F, var2 + 4.0F, var1 + 2.5F, var2, var4);
         Smooth.rect(var0, Math.round(var1 + 2.5F), Math.round(var2 - 4.0F), 2, 8, 0, var4);
      } else {
         tri(var0, var1 + 3.5F, var2 - 4.0F, var1 + 3.5F, var2 + 4.0F, var1 - 2.5F, var2, var4);
         Smooth.rect(var0, Math.round(var1 - 4.5F), Math.round(var2 - 4.0F), 2, 8, 0, var4);
      }
   }

   private static void shuffleIcon(DrawContext var0, float var1, float var2, int var3) {
      line(var0, var1 - 5.0F, var2 - 3.0F, var1 + 3.0F, var2 + 3.0F, var3);
      line(var0, var1 - 5.0F, var2 + 3.0F, var1 + 3.0F, var2 - 3.0F, var3);
      tri(var0, var1 + 2.0F, var2 - 5.0F, var1 + 2.0F, var2 - 1.0F, var1 + 5.5F, var2 - 3.0F, var3);
      tri(var0, var1 + 2.0F, var2 + 1.0F, var1 + 2.0F, var2 + 5.0F, var1 + 5.5F, var2 + 3.0F, var3);
   }

   private static void repeatIcon(DrawContext var0, float var1, float var2, int var3, boolean var4) {
      Smooth.outline(var0, Math.round(var1 - 5.0F), Math.round(var2 - 3.5F), 10, 7, 2, var3);
      tri(var0, var1 + 0.5F, var2 - 6.0F, var1 + 0.5F, var2 - 1.0F, var1 + 3.5F, var2 - 3.5F, var3);
      if (var4) {
         Smooth.circle(var0, Math.round(var1 + 5.0F), Math.round(var2 - 5.0F), 2, var3);
      }
   }

   private static void speaker(DrawContext var0, float var1, float var2, int var3) {
      Smooth.rect(var0, Math.round(var1 - 3.0F), Math.round(var2 - 1.5F), 2, 3, 0, var3);
      Smooth.polygon(var0, new float[]{var1 - 1.5F, var2 - 1.5F, var1 + 1.5F, var2 - 4.0F, var1 + 1.5F, var2 + 4.0F, var1 - 1.5F, var2 + 1.5F}, var3);
   }

   private static void note(DrawContext var0, float var1, float var2, int var3) {
      Smooth.circle(var0, Math.round(var1 - 3.0F), Math.round(var2 + 3.0F), 3, var3);
      Smooth.rect(var0, Math.round(var1 - 1.0F), Math.round(var2 - 7.0F), 1, 10, 0, var3);
      Smooth.rect(var0, Math.round(var1 - 1.0F), Math.round(var2 - 7.0F), 5, 2, 0, var3);
   }

   private static void bars(DrawContext var0, float var1, float var2, int var3, boolean var4) {
      long var5 = System.currentTimeMillis();

      for (int var7 = 0; var7 < 4; var7++) {
         float var8 = var4 ? 2.0F + 6.0F * (0.5F + 0.5F * (float)Math.sin(var5 / 170.0 + var7 * 1.7)) : 2.0F;
         Smooth.rect(var0, Math.round(var1 + var7 * 2.5F), Math.round(var2 + 8.0F - var8), 1, Math.max(1, Math.round(var8)), 0, var3);
      }
   }

   private static void line(DrawContext var0, float var1, float var2, float var3, float var4, int var5) {
      float var6 = var3 - var1;
      float var7 = var4 - var2;
      float var8 = (float)Math.sqrt(var6 * var6 + var7 * var7);
      if (var8 != 0.0F) {
         float var9 = -var7 / var8 * 0.65F;
         float var10 = var6 / var8 * 0.65F;
         Smooth.polygon(var0, new float[]{var1 + var9, var2 + var10, var3 + var9, var4 + var10, var3 - var9, var4 - var10, var1 - var9, var2 - var10}, var5);
      }
   }

   private static String fit(String var0, String var1, float var2, float var3) {
      if (var0 == null) {
         return "";
      } else if (ScWidgets.width(var0, var1, var2, 0.0F) <= var3) {
         return var0;
      } else {
         String var4 = var0;

         while (var4.length() > 1 && ScWidgets.width(var4 + "...", var1, var2, 0.0F) > var3) {
            var4 = var4.substring(0, var4.length() - 1);
         }

         return var4.strip() + "...";
      }
   }

   private static String time(long var0) {
      long var2 = Math.max(0L, var0 / 1000L);
      return String.format(Locale.ROOT, "%d:%02d", var2 / 60L, var2 % 60L);
   }

   private static int dim(int var0, boolean var1) {
      return var1 ? alpha(var0, 0.55F) : alpha(var0, 0.22F);
   }

   static int color(Setting<Color> var0) {
      return ((Color)var0.get()).packed();
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24;
      return Math.round(var2 * Math.max(0.0F, Math.min(1.0F, var1))) << 24 | var0 & 16777215;
   }

   private record Layout(float lyricY, float progressY, float controlsY, float height) {
   }
}
