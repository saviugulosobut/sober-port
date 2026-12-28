package dusk.cord;

import dev.sober.compat.gpu.Sistema;
import dev.sober.compat.gpu.GpuBuffer;
import dev.sober.compat.gpu.GpuBufferSlice;
import dev.sober.compat.gpu.BlendFunction;
import dev.sober.compat.gpu.RenderPipeline;
import dev.sober.compat.gpu.RenderPipeline.Builder;
import dev.sober.compat.gpu.RenderPipeline.Snippet;
import dev.sober.compat.gpu.DepthTestFunction;
import dev.sober.compat.gpu.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.sober.compat.gpu.IndicesSequenciais;
import net.minecraft.client.render.VertexFormat.DrawMode;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import dev.sober.compat.gpu.UniformType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class Gfx {
   public static final RenderPipeline GLOW = pipeline("glow", BlendFunction.LIGHTNING, true);
   public static final RenderPipeline GLOW_NO_DEPTH = pipeline("glow_no_depth", BlendFunction.LIGHTNING, false);
   public static final RenderPipeline BLEND = pipeline("blend", BlendFunction.TRANSLUCENT, true);
   public static final RenderPipeline BLEND_NO_DEPTH = pipeline("blend_no_depth", BlendFunction.TRANSLUCENT, false);
   private static final Matrix4f IDENTITY = new Matrix4f();
   private static final Vector4f WHITE = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   private static final Vector3f ZERO = new Vector3f();

   private Gfx() {
   }

   private static RenderPipeline pipeline(String name, BlendFunction blend, boolean depthTest) {
      Builder builder = RenderPipeline.builder(new Snippet[0])
         .withLocation(Identifier.of("sobercord", "pipeline/" + name))
         .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
         .withUniform("Projection", UniformType.UNIFORM_BUFFER)
         .withVertexShader("core/position_color")
         .withFragmentShader("core/position_color")
         .withBlend(blend)
         .withDepthWrite(false)
         .withCull(false)
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS);
      if (!depthTest) {
         builder = builder.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST);
      }

      return builder.build();
   }

   public static BufferBuilder begin() {
      return Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
   }

   public static void draw(RenderPipeline pipeline, BufferBuilder builder) {
      draw(pipeline, builder, RenderSystem.getModelViewMatrix());
   }

   public static void draw(RenderPipeline pipeline, BufferBuilder builder, Matrix4fc modelView) {
      BuiltBuffer mesh = builder.endNullable();
      if (mesh != null) {
         GpuBufferSlice transforms = Sistema.getDynamicUniforms().write(modelView, WHITE, ZERO, IDENTITY);
         BuiltBuffer var5 = mesh;

         try {
            GpuBuffer vertices = Sistema.getDevice().createBuffer(() -> "Sober vertices", GpuBuffer.VERTEX, mesh.getBuffer());
            IndicesSequenciais indices = Sistema.getSequentialBuffer(mesh.getDrawParameters().mode());
            int indexCount = mesh.getDrawParameters().indexCount();
            GpuBuffer indexBuffer = indices.getBuffer(indexCount);
            Framebuffer target = MinecraftClient.getInstance().getFramebuffer();
            RenderPass pass = Sistema.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "myclient immediate draw", dev.sober.compat.gpu.Alvo.cor(target), OptionalInt.empty(), dev.sober.compat.gpu.Alvo.profundidade(target), OptionalDouble.empty());

            try {
               pass.setPipeline(pipeline);
               Sistema.bindDefaultUniforms(pass);
               pass.setUniform("DynamicTransforms", transforms);
               pass.setVertexBuffer(0, vertices);
               pass.setIndexBuffer(indexBuffer, indices.getIndexType());
               pass.drawIndexed(0, 0, indexCount, 1);
            } catch (Throwable var16) {
               if (pass != null) {
                  try {
                     pass.close();
                  } catch (Throwable var15) {
                     var16.addSuppressed(var15);
                  }
               }

               throw var16;
            }

            if (pass != null) {
               pass.close();
            }

            vertices.close();
         } catch (Throwable var17) {
            if (mesh != null) {
               try {
                  var5.close();
               } catch (Throwable var14) {
                  var17.addSuppressed(var14);
               }
            }

            throw var17;
         }

         if (mesh != null) {
            mesh.close();
         }
      }
   }

   public static void quad(
      BufferBuilder b,
      float x1,
      float y1,
      float z1,
      int c1,
      float x2,
      float y2,
      float z2,
      int c2,
      float x3,
      float y3,
      float z3,
      int c3,
      float x4,
      float y4,
      float z4,
      int c4
   ) {
      b.vertex(x1, y1, z1).color(c1);
      b.vertex(x2, y2, z2).color(c2);
      b.vertex(x3, y3, z3).color(c3);
      b.vertex(x4, y4, z4).color(c4);
   }

   public static void billboard(BufferBuilder b, float x, float y, float z, float lx, float ly, float lz, float ux, float uy, float uz, int color) {
      b.vertex(x + lx + ux, y + ly + uy, z + lz + uz).color(color);
      b.vertex(x - lx + ux, y - ly + uy, z - lz + uz).color(color);
      b.vertex(x - lx - ux, y - ly - uy, z - lz - uz).color(color);
      b.vertex(x + lx - ux, y + ly - uy, z + lz - uz).color(color);
   }

   public static void softDisc(BufferBuilder b, float x, float y, float z, float lx, float ly, float lz, float ux, float uy, float uz, int centre, int segments) {
      int rim = Colors.withAlpha(centre, 0);

      for (int i = 0; i < segments; i++) {
         double a0 = (Math.PI * 2) * i / segments;
         double a1 = (Math.PI * 2) * (i + 1) / segments;
         float c0 = (float)Math.cos(a0);
         float s0 = (float)Math.sin(a0);
         float c1 = (float)Math.cos(a1);
         float s1 = (float)Math.sin(a1);
         b.vertex(x, y, z).color(centre);
         b.vertex(x, y, z).color(centre);
         b.vertex(x + lx * c0 + ux * s0, y + ly * c0 + uy * s0, z + lz * c0 + uz * s0).color(rim);
         b.vertex(x + lx * c1 + ux * s1, y + ly * c1 + uy * s1, z + lz * c1 + uz * s1).color(rim);
      }
   }
}
