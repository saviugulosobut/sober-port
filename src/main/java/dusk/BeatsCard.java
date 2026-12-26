package dusk;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryUtil;

final class BeatsCard {
   static final int MARGIN = 12;
   static final int PAD = 7;
   static final int ART = 40;
   static final int HEIGHT = 54;
   static final int ROW = 11;
   static final int RADIUS = 11;
   static final int SPOTIFY_GREEN = 1947988;
   private static final NvgCanvas card = new NvgCanvas("card");
   private static final NvgCanvas lyric = new NvgCanvas("lyric");
   private static final NVGColor ca = NVGColor.create();
   private static final NVGColor cb = NVGColor.create();
   private static final NVGPaint paint = NVGPaint.create();
   private static final float[] bounds = new float[4];
   private static NowPlaying.Art shownArt;
   private static int artImage;
   private static long artAt;
   private static String shownKey = "";
   private static long keyAt;
   private static String shownLine = "";
   private static long lineAt;
   private static boolean glassOn;

   private BeatsCard() {
   }

   static boolean draw(DrawContext var0, MinecraftClient var1) {
      if (!NvgCanvas.available()) {
         return false;
      } else {
         NowPlaying var2 = StreamHud.media;
         NowPlaying.Track var3 = var2.current;
         List var4 = var2.history;
         int var5 = var0.getScaledWindowWidth();
         int var6 = var0.getScaledWindowHeight();
         int var7 = Math.min(var5 - 10, 236);
         if (var7 < 150) {
            return true;
         } else {
            int var8 = StreamHud.player.recent.get() && var3 != null ? Math.min(3, var4.size()) : 0;
            int var9 = var8 == 0 ? 0 : 5 + var8 * 11 + 8;
            int var10 = 5 + (var5 - var7 - 10) * StreamHud.player.x.get() / 100;
            int var11 = 4 + Math.max(0, var6 - 54 - 8 - var9) * StreamHud.player.y.get() / 100;
            dev.sober.compat.Matriz2D var12 = dev.sober.compat.Matriz2D.of(var0);
            var12.pushMatrix();

            try {
               var12.translate(var10, var11);
               glassOn = StreamHud.glass.draw(var0, 0, var7, 54, 255) != 255;
            } finally {
               var12.popMatrix();
            }

            float var13 = Math.max(1, (int)var1.getWindow().getScaleFactor());
            int var14 = var7 + 24;
            int var15 = 54 + var9 + 24;
            if (card.render(
               Math.round(var14 * var13), Math.round(var15 * var13), var13, (var5x, var7x, var8x) -> paintCard(var5x, var7, var8, var3, var4, var2)
            )) {
               card.draw(var0, var10 - 12, var11 - 12, var14, var15);
            }

            drawLyrics(var0, var1, var2, var3, var5, var6, var11, 54 + var9, var13);
            return true;
         }
      }
   }

