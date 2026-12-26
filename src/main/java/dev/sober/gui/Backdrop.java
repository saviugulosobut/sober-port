package dev.sober.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.sober.SoberClient;
import java.util.OptionalInt;
import net.minecraft.class_10799;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import org.joml.Vector2f;

public final class Backdrop {
   private static final Identifier ID = Identifier.of("sober", "dynamic/backdrop");
   private static final Identifier ID_HEAVY = Identifier.of("sober", "dynamic/backdrop_heavy");
   private static final SimpleFramebuffer[] heavy = new SimpleFramebuffer[4];
   private static Backdrop.Texture heavyTexture;
   private static final Identifier ID_FROST = Identifier.of("sober", "dynamic/backdrop_frost");
   private static final SimpleFramebuffer[] frost = new SimpleFramebuffer[9];
   private static Backdrop.Texture frostTexture;
   private static Identifier drawId = ID;
   private static final float LENS = 0.94F;
   private static final int DOWN_STEPS = 2;
   private static final int UP_STEPS = 1;
   private static final RenderPipeline GLASS = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(Identifier.of("sober", "pipeline/liquid_glass"))
      .withFragmentShader(Identifier.of("sober", "core/liquid_glass"))
      .build();
   private static final RenderPipeline GLASS_DENSE = RenderPipeline.builder(new Snippet[]{class_10799.field_56864})
      .withLocation(Identifier.of("sober", "pipeline/liquid_glass_dense"))
      .withFragmentShader(Identifier.of("sober", "core/liquid_glass"))
      .withShaderDefine("YS_DENSE")
      .build();
   private static int glassState;
   private static final SimpleFramebuffer[] down = new SimpleFramebuffer[2];
   private static final SimpleFramebuffer[] up = new SimpleFramebuffer[1];
   private static final GuiBatch BATCH = new GuiBatch();
   private static Backdrop.Texture texture;
   private static boolean ready;
   private static boolean wanted;
   private static boolean broken;
   private static boolean menuRequested;
   private static int menuMisses;

   private Backdrop() {
   }

   public static void capture(MinecraftClient var0) {
      ready = false;
      wanted = !broken && Theme.liquidGlass() && var0.world != null && !var0.options.hudHidden;
   }

   private static boolean ensure() {
      if (!ready && wanted) {
         wanted = false;
         ready = chain(MinecraftClient.getInstance());
      }

      return ready;
   }

