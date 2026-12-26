package dev.sober.gui;

import dev.sober.SoberClient;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_10799;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;

final class SharpTexture {
   private static final float STEP = 0.84F;
   private final Identifier source;
   private final String key;
   private final Map<Integer, Identifier> levels = new HashMap<>();
   private final Map<Integer, int[]> sizes = new HashMap<>();
   private NativeImage image;
   private boolean failed;

   SharpTexture(String var1) {
      this.source = Identifier.of("sober", var1);
      this.key = var1.replace('/', '_').replace(".png", "");
   }

   private boolean load() {
      if (this.image != null) {
         return true;
      } else if (this.failed) {
         return false;
      } else {
         try {
            boolean var2;
            try (InputStream var1 = MinecraftClient.getInstance().getResourceManager().open(this.source)) {
               this.image = NativeImage.read(var1);
               var2 = true;
            }

            return var2;
         } catch (Exception var6) {
            this.failed = true;
            SoberClient.LOG.error("Could not load {}", this.source, var6);
            return false;
         }
      }
   }

   float aspect() {
      return this.load() ? (float)this.image.getHeight() / this.image.getWidth() : 1.0F;
   }

   void draw(DrawContext var1, float var2, float var3, float var4, float var5, int var6) {
      this.draw(var1, var2, var3, var4, var5, var4, var6);
   }

   void draw(DrawContext var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      if (var7 >>> 24 != 0 && !(var4 <= 0.0F) && !(var5 <= 0.0F) && this.load()) {
         dev.sober.compat.Matriz2D var8 = dev.sober.compat.Matriz2D.of(var1);
         float var9 = (float)Math.sqrt(var8.m00() * var8.m00() + var8.m01() * var8.m01());
         float var10 = var6 * var9 * (int)MinecraftClient.getInstance().getWindow().getScaleFactor();
         int var11 = var10 >= this.image.getWidth() ? 0 : Math.max(0, (int)Math.floor(Math.log(var10 / this.image.getWidth()) / Math.log(0.84F)));
         Identifier var12 = this.levels.get(var11);
         if (var12 == null) {
            var12 = this.create(var11);
         }

         int[] var13 = this.sizes.get(var11);
         var8.pushMatrix();
         var8.translate(var2, var3);
         var8.scale(var4 / var13[0], var5 / var13[1]);
         dev.sober.compat.Gui2D.textura(var1, var12, 0, 0, 0.0F, 0.0F, var13[0], var13[1], var13[0], var13[1], var13[0], var13[1], var7);
         var8.popMatrix();
      }
   }

   private Identifier create(int var1) {
      int var2 = Math.max(1, Math.round(this.image.getWidth() * (float)Math.pow(0.84F, var1)));
      int var3 = Math.max(1, Math.round(this.image.getHeight() * (float)Math.pow(0.84F, var1)));
      NativeImage var4;
      if (var1 == 0) {
         var4 = new NativeImage(this.image.getWidth(), this.image.getHeight(), false);
         var4.copyFrom(this.image);
         var2 = this.image.getWidth();
         var3 = this.image.getHeight();
      } else {
         var4 = downscale(this.image, var2, var3);
      }

      Identifier var5 = Identifier.of("sober", "dynamic/" + this.key + "_" + var1);
      Smooth.register(var5, var4);
      this.levels.put(var1, var5);
      this.sizes.put(var1, new int[]{var2, var3});
      return var5;
   }

   static NativeImage downscale(NativeImage var0, int var1, int var2) {
      int var3 = var0.getWidth();
      int var4 = var0.getHeight();
      float var5 = (float)var3 / var1;
      float var6 = (float)var4 / var2;
      NativeImage var7 = new NativeImage(var1, var2, false);

      for (int var8 = 0; var8 < var2; var8++) {
         float var9 = var8 * var6;
         float var10 = var9 + var6;

         for (int var11 = 0; var11 < var1; var11++) {
            float var12 = var11 * var5;
            float var13 = var12 + var5;
            double var14 = 0.0;
            double var16 = 0.0;
            double var18 = 0.0;
            double var20 = 0.0;
            double var22 = 0.0;

            for (int var24 = (int)var9; var24 < Math.min(var4, (int)Math.ceil(var10)); var24++) {
               float var25 = Math.min(var10, (float)(var24 + 1)) - Math.max(var9, (float)var24);

               for (int var26 = (int)var12; var26 < Math.min(var3, (int)Math.ceil(var13)); var26++) {
                  float var27 = var25 * (Math.min(var13, (float)(var26 + 1)) - Math.max(var12, (float)var26));
                  int var28 = dev.sober.compat.Imagem.lerArgb(var0, var26, var24);
                  double var29 = (var28 >>> 24) / 255.0 * var27;
                  var14 += var29;
                  var16 += (var28 >> 16 & 0xFF) * var29;
                  var18 += (var28 >> 8 & 0xFF) * var29;
                  var20 += (var28 & 0xFF) * var29;
                  var22 += var27;
               }
            }

            if (!(var14 <= 0.0) && !(var22 <= 0.0)) {
               int var31 = (int)Math.round(Math.min(1.0, var14 / var22) * 255.0);
               dev.sober.compat.Imagem.gravarArgb(var7, 
                  var11, var8, var31 << 24 | (int)Math.round(var16 / var14) << 16 | (int)Math.round(var18 / var14) << 8 | (int)Math.round(var20 / var14)
               );
            } else {
               dev.sober.compat.Imagem.gravarArgb(var7, var11, var8, 0);
            }
         }
      }

      return var7;
   }
}