   private static void paintCard(long var0, int var2, int var3, NowPlaying.Track var4, List<String> var5, NowPlaying var6) {
      long var7 = System.nanoTime();
      float var9 = 12.0F;
      float var10 = 12.0F;
      NowPlaying.Art var11 = var6.art;
      if (var11 != null && (var4 == null || !var11.key().equals(var4.key()))) {
         var11 = null;
      }

      updateArt(var0, var11, var7);
      int var12 = var11 != null ? var11.accent() : 1947988;
      String var13 = var4 == null ? "" : var4.key();
      if (!var13.equals(shownKey)) {
         shownKey = var13;
         keyAt = var7;
      }

      shadow(var0, var9, var10, var2, 54.0F, 11.0F, 0.5F);
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgRoundedRect(var0, var9, var10, var2, 54.0F, 11.0F);
      NanoVG.nvgFillColor(var0, rgba(ca, 920592, glassOn ? 0.4F : 0.86F));
      NanoVG.nvgFill(var0);
      NanoVG.nvgLinearGradient(var0, var9, 0.0F, var9 + var2 * 0.8F, 0.0F, rgba(ca, var12, 0.24F), rgba(cb, var12, 0.0F), paint);
      NanoVG.nvgFillPaint(var0, paint);
      NanoVG.nvgFill(var0);
      NanoVG.nvgLinearGradient(var0, 0.0F, var10, 0.0F, var10 + 32.4F, white(ca, 0.085F), white(cb, 0.0F), paint);
      NanoVG.nvgFillPaint(var0, paint);
      NanoVG.nvgFill(var0);
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgRoundedRect(var0, var9 + 0.5F, var10 + 0.5F, var2 - 1.0F, 53.0F, 10.5F);
      NanoVG.nvgStrokeWidth(var0, 1.0F);
      NanoVG.nvgStrokeColor(var0, white(ca, 0.12F));
      NanoVG.nvgStroke(var0);
      float var14 = var9 + 7.0F;
      float var15 = var10 + 7.0F;
      float var16 = artImage == 0 ? 0.0F : ease((float)(var7 - artAt) / 2.6E8F);
      if (var16 < 1.0F) {
         placeholder(var0, var14, var15, var12);
      }

      if (artImage != 0) {
         NanoVG.nvgImagePattern(var0, var14, var15, 40.0F, 40.0F, 0.0F, artImage, var16, paint);
         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRect(var0, var14, var15, 40.0F, 40.0F, 7.0F);
         NanoVG.nvgFillPaint(var0, paint);
         NanoVG.nvgFill(var0);
      }

      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgRoundedRect(var0, var14 + 0.5F, var15 + 0.5F, 39.0F, 39.0F, 6.5F);
      NanoVG.nvgStrokeColor(var0, white(ca, 0.1F));
      NanoVG.nvgStroke(var0);
      float var17 = var14 + 40.0F + 9.0F;
      float var18 = var9 + var2 - 7.0F;
      String var19 = var4 == null ? "Spotify" : var4.title();
      String var20 = var4 == null ? var6.status : var4.artist();
      NvgCanvas.needCjk(var19);
      NvgCanvas.needCjk(var20);
      float var21 = ease((float)(var7 - keyAt) / 3.0E8F);
      float var22 = (1.0F - var21) * 3.0F;
      NanoVG.nvgTextAlign(var0, 9);
      NanoVG.nvgFontBlur(var0, 0.0F);
      NanoVG.nvgFontFaceId(var0, NvgCanvas.sansBold);
      NanoVG.nvgFontSize(var0, 11.5F);
      NanoVG.nvgFillColor(var0, white(ca, 0.97F * var21));
      marquee(var0, var19, var17, var10 + 8.0F + var22, var18 - (var4 == null ? 0.0F : 19.0F) - var17, var7);
      NanoVG.nvgFontFaceId(var0, NvgCanvas.sans);
      NanoVG.nvgFontSize(var0, 9.5F);
      NanoVG.nvgFillColor(var0, white(ca, 0.62F * var21));
      NanoVG.nvgText(var0, var17, var10 + 21.5F + var22, ellipsize(var0, var20, var18 - var17));
      if (var4 != null) {
         boolean var23 = var4.playing();
         long var24 = var4.time();
         long var26 = var4.duration();
         equalizer(var0, var18 - 12.6F, var10 + 18.0F, var12, var23, var7);
         NanoVG.nvgFontFaceId(var0, NvgCanvas.mono);
         NanoVG.nvgFontSize(var0, 7.5F);
         NanoVG.nvgFillColor(var0, white(ca, 0.52F));
         NanoVG.nvgTextAlign(var0, 9);
         NanoVG.nvgText(var0, var17, var10 + 33.0F, StreamHud.clock(var24));
         NanoVG.nvgTextAlign(var0, 12);
         NanoVG.nvgText(var0, var18, var10 + 33.0F, var26 > 0L ? StreamHud.clock(var26) : "--:--");
         float var28 = var10 + 43.0F;
         float var29 = var18 - var17;
         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRect(var0, var17, var28, var29, 3.0F, 1.5F);
         NanoVG.nvgFillColor(var0, white(ca, 0.16F));
         NanoVG.nvgFill(var0);
         if (var26 > 0L) {
            float var30 = Math.max(0.0F, Math.min(1.0F, (float)var24 / (float)var26));
            float var31 = Math.max(3.0F, var29 * var30);
            NanoVG.nvgBeginPath(var0);
            NanoVG.nvgRoundedRect(var0, var17, var28, var31, 3.0F, 1.5F);
            NanoVG.nvgLinearGradient(var0, var17, 0.0F, var17 + var31, 0.0F, rgba(ca, var12, 0.7F), rgba(cb, var12, 1.0F), paint);
            NanoVG.nvgFillPaint(var0, paint);
            NanoVG.nvgFill(var0);
            float var32 = var17 + var31;
            NanoVG.nvgBoxGradient(
               var0, var32 - 3.0F, var28 - 1.5F, 6.0F, 6.0F, 3.0F, 5.0F, rgba(ca, var12, var23 ? 0.55F : 0.25F), rgba(cb, var12, 0.0F), paint
            );
            NanoVG.nvgBeginPath(var0);
            NanoVG.nvgCircle(var0, var32, var28 + 1.5F, 8.0F);
            NanoVG.nvgFillPaint(var0, paint);
            NanoVG.nvgFill(var0);
            NanoVG.nvgBeginPath(var0);
            NanoVG.nvgCircle(var0, var32, var28 + 1.5F, 3.1F);
            NanoVG.nvgFillColor(var0, white(ca, 0.97F));
            NanoVG.nvgFill(var0);
         }
      }

      if (var3 > 0) {
         float var34 = var10 + 54.0F + 5.0F;
         float var35 = var3 * 11 + 8.0F;
         shadow(var0, var9, var34, var2, var35, 8.0F, 0.32F);
         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRect(var0, var9, var34, var2, var35, 8.0F);
         NanoVG.nvgFillColor(var0, rgba(ca, 920592, 0.82F));
         NanoVG.nvgFill(var0);
         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRect(var0, var9 + 0.5F, var34 + 0.5F, var2 - 1.0F, var35 - 1.0F, 7.5F);
         NanoVG.nvgStrokeColor(var0, white(ca, 0.08F));
         NanoVG.nvgStroke(var0);
         NanoVG.nvgTextAlign(var0, 9);

         for (int var25 = 0; var25 < var3; var25++) {
            String[] var36 = ((String)var5.get(var25)).split("\n", 2);
            String var27 = var36[0];
            String var37 = var36.length > 1 ? var36[1] : var36[0];
            NvgCanvas.needCjk(var37);
            NvgCanvas.needCjk(var27);
            float var38 = var34 + 4.5F + var25 * 11;
            NanoVG.nvgFontFaceId(var0, NvgCanvas.mono);
            NanoVG.nvgFontSize(var0, 7.0F);
            NanoVG.nvgFillColor(var0, rgba(ca, var12, 0.75F));
            NanoVG.nvgText(var0, var9 + 9.0F, var38 + 1.6F, Integer.toString(var25 + 1));
            float var39 = var9 + 20.0F;
            float var40 = var9 + var2 - 9.0F - var39;
            NanoVG.nvgFontFaceId(var0, NvgCanvas.sans);
            NanoVG.nvgFontSize(var0, 8.5F);
            NanoVG.nvgFillColor(var0, white(ca, 0.8F));
            String var41 = ellipsize(var0, var37, var40 * (var27.isBlank() ? 1.0F : 0.62F));
            float var33 = NanoVG.nvgText(var0, var39, var38, var41) - var39;
            if (!var27.isBlank() && var40 - var33 > 18.0F) {
               NanoVG.nvgFillColor(var0, white(ca, 0.42F));
               NanoVG.nvgText(var0, var39 + var33, var38, ellipsize(var0, "  ·  " + var27, var40 - var33));
            }
         }
      }
   }