   public static boolean requestMenu(MinecraftClient var0) {
      if (!broken && menuMisses <= 5 && var0.world == null && Theme.liquidGlass() && glassReady()) {
         if (menuRequested) {
            menuMisses++;
         }

         if (texture == null && !chain(var0)) {
            return false;
         } else {
            menuRequested = true;
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean menuActive() {
      return menuRequested;
   }

   public static boolean captureMenu() {
      if (!menuRequested) {
         return false;
      } else {
         menuRequested = false;
         menuMisses = 0;
         MinecraftClient var0 = MinecraftClient.getInstance();
         if (var0.world != null) {
            return false;
         } else {
            chain(var0);
            return true;
         }
      }
   }

   private static boolean chain(MinecraftClient var0) {
      try {
         Framebuffer var1 = var0.getFramebuffer();
         if (var1 != null && var1.method_71639() != null) {
            GpuTextureView var2 = var1.method_71639();

            for (int var3 = 0; var3 < 2; var3++) {
               int var4 = var3 + 1;
               down[var3] = sized(down[var3], "Sober backdrop down " + var4, Math.max(1, var1.textureWidth >> var4), Math.max(1, var1.textureHeight >> var4));
               blit(var2, down[var3].method_71639());
               var2 = down[var3].method_71639();
            }

            SimpleFramebuffer var10 = down[1];

            for (int var11 = 0; var11 < 1; var11++) {
               int var5 = 1 - var11;
               up[var11] = sized(up[var11], "Sober backdrop up " + var5, Math.max(1, var1.textureWidth >> var5), Math.max(1, var1.textureHeight >> var5));
               blit(var2, up[var11].method_71639());
               var2 = up[var11].method_71639();
               var10 = up[var11];
            }

            if (texture == null) {
               texture = new Backdrop.Texture();
               texture.use(var10.method_30277(), var10.method_71639());
               var0.getTextureManager().registerTexture(ID, texture);
            }

            texture.use(var10.method_30277(), var10.method_71639());
            GpuTextureView var12 = down[1].method_71639();
            int[] var13 = new int[]{3, 4, 3, 2};

            for (int var6 = 0; var6 < 4; var6++) {
               heavy[var6] = sized(
                  heavy[var6], "Sober backdrop heavy " + var6, Math.max(1, var1.textureWidth >> var13[var6]), Math.max(1, var1.textureHeight >> var13[var6])
               );
               blit(var12, heavy[var6].method_71639());
               var12 = heavy[var6].method_71639();
            }

            if (heavyTexture == null) {
               heavyTexture = new Backdrop.Texture();
               heavyTexture.use(heavy[3].method_30277(), heavy[3].method_71639());
               var0.getTextureManager().registerTexture(ID_HEAVY, heavyTexture);
            }

            heavyTexture.use(heavy[3].method_30277(), heavy[3].method_71639());
            GpuTextureView var14 = down[1].method_71639();
            int[] var7 = new int[]{3, 4, 5, 6, 6, 5, 4, 3, 2};

            for (int var8 = 0; var8 < var7.length; var8++) {
               frost[var8] = sized(
                  frost[var8], "Sober backdrop frost " + var8, Math.max(1, var1.textureWidth >> var7[var8]), Math.max(1, var1.textureHeight >> var7[var8])
               );
               blit(var14, frost[var8].method_71639());
               var14 = frost[var8].method_71639();
            }

            SimpleFramebuffer var15 = frost[var7.length - 1];
            if (frostTexture == null) {
               frostTexture = new Backdrop.Texture();
               frostTexture.use(var15.method_30277(), var15.method_71639());
               var0.getTextureManager().registerTexture(ID_FROST, frostTexture);
            }

            frostTexture.use(var15.method_30277(), var15.method_71639());
            return true;
         } else {
            return false;
         }
      } catch (RuntimeException var9) {
         broken = true;
         SoberClient.LOG.warn("Liquid Glass backdrop is not available on this system, the glass stays plain", var9);
         return false;
      }
   }

   private static SimpleFramebuffer sized(SimpleFramebuffer var0, String var1, int var2, int var3) {
      if (var0 == null) {
         return new SimpleFramebuffer(var1, var2, var3, false);
      } else {
         if (var0.textureWidth != var2 || var0.textureHeight != var3) {
            var0.method_1234(var2, var3);
         }

         return var0;
      }
   }

   private static void blit(GpuTextureView var0, GpuTextureView var1) {
      RenderPass var2 = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Sober backdrop", var1, OptionalInt.empty());

      try {
         var2.setPipeline(class_10799.field_57928);
         RenderSystem.bindDefaultUniforms(var2);
         var2.bindTexture("InSampler", var0, RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
         var2.draw(0, 3);
      } catch (Throwable var6) {
         if (var2 != null) {
            try {
               var2.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (var2 != null) {
         var2.close();
      }
   }

   private static boolean glassReady() {
      if (glassState == 0) {
         try {
            glassState = RenderSystem.getDevice().precompilePipeline(GLASS).isValid() && RenderSystem.getDevice().precompilePipeline(GLASS_DENSE).isValid()
               ? 1
               : -1;
         } catch (RuntimeException var1) {
            glassState = -1;
         }

         if (glassState < 0) {
            SoberClient.LOG.warn("Liquid Glass shader is not available, using the classic glass");
         }
      }

      return glassState > 0;
   }

   public static boolean glass(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, float var7, int var8) {
      return glass(var0, var1, var2, var3, var4, var5, var6, var7, var8, false);
   }

   public static boolean glass(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, float var7, int var8, boolean var9) {
      boolean var10 = MinecraftClient.getInstance().world == null;
      if (var3 > 0 && var4 > 0 && (var10 ? menuRequested : ensure()) && texture != null && glassReady()) {
         int var11 = Math.round(255.0F * Math.max(0.0F, Math.min(1.0F, var6)));
         if (var11 <= 0) {
            return true;
         } else {
            MinecraftClient var12 = MinecraftClient.getInstance();
            float var13 = (float)var12.getWindow().getFramebufferWidth() / Math.max(1, var0.getScaledWindowWidth());
            dev.sober.compat.Matriz2D var14 = dev.sober.compat.Matriz2D.of(var0);
            Vector2f var15 = var14.transformPosition(var1, var2, new Vector2f());
            Vector2f var16 = var14.transformPosition(var1 + var3, var2, new Vector2f());
            float var17 = Math.abs(var16.x - var15.x) * var13 / var3;
            if (var17 <= 0.0F) {
               return true;
            } else {
               float var18 = (float)Math.floor(Math.min(1000.0F, Math.max(0, var5) * var17 * 1.35F));
               float var19 = (float)Math.floor(Math.min(1000.0F, Math.max(1.0F, var7 * var17 * 2.5F)));
               GuiBatch var20 = BATCH.reset();
               var20.quad(var1, var2, var1 + var3, var2 + var4, var18 * 4.0F + 1.5F, var19 * 4.0F + 1.5F, var18 * 4.0F + 2.5F, var19 * 4.0F + 2.5F);
               var20.submitTextured(var0, var9 ? GLASS_DENSE : GLASS, ID, var11 << 24 | var8 & 16777215);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean drawFrost(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6) {
      if (ensure() && frostTexture != null) {
         drawId = ID_FROST;

         boolean var7;
         try {
            var7 = draw(var0, var1, var2, var3, var4, var5, var6, 0.0F);
         } finally {
            drawId = ID;
         }

         return var7;
      } else {
         return drawHeavy(var0, var1, var2, var3, var4, var5, var6);
      }
   }

   public static boolean drawHeavy(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6) {
      if (ensure() && heavyTexture != null) {
         drawId = ID_HEAVY;

         boolean var7;
         try {
            var7 = draw(var0, var1, var2, var3, var4, var5, var6, 0.0F);
         } finally {
            drawId = ID;
         }

         return var7;
      } else {
         return draw(var0, var1, var2, var3, var4, var5, var6, 0.0F);
      }
   }

   public static boolean draw(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6) {
      return draw(var0, var1, var2, var3, var4, var5, var6, 0.0F);
   }

   public static boolean draw(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, float var7) {
      if (var3 > 0 && var4 > 0 && ensure() && texture != null) {
         MinecraftClient var8 = MinecraftClient.getInstance();
         int var9 = var8.getWindow().getFramebufferWidth();
         int var10 = var8.getWindow().getFramebufferHeight();
         float var11 = (float)var9 / Math.max(1, var0.getScaledWindowWidth());
         float var12 = (float)var10 / Math.max(1, var0.getScaledWindowHeight());
         dev.sober.compat.Matriz2D var13 = dev.sober.compat.Matriz2D.of(var0);
         Vector2f var14 = var13.transformPosition(var1, var2, new Vector2f());
         Vector2f var15 = var13.transformPosition(var1 + var3, var2 + var4, new Vector2f());
         float var16 = var14.x * var11;
         float var17 = var14.y * var12;
         float var18 = (var15.x - var14.x) * var11;
         float var19 = (var15.y - var14.y) * var12;
         if (!(var18 < 1.0F) && !(var19 < 1.0F)) {
            int var20 = Math.max(1, Math.round(var18));
            int var21 = Math.max(1, Math.round(var19));
            float var22 = var16 + var18 * 0.060000002F / 2.0F;
            float var23 = var17 + var19 * 0.060000002F / 2.0F;
            float var24 = var18 * 0.94F / var20;
            float var25 = var19 * 0.94F / var21;
            int var26 = Math.round(255.0F * Math.max(0.0F, Math.min(1.0F, var6)));
            if (var26 <= 0) {
               return false;
            } else {
               int var27 = var26 << 24 | 12763842;
               float var28 = Math.max(0.0F, Math.min(Math.max(0, var5) * var18 / var3, Math.min(var20, var21) / 2.0F));
               float var29 = Math.max(0.0F, Math.min(var7 * var18 / var3, Math.min(var20, var21) * 0.3F));
               Backdrop.Mapping var30 = new Backdrop.Mapping(
                  var22, var23, var24, var25, var9, var10, var20, var21, var29, Math.max(1, Math.round(var29 / 6.0F))
               );
               GuiBatch var31 = BATCH.reset();
               float var32 = Math.max(var28, var29);
               int var33 = -1;

               for (int var34 = 0; var34 < var21; var34++) {
                  float var35 = var34 + 0.5F;
                  if (var35 >= var32 && var35 <= var21 - var32) {
                     if (var33 < 0) {
                        var33 = var34;
                     }
                  } else {
                     if (var33 >= 0) {
                        var30.span(var31, 0, var20, var33, var34, 0);
                        var33 = -1;
                     }

                     float var36 = var35 < var28 ? var28 - var35 : (var35 > var21 - var28 ? var35 - (var21 - var28) : 0.0F);
                     int var37 = 0;

                     for (int var38 = (var20 + 1) / 2; var36 > 0.0F && var37 < var38; var37++) {
                        float var39 = Math.max(0.0F, var28 - (var37 + 0.5F));
                        float var40 = Math.max(0.0F, Math.min(1.0F, var28 - (float)Math.sqrt(var39 * var39 + var36 * var36) + 0.5F));
                        if (var40 >= 0.996F) {
                           break;
                        }

                        int var41 = Math.round(var26 * var40);
                        if (var41 > 0) {
                           int var42 = var41 << 24 | 12763842;
                           var30.span(var31, var37, var37 + 1, var34, var34 + 1, var42);
                           if (var20 - 1 - var37 != var37) {
                              var30.span(var31, var20 - 1 - var37, var20 - var37, var34, var34 + 1, var42);
                           }
                        }
                     }

                     if (var20 - var37 * 2 > 0) {
                        var30.span(var31, var37, var20 - var37, var34, var34 + 1, 0);
                     }
                  }
               }

               if (var33 >= 0) {
                  var30.span(var31, 0, var20, var33, var21, 0);
               }

               dev.sober.compat.Matriz2D var43 = dev.sober.compat.Matriz2D.of(var0);
               var43.pushMatrix();
               var43.translate(var1, var2);
               var43.scale(var3 / var18, var4 / var19);
               var31.submitTextured(var0, class_10799.field_56883, drawId, var27);
               var43.popMatrix();
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private record Mapping(float lensX, float lensY, float perX, float perY, int frameWidth, int frameHeight, int width, int height, float band, int step) {
      private static final float STRENGTH = 0.42F;

      private float bent(float var1) {
         if (var1 >= this.band) {
            return var1;
         } else {
            float var2 = 1.0F - var1 / this.band;
            return var1 + 0.42F * this.band * var2 * var2;
         }
      }

      private float u(float var1) {
         float var2 = this.band <= 0.5F
            ? var1
            : (var1 < this.band ? this.bent(var1) : (var1 > this.width - this.band ? this.width - this.bent(this.width - var1) : var1));
         return (this.lensX + var2 * this.perX) / this.frameWidth;
      }

      private float v(float var1) {
         float var2 = this.band <= 0.5F
            ? var1
            : (var1 < this.band ? this.bent(var1) : (var1 > this.height - this.band ? this.height - this.bent(this.height - var1) : var1));
         return (this.frameHeight - (this.lensY + var2 * this.perY)) / this.frameHeight;
      }

      void span(GuiBatch var1, int var2, int var3, int var4, int var5, int var6) {
         float var7 = this.v(var4);
         float var8 = this.v(var5);
         int var9 = var2;
         int var10 = (int)Math.ceil(this.band);
         int var11 = (int)Math.floor(this.width - this.band);

         while (var9 < var3) {
            int var12;
            if (this.band > 0.5F && var9 < var10) {
               var12 = Math.min(Math.min(var3, var10), var9 + this.step);
            } else if (this.band > 0.5F && var9 >= var11) {
               var12 = Math.min(var3, var9 + this.step);
            } else {
               var12 = this.band > 0.5F ? Math.min(var3, Math.max(var9 + 1, var11)) : var3;
            }

            var1.quad(var9, var4, var12, var5, this.u(var9), var7, this.u(var12), var8, var6);
            var9 = var12;
         }
      }
   }

   private static final class Texture extends AbstractTexture {
      void use(GpuTexture var1, GpuTextureView var2) {
         this.field_56974 = var1;
         this.field_60597 = var2;
         this.field_63613 = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
      }

      @Override
      public void close() {
      }
   }
}
