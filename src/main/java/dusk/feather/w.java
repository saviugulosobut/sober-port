package dusk.feather;

import dev.sober.compat.gpu.Sistema;
import dev.sober.compat.gpu.CommandEncoder;
import dev.sober.compat.gpu.GpuDevice;
import dev.sober.compat.gpu.GpuTexture;
import dev.sober.compat.gpu.AddressMode;
import dev.sober.compat.gpu.FilterMode;
import dev.sober.compat.gpu.GpuTextureView;
import dev.sober.compat.gpu.TextureFormat;
import dusk.Wardrobe;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalDouble;
import java.util.concurrent.CompletableFuture;
import dev.sober.compat.gpu.Amostrador;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.jspecify.annotations.Nullable;

public final class w {
   public static final Identifier ALBEDO = Wardrobe.id("wings/feathers");
   public static final Identifier GLOW = Wardrobe.id("wings/glow");
   private static final int LEVELS = 5;
   private static CompletableFuture<w.n> painting;
   private static long paintedFrom;
   private static volatile long paintMillis;
   private static w.a albedo;
   private static w.a glow;
   private static Amostrador sampler;
   private static boolean broken;

   private w() {
   }

   public static void prepare() {
      if (painting == null && albedo == null && !broken) {
         paintedFrom = System.nanoTime();
         painting = CompletableFuture.supplyAsync(() -> {
            long var0 = System.nanoTime();
            int[][] var2 = m.paint();
            w.n var3 = new w.n(levels(var2[0], 2048, 1024), levels(var2[1], 1024, 512));
            paintMillis = (System.nanoTime() - var0) / 1000000L;
            return var3;
         });
      }
   }

   public static boolean ready() {
      if (albedo != null) {
         return true;
      } else if (broken) {
         return false;
      } else {
         prepare();
         if (painting != null && painting.isDone()) {
            try {
               w.n var0 = painting.join();
               painting = null;
               GpuDevice var1 = Sistema.getDevice();
               if (sampler == null) {
                  int var2 = Math.max(1, Math.min(8, var1.getMaxSupportedAnisotropy()));
                  sampler = var1.createSampler(
                     AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, var2, OptionalDouble.empty()
                  );
               }

               try {
                  albedo = new w.a("Sober wing feathers", var0.albedo);
                  glow = new w.a("Sober wing glow", var0.glow);
               } finally {
                  var0.close();
               }

               MinecraftClient var8 = MinecraftClient.getInstance();
               var8.getTextureManager().registerTexture(ALBEDO, albedo);
               var8.getTextureManager().registerTexture(GLOW, glow);
               Wardrobe.LOGGER
                  .info(
                     "Sober wings: feathers painted in {} ms, on the GPU {} ms after they were asked for",
                     paintMillis,
                     (System.nanoTime() - paintedFrom) / 1000000L
                  );
               return true;
            } catch (Exception var7) {
               Wardrobe.LOGGER.error("Sober wings: the feathers could not be made", var7);
               broken = true;
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Nullable
   static GpuTextureView albedoView() {
      return albedo == null ? null : albedo.vista;
   }

   @Nullable
   static GpuTextureView glowView() {
      return glow == null ? null : glow.vista;
   }

   @Nullable
   static Amostrador sampler() {
      return sampler;
   }

   static void dump(Path var0) throws IOException {
      int[][] var1 = m.paint();
      Files.createDirectories(var0);
      save(var1[0], 2048, 1024, var0.resolve("feathers.png"));
      save(var1[1], 1024, 512, var0.resolve("glow.png"));
   }

   private static void save(int[] var0, int var1, int var2, Path var3) throws IOException {
      try (NativeImage var4 = new NativeImage(var1, var2, false)) {
         for (int var5 = 0; var5 < var2; var5++) {
            for (int var6 = 0; var6 < var1; var6++) {
               dev.sober.compat.Imagem.gravarArgb(var4, var6, var5, var0[var5 * var1 + var6]);
            }
         }

         var4.writeTo(var3);
      }
   }

   private static NativeImage[] levels(int[] var0, int var1, int var2) {
      NativeImage[] var3 = new NativeImage[5];
      int var4 = var1;
      int var5 = var2;
      int[] var6 = var0;

      for (int var7 = 0; var7 < 5; var7++) {
         NativeImage var8 = new NativeImage(var4, var5, false);

         for (int var9 = 0; var9 < var5; var9++) {
            for (int var10 = 0; var10 < var4; var10++) {
               dev.sober.compat.Imagem.gravarArgb(var8, var10, var9, var6[var9 * var4 + var10]);
            }
         }

         var3[var7] = var8;
         if (var7 + 1 < 5) {
            var6 = m.halve(var6, var4, var5);
            var4 = Math.max(1, var4 / 2);
            var5 = Math.max(1, var5 / 2);
         }
      }

      return var3;
   }

   /** Textura do jogo apoiada na textura da camada de GPU. */
   private static final class a extends AbstractTexture {
      private final GpuTexture textura;
      final GpuTextureView vista;

      a(String var1, NativeImage[] var2) {
         GpuDevice var4 = Sistema.getDevice();
         this.textura = var4.createTexture(() -> var1, 5, TextureFormat.RGBA8, var2[0].getWidth(), var2[0].getHeight(), 1, var2.length);
         this.vista = var4.createTextureView(this.textura);
         CommandEncoder var5 = var4.createCommandEncoder();

         for (int var6 = 0; var6 < var2.length; var6++) {
            NativeImage var7 = var2[var6];
            com.mojang.blaze3d.platform.GlStateManager._bindTexture(this.textura.id());
            var7.upload(var6, 0, 0, false);
         }
      }

      @Override
      public int getGlId() {
         return this.textura.id();
      }

      @Override
      public void load(ResourceManager recursos) {
      }

      @Override
      public void close() {
         this.textura.close();
      }
   }

   private record n(NativeImage[] albedo, NativeImage[] glow) {
      void close() {
         for (NativeImage var4 : this.albedo) {
            var4.close();
         }

         for (NativeImage var8 : this.glow) {
            var8.close();
         }
      }
   }
}