   private static void updateArt(long var0, NowPlaying.Art var2, long var3) {
      if (var2 != shownArt) {
         if (artImage != 0) {
            NanoVG.nvgDeleteImage(var0, artImage);
            artImage = 0;
         }

         shownArt = var2;
         if (var2 != null) {
            ByteBuffer var5 = MemoryUtil.memAlloc(var2.rgba().length);

            try {
               var5.put(var2.rgba()).flip();
               artImage = Math.max(0, NanoVG.nvgCreateImageRGBA(var0, var2.size(), var2.size(), 1, var5));
            } finally {
               MemoryUtil.memFree(var5);
            }

            artAt = var3;
         }
      }
   }

   private static void placeholder(long var0, float var2, float var3, int var4) {
      NanoVG.nvgLinearGradient(var0, var2, var3, var2 + 40.0F, var3 + 40.0F, rgba(ca, var4, 0.55F), rgba(cb, 1315868, 0.95F), paint);
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgRoundedRect(var0, var2, var3, 40.0F, 40.0F, 7.0F);
      NanoVG.nvgFillPaint(var0, paint);
      NanoVG.nvgFill(var0);
      NanoVG.nvgFillColor(var0, white(ca, 0.88F));
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgEllipse(var0, var2 + 16.5F, var3 + 27.0F, 4.6F, 3.6F);
      NanoVG.nvgFill(var0);
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgRect(var0, var2 + 19.6F, var3 + 11.5F, 1.8F, 15.5F);
      NanoVG.nvgFill(var0);
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgMoveTo(var0, var2 + 19.6F, var3 + 11.5F);
      NanoVG.nvgLineTo(var0, var2 + 27.5F, var3 + 14.5F);
      NanoVG.nvgLineTo(var0, var2 + 27.5F, var3 + 18.0F);
      NanoVG.nvgLineTo(var0, var2 + 21.4F, var3 + 15.6F);
      NanoVG.nvgClosePath(var0);
      NanoVG.nvgFill(var0);
   }

