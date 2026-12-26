package dev.sober.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import dev.sober.SoberClient;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

public final class CrispText {
   private static final int PHASES = 4;
   private static final int PAD = 1;
   private static final int MAX_ATLASES = 24;
   private static final FontRenderContext RENDER = new FontRenderContext(null, true, true);
   private static final Map<String, Font> FONTS = new HashMap<>();
   private static final Map<String, CrispText.Atlas> ATLASES = new HashMap<>();
   private static final Map<String, CrispText.Atlas> METRICS = new HashMap<>();
   private static int counter;

   private CrispText() {
   }

   private static Font base(String var0) {
      return FONTS.computeIfAbsent(var0, var0x -> {
         try {
            Font var2;
            try (InputStream var1 = MinecraftClient.getInstance().getResourceManager().open(Identifier.of("sober", "font/" + var0x))) {
               var2 = Font.createFont(0, var1);
            }

            return var2;
         } catch (Exception var6) {
            SoberClient.LOG.warn("Could not load {} for crisp text", var0x, var6);
            return new Font("SansSerif", 1, 12);
         }
      });
   }

   private static CrispText.Atlas atlas(String var0, int var1, float var2) {
      String var3 = var0 + "|" + var1 + "|" + var2;
      CrispText.Atlas var4 = ATLASES.get(var3);
      if (var4 == null) {
         if (ATLASES.size() >= 24) {
            evict();
         }

         var4 = new CrispText.Atlas(base(var0).deriveFont((float)var1), var1, var2);
         ATLASES.put(var3, var4);
      }

      var4.used = System.currentTimeMillis();
      return var4;
   }

   private static void evict() {
      long var0 = System.currentTimeMillis();
      Iterator var2 = ATLASES.entrySet().iterator();

      while (var2.hasNext() && ATLASES.size() >= 24) {
         CrispText.Atlas var3 = (CrispText.Atlas)((Entry)var2.next()).getValue();
         if (var0 - var3.used >= 2000L) {
            var3.close();
            var2.remove();
         }
      }
   }

   private static CrispText.Atlas metrics(String var0, float var1) {
      return METRICS.computeIfAbsent(var0 + "|" + var1, var2 -> new CrispText.Atlas(base(var0).deriveFont(100.0F), 100, var1));
   }

   static boolean canDisplay(String var0, String var1) {
      var1 = "xuong-regular.ttf";
      return var0.isEmpty() || base(var1).canDisplayUpTo(var0) == -1;
   }

   private static float vanillaScale(float var0) {
      return var0 / 8.0F;
   }

   public static float width(String var0, String var1, float var2, float var3) {
      var1 = "xuong-regular.ttf";
      if (var0.isEmpty()) {
         return 0.0F;
      } else if (!canDisplay(var0, "xuong-regular.ttf")) {
         return MinecraftClient.getInstance().textRenderer.getWidth(var0) * vanillaScale(var2);
      } else {
         CrispText.Atlas var4 = metrics(var1, var3);
         float var5 = 0.0F;
         int var6 = 0;

         while (var6 < var0.length()) {
            int var7 = var0.codePointAt(var6);
            var5 += var4.advance(var7);
            var6 += Character.charCount(var7);
         }

         return var5 / 100.0F * var2;
      }
   }

   public static void draw(DrawContext var0, String var1, String var2, float var3, float var4, float var5, float var6, int var7) {
      var2 = "xuong-regular.ttf";
      if (!canDisplay(var1, "xuong-regular.ttf")) {
         if (!var1.isEmpty() && var7 >>> 24 != 0) {
            float var27 = vanillaScale(var5);
            Matrix3x2fStack var28 = var0.getMatrices();
            var28.pushMatrix();
            var28.translate(var3, var4 - 7.0F * var27);
            var28.scale(var27, var27);
            var0.drawText(MinecraftClient.getInstance().textRenderer, var1, 0, 0, var7, false);
            var28.popMatrix();
         }
      } else {
         if (!var1.isEmpty() && var7 >>> 24 != 0) {
            Matrix3x2fStack var8 = var0.getMatrices();
            float var9 = Smooth.pixelsPerUnit(var0);
            int var10 = Math.max(6, Math.round(var5 * var9));
            CrispText.Atlas var11 = atlas(var2, var10, var6);
            Window var12 = MinecraftClient.getInstance().getWindow();
            float var13 = (float)var12.getFramebufferHeight() / Math.max(1, var12.getScaledHeight());
            Vector2f var14 = var8.transformPosition(var3, var4, new Vector2f());
            float var15 = var14.x * var13;
            int var16 = Math.round(var14.y * var13);
            int var17 = var1.codePointCount(0, var1.length());
            CrispText.Glyph[] var18 = new CrispText.Glyph[var17];
            int[] var19 = new int[var17];
            float var20 = var15;
            int var21 = 0;

            for (int var22 = 0; var22 < var1.length(); var21++) {
               int var23 = var1.codePointAt(var22);
               var22 += Character.charCount(var23);
               int var24 = (int)Math.floor(var20);
               int var25 = Math.min(3, (int)((var20 - var24) * 4.0F));
               var18[var21] = var11.glyph(var23, var25);
               var19[var21] = var24;
               var20 += var11.advance(var23);
            }

            for (CrispText.Page var31 : var11.pages) {
               if (var31.dirty) {
                  var31.texture.upload();
                  var31.dirty = false;
               }
            }

            var8.pushMatrix();
            var8.identity();
            var8.scale(1.0F / var13, 1.0F / var13);

            for (int var30 = 0; var30 < var21; var30++) {
               CrispText.Glyph var32 = var18[var30];
               if (var32.page() >= 0) {
                  Identifier var33 = var11.pages.get(var32.page()).id;
                  var0.drawTexture(
                     RenderPipelines.GUI_TEXTURED,
                     var33,
                     var19[var30] + var32.left(),
                     var16 + var32.top(),
                     var32.u(),
                     var32.v(),
                     var32.w(),
                     var32.h(),
                     var32.w(),
                     var32.h(),
                     var11.size,
                     var11.size,
                     var7
                  );
               }
            }

            var8.popMatrix();
         }
      }
   }

