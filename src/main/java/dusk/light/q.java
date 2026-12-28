package dusk.light;

import dev.sober.compat.gpu.Sistema;
import dev.sober.compat.gpu.GpuBuffer;
import dev.sober.compat.gpu.GpuBufferSlice;
import dev.sober.compat.gpu.CommandEncoder;
import dev.sober.compat.gpu.GpuDevice;
import dev.sober.compat.gpu.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.sober.compat.gpu.IndicesSequenciais;
import dev.sober.compat.gpu.GpuTextureView;
import net.minecraft.client.render.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import dev.sober.compat.gpu.Amostrador;
import dev.sober.compat.gpu.FilterMode;
import dev.sober.compat.gpu.GpuTexture;
import dev.sober.compat.gpu.TextureFormat;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

final class q {
   private final String name;
   private final BufferAllocator bytes = new BufferAllocator(65536);
   private final List<q.e> runs = new ArrayList<>();
   @Nullable
   private BufferBuilder builder;
   private int builderSlot;
   @Nullable
   private RenderLayer builderType;
   private int vertices;
   private GpuBuffer vertexBuffer;

   q(String var1) {
      this.name = var1;
   }

   VertexConsumer consumer(int var1, RenderLayer var2) {
      if (this.builder != null && this.builderSlot == var1 && this.builderType == var2) {
         return this.builder;
      } else {
         this.endRun();
         this.builder = new BufferBuilder(this.bytes, DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
         this.builderSlot = var1;
         this.builderType = var2;
         return this.builder;
      }
   }

   boolean isEmpty() {
      this.endRun();
      return this.runs.isEmpty();
   }

   boolean has(int var1) {
      this.endRun();

      for (q.e var3 : this.runs) {
         if (var3.slot == var1) {
            return true;
         }
      }

      return false;
   }

   private void endRun() {
      BufferBuilder var1 = this.builder;
      if (var1 != null) {
         this.builder = null;
         BuiltBuffer var2 = var1.endNullable();
         if (var2 != null && this.builderType != null) {
            int var3 = var2.getDrawParameters().vertexCount();
            this.runs.add(new q.e(this.builderSlot, this.builderType, this.vertices, var3, var2));
            this.vertices += var3;
         } else if (var2 != null) {
            var2.close();
         }

         this.builderType = null;
      }
   }

   void draw(GpuTextureView var1, GpuTextureView var2, boolean var3) {
      this.endRun();

      try {
         if (!this.runs.isEmpty()) {
            GpuDevice var4 = Sistema.getDevice();
            CommandEncoder var5 = var4.createCommandEncoder();
            int var6 = VertexFormats.POSITION_TEXTURE.getVertexSizeByte();
            this.ensureBuffer(var4, (long)this.vertices * var6);
            int var7 = 0;

            for (q.e var9 : this.runs) {
               var5.writeToBuffer(this.vertexBuffer.slice((long)var9.firstVertex * var6, (long)var9.vertexCount * var6), var9.mesh.getBuffer());
               var7 = Math.max(var7, var9.vertexCount / 4);
            }

            IndicesSequenciais var24 = Sistema.getSequentialBuffer(DrawMode.QUADS);
            GpuBuffer var25 = var24.getBuffer(var7 * 6);
            Matrix4f var10 = new Matrix4f(RenderSystem.getModelViewMatrix());
            GpuBufferSlice[] var11 = new GpuBufferSlice[128];
            int[] var12 = new int[this.runs.size()];

            for (int var13 = 0; var13 < this.runs.size(); var13++) {
               q.e var14 = this.runs.get(var13);
               if (var11[var14.slot] == null) {
                  var11[var14.slot] = Sistema.getDynamicUniforms()
                     .write(var10, new Vector4f(var14.slot / 255.0F, 0.0F, 0.0F, 1.0F), new Vector3f(), new Matrix4f());
               }

               var14.outline.startDrawing();
               var12[var13] = RenderSystem.getShaderTexture(0);
               var14.outline.endDrawing();
            }

            RenderPass var26 = var5.createRenderPass(
               () -> "Sober Item Glow mask (" + this.name + ")", var1, var3 ? OptionalInt.of(0) : OptionalInt.empty(), var2, OptionalDouble.empty()
            );

            try {
               var26.setPipeline(Pipelines.RADIANCE_MASK);
               Sistema.bindDefaultUniforms(var26);
               var26.setVertexBuffer(0, this.vertexBuffer);
               var26.setIndexBuffer(var25, var24.getIndexType());

               for (int var27 = 0; var27 < this.runs.size(); var27++) {
                  q.e var15 = this.runs.get(var27);
                  int var16 = var12[var27];
                  if (var16 > 0) {
                     var26.setUniform("DynamicTransforms", var11[var15.slot]);
                     var26.bindTexture("Sampler0", new GpuTextureView(GpuTexture.externa(var16, 1, 1, TextureFormat.RGBA8)), Amostrador.de(FilterMode.NEAREST));
                     var26.drawIndexed(var15.firstVertex, 0, var15.vertexCount / 4 * 6, 1);
                  }
               }
            } catch (Throwable var22) {
               if (var26 != null) {
                  try {
                     var26.close();
                  } catch (Throwable var21) {
                     var22.addSuppressed(var21);
                  }
               }

               throw var22;
            }

            if (var26 != null) {
               var26.close();
            }

            return;
         }

         if (var3) {
            Sistema.getDevice().createCommandEncoder().clearColorTexture(var1.texture(), 0);
         }
      } finally {
         this.reset();
      }
   }

   void reset() {
      this.endRun();

      for (q.e var2 : this.runs) {
         var2.mesh.close();
      }

      this.runs.clear();
      this.vertices = 0;
   }

   private void ensureBuffer(GpuDevice var1, long var2) {
      if (this.vertexBuffer == null || this.vertexBuffer.size() < var2) {
         long var4 = 65536L;

         while (var4 < var2) {
            var4 <<= 1;
         }

         if (this.vertexBuffer != null) {
            this.vertexBuffer.close();
         }

         this.vertexBuffer = var1.createBuffer(() -> "Sober Item Glow mask vertices (" + this.name + ")", 40, var4);
      }
   }

   private record e(int slot, RenderLayer outline, int firstVertex, int vertexCount, BuiltBuffer mesh) {
   }
}