   private static void equalizer(long var0, float var2, float var3, int var4, boolean var5, long var6) {
      double var8 = var6 / 1000000.0;
      NanoVG.nvgFillColor(var0, rgba(ca, var4, var5 ? 1.0F : 0.5F));

      for (int var10 = 0; var10 < 4; var10++) {
         float var11;
         if (var5) {
            double var12 = (0.5 + 0.5 * Math.sin(var8 * 0.0086 + var10 * 1.7)) * (0.62 + 0.38 * Math.sin(var8 * 0.0033 + var10 * 2.3));
            var11 = 2.5F + 7.0F * (float)Math.max(0.0, var12);
         } else {
            var11 = var10 % 2 == 0 ? 2.5F : 4.0F;
         }

         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRect(var0, var2 + var10 * 3.4F, var3 - var11, 2.1F, var11, 1.05F);
         NanoVG.nvgFill(var0);
      }
   }

   private static void shadow(long var0, float var2, float var3, float var4, float var5, float var6, float var7) {
      NanoVG.nvgBoxGradient(var0, var2, var3 + 2.5F, var4, var5, var6 + 2.0F, 11.0F, rgba(ca, 0, var7), rgba(cb, 0, 0.0F), paint);
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgRect(var0, var2 - 12.0F, var3 - 12.0F, var4 + 24.0F, var5 + 24.0F);
      NanoVG.nvgRoundedRect(var0, var2, var3, var4, var5, var6);
      NanoVG.nvgPathWinding(var0, 2);
      NanoVG.nvgFillPaint(var0, paint);
      NanoVG.nvgFill(var0);
   }

   private static void marquee(long var0, String var2, float var3, float var4, float var5, long var6) {
      float var8 = NanoVG.nvgTextBounds(var0, 0.0F, 0.0F, var2, bounds);
      if (var8 <= var5) {
         NanoVG.nvgText(var0, var3, var4, var2);
      } else {
         float var9 = 30.0F;
         float var10 = var8 + var9;
         double var11 = 22.0;
         double var13 = 2.4;
         double var15 = var13 + var10 / var11;
         double var17 = (var6 - keyAt) / 1.0E9 % var15;
         float var19 = var17 < var13 ? 0.0F : (float)((var17 - var13) * var11);
         NanoVG.nvgSave(var0);
         NanoVG.nvgIntersectScissor(var0, var3, var4 - 3.0F, var5, 18.0F);
         NanoVG.nvgText(var0, var3 - var19, var4, var2);
         NanoVG.nvgText(var0, var3 - var19 + var10, var4, var2);
         NanoVG.nvgRestore(var0);
      }
   }

   private static String ellipsize(long var0, String var2, float var3) {
      if (var2 != null && !var2.isEmpty() && !(var3 <= 0.0F)) {
         if (NanoVG.nvgTextBounds(var0, 0.0F, 0.0F, var2, bounds) <= var3) {
            return var2;
         } else {
            int var4 = 0;
            int var5 = var2.length();

            while (var4 < var5) {
               int var6 = (var4 + var5 + 1) / 2;
               if (NanoVG.nvgTextBounds(var0, 0.0F, 0.0F, cut(var2, var6) + "…", bounds) <= var3) {
                  var4 = var6;
               } else {
                  var5 = var6 - 1;
               }
            }

            return var4 == 0 ? "…" : cut(var2, var4).stripTrailing() + "…";
         }
      } else {
         return "";
      }
   }

