package dev.sober.gui;

import dev.sober.SoberClient;
import java.io.InputStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

final class ExactImage {
   private final Identifier source;
   private final String key;
   private NativeImage image;
   private boolean failed;
   private Identifier current;
   private int shownW;
   private int texW;
   private int texH;
   private static int instances;

   ExactImage(String var1) {
      this.source = Identifier.of("sober", var1);
      this.key = var1.replace('/', '_').replace(".png", "") + "_" + instances++;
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

   void draw(DrawContext var1, float var2, float var3, float var4, int var5) {
      if (var5 >>> 24 != 0 && !(var4 <= 0.0F) && this.load()) {
         Matrix3x2fStack var6 = var1.getMatrices();
         Window var7 = MinecraftClient.getInstance().getWindow();
         float var8 = (float)var7.getFramebufferHeight() / Math.max(1, var7.getScaledHeight());
         float var9 = (float)Math.sqrt(var6.m00() * var6.m00() + var6.m01() * var6.m01());
         int var10 = Math.max(1, Math.round(var4 * var9 * var8));
         int var11 = Math.max(1, Math.round((float)(var10 * this.image.getHeight()) / this.image.getWidth()));
         if (this.current == null || var10 != this.shownW) {
            this.rebuild(var10, var11);
         }

         Vector2f var12 = var6.transformPosition(var2, var3, new Vector2f());
         int var13 = Math.round(var12.x * var8);
         int var14 = Math.round(var12.y * var8);
         var6.pushMatrix();
         var6.identity();
         var6.scale(1.0F / var8, 1.0F / var8);
         var1.drawTexture(RenderPipelines.GUI_TEXTURED, this.current, var13, var14, 0.0F, 0.0F, var10, var11, this.texW, this.texH, this.texW, this.texH, var5);
         var6.popMatrix();
      }
   }

   private void rebuild(int var1, int var2) {
      NativeImage var3;
      if (var1 >= this.image.getWidth()) {
         var3 = new NativeImage(this.image.getWidth(), this.image.getHeight(), false);
         var3.copyFrom(this.image);
      } else {
         var3 = SharpTexture.downscale(this.image, var1, var2);
      }

      if (this.current != null) {
         MinecraftClient.getInstance().getTextureManager().destroyTexture(this.current);
      }

      this.current = Identifier.of("sober", "dynamic/exact_" + this.key + "_" + var1);
      Smooth.register(this.current, var3);
      this.shownW = var1;
      this.texW = var3.getWidth();
      this.texH = var3.getHeight();
   }
}