   private static final class Atlas {
      final Font font;
      final int pixels;
      final int size;
      final float extra;
      final int[] boost = new int[256];
      final List<CrispText.Page> pages = new ArrayList<>();
      final Int2ObjectOpenHashMap<CrispText.Glyph> glyphs = new Int2ObjectOpenHashMap();
      final Int2FloatOpenHashMap advances = new Int2FloatOpenHashMap();
      int x;
      int y;
      int row;
      long used;

      Atlas(Font var1, int var2, float var3) {
         this.font = var1;
         this.pixels = var2;
         this.size = var2 <= 20 ? 256 : (var2 <= 48 ? 512 : 1024);
         this.extra = var3 * var2;
         double var4 = var2 <= 12 ? 0.6 : (var2 <= 24 ? 0.72 : (var2 <= 40 ? 0.84 : 1.0));

         for (int var6 = 0; var6 < 256; var6++) {
            this.boost[var6] = (int)Math.round(255.0 * Math.pow(var6 / 255.0, var4));
         }
      }

      float advance(int var1) {
         if (this.advances.containsKey(var1)) {
            return this.advances.get(var1);
         } else {
            GlyphVector var2 = this.font.createGlyphVector(CrispText.RENDER, Character.toChars(var1));
            float var3 = var2.getNumGlyphs() == 0 ? 0.0F : var2.getGlyphMetrics(0).getAdvance();
            this.advances.put(var1, var3 + this.extra);
            return var3 + this.extra;
         }
      }

      CrispText.Glyph glyph(int var1, int var2) {
         int var3 = var1 * 4 + var2;
         CrispText.Glyph var4 = (CrispText.Glyph)this.glyphs.get(var3);
         if (var4 != null) {
            return var4;
         } else {
            var4 = this.rasterize(var1, var2);
            this.glyphs.put(var3, var4);
            return var4;
         }
      }

      private CrispText.Glyph rasterize(int var1, int var2) {
         GlyphVector var3 = this.font.createGlyphVector(CrispText.RENDER, Character.toChars(var1));
         float var4 = var2 / 4.0F;
         Rectangle var5 = var3.getPixelBounds(CrispText.RENDER, var4, 0.0F);
         if (var5.width > 0 && var5.height > 0) {
            int var6 = var5.width + 2;
            int var7 = var5.height + 2;
            if (var6 <= this.size && var7 <= this.size) {
               BufferedImage var8 = new BufferedImage(var6, var7, 2);
               Graphics2D var9 = var8.createGraphics();
               var9.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
               var9.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
               var9.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
               var9.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
               var9.setColor(Color.WHITE);
               var9.drawGlyphVector(var3, var4 + 1.0F - var5.x, 1 - var5.y);
               var9.dispose();
               if (this.x + var6 > this.size) {
                  this.x = 0;
                  this.y = this.y + this.row;
                  this.row = 0;
               }

               if (this.pages.isEmpty() || this.y + var7 > this.size) {
                  this.pages.add(new CrispText.Page(Identifier.of("sober", "dynamic/crisp_atlas_" + CrispText.counter++), this.size));
                  this.x = 0;
                  this.y = 0;
                  this.row = 0;
               }

               CrispText.Page var10 = this.pages.get(this.pages.size() - 1);

               for (int var11 = 0; var11 < var7; var11++) {
                  for (int var12 = 0; var12 < var6; var12++) {
                     var10.image.setColorArgb(this.x + var12, this.y + var11, this.boost[var8.getRGB(var12, var11) >>> 24] << 24 | 16777215);
                  }
               }

               var10.dirty = true;
               CrispText.Glyph var13 = new CrispText.Glyph(this.pages.size() - 1, this.x, this.y, var6, var7, var5.x - 1, var5.y - 1);
               this.x += var6;
               this.row = Math.max(this.row, var7);
               return var13;
            } else {
               return new CrispText.Glyph(-1, 0, 0, 0, 0, 0, 0);
            }
         } else {
            return new CrispText.Glyph(-1, 0, 0, 0, 0, 0, 0);
         }
      }

      void close() {
         for (CrispText.Page var2 : this.pages) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(var2.id);
         }

         this.pages.clear();
      }
   }

   private record Glyph(int page, int u, int v, int w, int h, int left, int top) {
   }

   private static final class Page {
      final Identifier id;
      final NativeImage image;
      final CrispText.Texture texture;
      boolean dirty;

      Page(Identifier var1, int var2) {
         this.id = var1;
         this.image = new NativeImage(var2, var2, true);
         this.texture = new CrispText.Texture(var1, this.image);
         MinecraftClient.getInstance().getTextureManager().registerTexture(var1, this.texture);
      }
   }

   private static final class Texture extends NativeImageBackedTexture {
      Texture(Identifier var1, NativeImage var2) {
         super(var1::toString, var2);
      }

      @Override
      public GpuSampler getSampler() {
         return RenderSystem.getSamplerCache().get(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false);
      }
   }
}