   private static String cut(String var0, int var1) {
      if (var1 > 0 && var1 < var0.length() && Character.isHighSurrogate(var0.charAt(var1 - 1))) {
         var1--;
      }

      return var0.substring(0, var1);
   }

   private static void drawLyrics(
      DrawContext var0, MinecraftClient var1, NowPlaying var2, NowPlaying.Track var3, int var4, int var5, int var6, int var7, float var8
   ) {
      NowPlaying.Words var9 = var2.words;
      if (StreamHud.player.sky.get() && var3 != null && var9 != null && var9.key().equals(var3.key())) {
         Entry var10 = var9.lines().floorEntry(var3.time() + StreamHud.player.sync.get().intValue());
         if (var10 != null && !((String)var10.getValue()).isBlank()) {
            Camera var11 = var1.gameRenderer.getCamera();
            double var12 = Math.toRadians(var11.getYaw());
            Vec3d var14 = var11.method_71156()
               .add(-80.0 * Math.sin(var12), 80.0 * Math.tan(Math.toRadians(StreamHud.player.elevation.get().intValue())), 80.0 * Math.cos(var12));
            Vec3d var15 = var1.gameRenderer.method_70778(var14);
            if (var15.getZ() >= -1.0 && var15.getZ() < 1.0 && Math.abs(var15.getY()) < 1.0) {
               int var16 = (int)((1.0 - var15.getY()) * var5 / 2.0);
               if (var16 > var6 - 16 && var16 < var6 + var7 + 14) {
                  var16 = var6 + var7 + 18;
               }

               String var17 = (String)var10.getValue();
               if (!var17.equals(shownLine)) {
                  shownLine = var17;
                  lineAt = System.nanoTime();
               }

               byte var18 = 36;
               if (lyric.render(Math.round(var4 * var8), Math.round(var18 * var8), var8, (var1x, var3x, var4x) -> paintLyric(var1x, var17, var3x, var4x))) {
                  lyric.draw(var0, 0.0F, var16 - var18 / 2.0F, var4, var18);
               }
            }
         }
      }
   }

   private static void paintLyric(long var0, String var2, float var3, float var4) {
      NvgCanvas.needCjk(var2);
      float var5 = ease((float)(System.nanoTime() - lineAt) / 2.4E8F);
      NanoVG.nvgFontFaceId(var0, NvgCanvas.sansBold);
      NanoVG.nvgFontSize(var0, 12.0F);
      float var6 = Math.max(1.0F, NanoVG.nvgTextBounds(var0, 0.0F, 0.0F, var2, bounds));
      float var7 = 12.0F * Math.max(0.85F, Math.min(1.45F, (var3 - 22.0F) / var6));
      NanoVG.nvgFontSize(var0, var7);
      String var8 = ellipsize(var0, var2, var3 - 18.0F);
      float var9 = var3 / 2.0F;
      float var10 = var4 / 2.0F + (1.0F - var5) * 4.0F;
      NanoVG.nvgTextAlign(var0, 18);
      NanoVG.nvgFontBlur(var0, 6.0F);
      NanoVG.nvgFillColor(var0, rgba(ca, 0, 0.7F * var5));
      NanoVG.nvgText(var0, var9, var10 + 1.0F, var8);
      NanoVG.nvgFontBlur(var0, 0.0F);
      NanoVG.nvgFillColor(var0, white(ca, 0.97F * var5));
      NanoVG.nvgText(var0, var9, var10, var8);
   }

   private static float ease(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return 1.0F - (1.0F - var0) * (1.0F - var0) * (1.0F - var0);
   }

   private static NVGColor rgba(NVGColor var0, int var1, float var2) {
      return NanoVG.nvgRGBAf((var1 >> 16 & 0xFF) / 255.0F, (var1 >> 8 & 0xFF) / 255.0F, (var1 & 0xFF) / 255.0F, Math.max(0.0F, Math.min(1.0F, var2)), var0);
   }

   private static NVGColor white(NVGColor var0, float var1) {
      return NanoVG.nvgRGBAf(1.0F, 1.0F, 1.0F, Math.max(0.0F, Math.min(1.0F, var1)), var0);
   }
}
