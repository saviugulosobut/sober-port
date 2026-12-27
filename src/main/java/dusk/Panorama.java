package dusk;

import dev.sober.compat.gpu.Sistema;
import dev.sober.compat.gpu.GpuBuffer;
import dev.sober.compat.gpu.GpuBufferSlice;
import dev.sober.compat.gpu.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.sober.compat.gpu.IndicesSequenciais;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormat.DrawMode;
import dusk.gifts.PackLoot;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class Panorama {
   static final int X = 128;
   static final int Y = 64;
   static final int N = 49152;
   static GpuBuffer mesh;
   static GpuBuffer quad;
   static final Identifier[] ids = new Identifier[13];
   static final Map<String, Identifier> textures = new HashMap<>();

   public static String[] labels() {
      return new String[]{
         "Winter Veil",
         "Andromeda",
         "Solar Parade",
         "Aurora Fjord",
         "Peach Sorbet",
         "Blood Eclipse",
         "Jade Tempest",
         "Sakura Moon",
         "Ocean of Stars",
         "Golden Hour"
      };
   }

   public static int count(int var0) {
      return var0 == 1 ? 10 : 3;
   }

   public static int decode(int var0, int var1) {
      return var1 == 1 ? Math.max(0, var0 - 3) : var0;
   }

   public static int encode(int var0, int var1) {
      return var1 == 1 ? var0 + 3 : var0;
   }

   public static boolean active() {
      return PackLoot.mode(Dusk.mode(1)) >= 0;
   }

   public static void release() {
      if (mesh != null) {
         mesh.close();
         mesh = null;
      }

      if (quad != null) {
         quad.close();
         quad = null;
      }
   }

   static void point(BufferBuilder var0, int var1, int var2) {
      double var3 = (var1 * 2.0 / 128.0 - 1.0) * Math.PI;
      double var5 = (0.5 - var2 / 64.0) * Math.PI;
      double var7 = 32.0 * Math.cos(var5);
      var0.vertex((float)(var7 * Math.sin(var3)), (float)(32.0 * Math.sin(var5)), (float)(-var7 * Math.cos(var3)))
         .texture(var1 / 128.0F, var2 / 64.0F)
         .color(-1);
   }

   static GpuBuffer build() {
      VertexFormat var0 = VertexFormats.POSITION_TEXTURE_COLOR;

      GpuBuffer var11;
      try (BufferAllocator var1 = new BufferAllocator(32768 * var0.getVertexSizeByte())) {
         BufferBuilder var2 = new BufferBuilder(var1, DrawMode.QUADS, var0);

         for (int var3 = 0; var3 < 64; var3++) {
            for (int var4 = 0; var4 < 128; var4++) {
               point(var2, var4, var3);
               point(var2, var4, var3 + 1);
               point(var2, var4 + 1, var3 + 1);
               point(var2, var4 + 1, var3);
            }
         }

         try (BuiltBuffer var10 = var2.end()) {
            var11 = Sistema.getDevice().createBuffer(() -> "Sober sky", 40, var10.getBuffer());
         }
      }

      return var11;
   }

   static GpuBuffer sprite() {
      VertexFormat var0 = VertexFormats.POSITION_TEXTURE_COLOR;

      GpuBuffer var4;
      try (BufferAllocator var1 = new BufferAllocator(4 * var0.getVertexSizeByte())) {
         BufferBuilder var2 = new BufferBuilder(var1, DrawMode.QUADS, var0);
         var2.vertex(-1.0F, 1.0F, 0.0F).texture(0.0F, 0.0F).color(-1);
         var2.vertex(-1.0F, -1.0F, 0.0F).texture(0.0F, 1.0F).color(-1);
         var2.vertex(1.0F, -1.0F, 0.0F).texture(1.0F, 1.0F).color(-1);
         var2.vertex(1.0F, 1.0F, 0.0F).texture(1.0F, 0.0F).color(-1);

         try (BuiltBuffer var3 = var2.end()) {
            var4 = Sistema.getDevice().createBuffer(() -> "Sky disk", 40, var3.getBuffer());
         }
      }

      return var4;
   }

   static void layer(String var0, Matrix4f var1, float var2, boolean var3) {
      if (!(var2 < 0.005F)) {
         Identifier var4 = textures.computeIfAbsent(var0, var0x -> Identifier.of("dusk", "textures/world/" + var0x + ".png"));
         MinecraftClient var5 = MinecraftClient.getInstance();
         Framebuffer var6 = var5.getFramebuffer();
         AbstractTexture var7 = var5.getTextureManager().getTexture(var4);
         IndicesSequenciais var8 = Sistema.getSequentialBuffer(DrawMode.QUADS);
         int var9 = var3 ? 6 : '쀀';
         GpuBuffer var10 = var8.getBuffer(var9);
         GpuBufferSlice var11 = Sistema.getDynamicUniforms()
            .write(var1, new Vector4f(SkyMotion.light(), SkyMotion.light(), SkyMotion.light(), var2), new Vector3f(), new Matrix4f());
         RenderPass var12 = Sistema.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Sober sky layer", dev.sober.compat.gpu.Alvo.cor(var6), OptionalInt.empty(), dev.sober.compat.gpu.Alvo.profundidade(var6), OptionalDouble.empty());

         try {
            var12.setPipeline(dev.sober.compat.gpu.PipelineCeu.CEU);
            Sistema.bindDefaultUniforms(var12);
            var12.setUniform("DynamicTransforms", var11);
            var12.bindTexture("Sampler0", dev.sober.compat.gpu.Alvo.textura(var7), dev.sober.compat.gpu.Amostrador.de(dev.sober.compat.gpu.FilterMode.LINEAR));
            var12.setVertexBuffer(0, var3 ? quad : mesh);
            var12.setIndexBuffer(var10, var8.getIndexType());
            var12.drawIndexed(0, 0, var9, 1);
         } catch (Throwable var16) {
            if (var12 != null) {
               try {
                  var12.close();
               } catch (Throwable var15) {
                  var16.addSuppressed(var15);
               }
            }

            throw var16;
         }

         if (var12 != null) {
            var12.close();
         }
      }
   }

   static Matrix4f view() {
      return new Matrix4f(RenderSystem.getModelViewMatrix());
   }

   static void planet(String var0, double var1, double var3, double var5) {
      float var7 = (float)(80.0 * Math.tan(var5));
      layer(var0, view().rotateY((float)(-var1)).rotateX((float)var3).translate(0.0F, 0.0F, -20.0F).scale(var7, var7, 1.0F), 1.0F, true);
   }

   static void meteor(double var0, int var2) {
      double var3 = var0 + var2 * 1.47 + 0.28;
      double var5 = Math.floor(var3 / 4.4);
      double var7 = (var3 - var5 * 4.4) / 1.18;
      if (!(var7 >= 1.0)) {
         double var9 = var2 * 2.094395 + var5 * 2.4 + 0.15 * Math.sin(7.0 * var5 + var2);
         float var11 = (float)Math.min(1.0, Math.min(var7 * 6.0, (1.0 - var7) * 3.0));
         Matrix4f var12 = view()
            .rotateY((float)(-var9))
            .rotateX((float)(0.51 + 0.16 * Math.sin(var5 * 11.0 + var2)))
            .rotateZ((float)(0.28 + 0.15 * Math.cos(var2 + var5)))
            .rotateY((float)((var7 - 0.5) * 1.17))
            .translate(0.0F, 0.0F, -18.0F)
            .scale(3.5F, 0.4375F, 1.0F);
         layer("meteor", var12, var11, true);
      }
   }

   public static void render() {
      int var0 = PackLoot.mode(Dusk.mode(1)) + 3;
      if (var0 >= 3 && var0 <= 12) {
         if (mesh == null) {
            mesh = build();
         }

         if (quad == null) {
            quad = sprite();
         }

         double var1 = SkyMotion.tick(System.nanoTime());
         int var3 = var0 - 3;
         boolean var4 = var3 == 1 || var3 == 2 || var3 == 8;
         boolean var5 = var3 == 4 || var3 == 9;
         layer(PackLoot.panorama("sky" + var0), view().rotateY((float)(var1 * (var4 ? 0.0024 : 0.011))), 1.0F, false);
         layer(PackLoot.veil(), PackLoot.drift(view()), PackLoot.shimmer(), false);
         if (!var5) {
            layer("stars", view().rotateY((float)(-0.0011 * var1)), var4 ? 1.0F : (var3 == 0 ? 0.74F : 0.41F), false);
         }

         if (var3 == 2) {
            planet("sun", -1.83 + var1 * 0.002, 0.39, 0.19);
            planet("ice", 1.65 + var1 * 0.004, 0.52 + 0.065 * Math.sin(var1 * 0.03), 0.24);
            planet("saturn", 0.28 + var1 * 0.006, 0.34 + 0.044 * Math.sin(var1 * 0.04), 0.156);
            planet("azure", -0.38 + var1 * 0.011, 0.26 + 0.056 * Math.sin(var1 * 0.06), 0.086);
            planet("mars", -0.69 + var1 * 0.018, 0.48 + 0.067 * Math.sin(var1 * 0.078), 0.037);
         } else if (var3 == 5) {
            planet("eclipse", 0.28 - var1 * 0.002, 0.34, 0.175);
         } else if (!var4 && var3 != 3 && var3 != 6) {
            planet(
               "moon" + var3, 0.28 + var1 * 0.0018, (var3 == 9 ? 0.14 : (var3 == 4 ? 0.22 : 0.35)) + 0.03 * Math.sin(0.025 * var1), var3 == 7 ? 0.15 : 0.092
            );
         }

         if (!var4) {
            layer("veil", view().rotateY((float)(var1 * 0.027)), var5 ? 0.33F : (var3 == 0 ? 0.35F : 0.17F), false);
         }

         if (!var5 && SkyMotion.meteors && SkyMotion.enabled && SkyMotion.speed > 0) {
            for (int var6 = 0; var6 < 3; var6++) {
               meteor(var1, var6);
            }
         }
      }
   }
}
