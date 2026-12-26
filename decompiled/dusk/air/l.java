package dusk.air;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.nio.ByteBuffer;
import java.util.Arrays;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.world.Heightmap;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

final class l {
   static final int SIZE = 1024;
   private static final int SLOTS = 64;
   private static final int REACH = 31;
   private static final int SLOT_BYTES = 1024;
   private static final int BIAS = 2048;
   private static final float READS_PER_SECOND = 2400.0F;
   private static final float NEAR_PER_SECOND = 15.0F;
   private static final int FILL_PER_FRAME = 160;
   private static final int KNOWN = 128;
   private static final int WATER = 64;
   private static final int LEAVES = 32;
   private static final int OTHER_FLUID = 16;
   private final long[] held = new long[4096];
   private final byte[][] texels = new byte[4096][];
   private final int[] visits = new int[4096];
   private final long[] heights = new long[4096];
   private final boolean[] dirty = new boolean[4096];
   private final int[] queue = new int[4096];
   private int queued;
   private final byte[] scratch = new byte[1024];
   private int[] spiral = new int[0];
   private int spiralReach = -1;
   private int cursor;
   private float reads;
   private float nearReads;
   private int lastChunkX;
   private int lastChunkZ;
   private int knownColumns;
   @Nullable
   private GpuTexture texture;
   @Nullable
   private GpuTextureView view;
   @Nullable
   private ByteBuffer upload;

   l() {
      Arrays.fill(this.held, Long.MIN_VALUE);
   }

   @Nullable
   GpuTextureView view() {
      return this.view;
   }

   int knownColumns() {
      return this.knownColumns;
   }

   void clear() {
      Arrays.fill(this.held, Long.MIN_VALUE);
      Arrays.fill(this.visits, 0);
      Arrays.fill(this.dirty, false);
      this.queued = 0;
      this.cursor = 0;
      this.knownColumns = 0;
      if (this.texture != null) {
         this.texture.close();
         this.view.close();
         this.texture = null;
         this.view = null;
      }
   }

   void scan(ClientWorld var1, int var2, int var3, int var4, float var5) {
      int var6 = Math.min(var4 + 1, 31);
      if (var6 != this.spiralReach) {
         this.spiral(var6);
      }

      if (Math.abs(var2 - this.lastChunkX) > 2 || Math.abs(var3 - this.lastChunkZ) > 2) {
         this.cursor = 0;
      }

      this.lastChunkX = var2;
      this.lastChunkZ = var3;
      this.nearReads = Math.min(this.nearReads + var5 * 15.0F, 1.0F);
      if (this.nearReads >= 1.0F) {
         this.nearReads = 0.0F;

         for (int var7 = -1; var7 <= 1; var7++) {
            for (int var8 = -1; var8 <= 1; var8++) {
               this.read(var1, var2 + var8, var3 + var7);
            }
         }
      }

      int var10;
      if (this.knownColumns < 20736) {
         var10 = 160;
      } else {
         this.reads = Math.min(this.reads + var5 * 2400.0F, 160.0F);
         var10 = (int)this.reads;
         this.reads -= var10;
      }

      for (int var11 = 0; var11 < var10 && this.spiral.length > 0; var11++) {
         int var9 = this.spiral[this.cursor];
         this.cursor = (this.cursor + 1) % this.spiral.length;
         this.read(var1, var2 + (short)(var9 >> 16), var3 + (short)var9);
      }
   }

   void upload(GpuDevice var1, CommandEncoder var2) {
      if (this.texture == null) {
         this.texture = var1.createTexture(() -> "Sober rain map", 13, TextureFormat.RGBA8, 1024, 1024, 1, 1);
         this.view = var1.createTextureView(this.texture);
         var2.clearColorTexture(this.texture, 0);
         this.upload = this.upload == null ? MemoryUtil.memAlloc(1024) : this.upload;
         this.queued = 0;

         for (int var3 = 0; var3 < this.held.length; var3++) {
            this.dirty[var3] = this.held[var3] != Long.MIN_VALUE;
            if (this.dirty[var3]) {
               this.queue[this.queued++] = var3;
            }
         }
      }

      for (int var6 = 0; var6 < this.queued; var6++) {
         int var4 = this.queue[var6];
         this.dirty[var4] = false;
         ByteBuffer var5 = this.upload.clear();
         if (this.held[var4] != Long.MIN_VALUE && this.texels[var4] != null) {
            var5.put(this.texels[var4]).flip();
         } else {
            MemoryUtil.memSet(MemoryUtil.memAddress0(var5), 0, 1024L);
         }

         var2.writeToTexture(this.texture, var5, net.minecraft.client.texture.NativeImage.Format.RGBA, 0, 0, var4 % 64 * 16, var4 / 64 * 16, 16, 16);
      }

      this.queued = 0;
   }

   void close() {
      this.clear();
      if (this.upload != null) {
         MemoryUtil.memFree(this.upload);
         this.upload = null;
      }
   }

   private void read(ClientWorld var1, int var2, int var3) {
      int var4 = (var2 & 63) + (var3 & 63) * 64;
      long var5 = (long)var2 << 32 | var3 & 4294967295L;
      WorldChunk var7 = var1.getChunkManager().getChunk(var2, var3, ChunkStatus.FULL, false);
      if (var7 != null && !var7.isEmpty()) {
         boolean var8 = this.held[var4] != var5;
         byte[] var9 = var8 ? null : this.texels[var4];
         boolean var10 = var8 || (this.visits[var4]++ & 15) == 0;
         Heightmap var11 = heightmap(var7, Type.MOTION_BLOCKING);
         Heightmap var12 = heightmap(var7, Type.MOTION_BLOCKING_NO_LEAVES);
         long var13 = hash(var11.asLongArray(), var12.asLongArray());
         if (var10 || this.heights[var4] != var13) {
            this.heights[var4] = var13;
            int var15 = var2 >> 6 & 3 | (var3 >> 6 & 3) << 2;
            byte[] var16 = this.scratch;
            boolean var17 = var8;

            for (int var18 = 0; var18 < 16; var18++) {
               for (int var19 = 0; var19 < 16; var19++) {
                  int var20 = (var18 * 16 + var19) * 4;
                  int var21 = var11.get(var19, var18);
                  int var22 = var12.get(var19, var18);
                  int var23 = Math.clamp((long)(var21 + 2048), 0, 4095);
                  int var24 = Math.clamp((long)(var22 + 2048), 0, 4095);
                  int var25;
                  if (!var10
                     && var9 != null
                     && (var9[var20] & 255 | (var9[var20 + 1] & 15) << 8) == var23
                     && (var9[var20 + 2] & 255 | (var9[var20 + 3] & 15) << 8) == var24) {
                     var25 = var9[var20 + 1] & 240;
                  } else {
                     var25 = 128;
                     FluidState var26 = var21 > var1.getBottomY() ? var7.getFluidState(var19, var21 - 1, var18) : Fluids.EMPTY.getDefaultState();
                     if (!var26.isEmpty()) {
                        var25 |= var26.isIn(FluidTags.WATER) ? 64 : 16;
                     }

                     if (var22 < var21) {
                        var25 |= 32;
                     }
                  }

                  var16[var20] = (byte)var23;
                  var16[var20 + 1] = (byte)(var23 >> 8 | var25);
                  var16[var20 + 2] = (byte)var24;
                  var16[var20 + 3] = (byte)(var24 >> 8 | var15 << 4);
                  if (!var17
                     && (
                        var9[var20] != var16[var20]
                           || var9[var20 + 1] != var16[var20 + 1]
                           || var9[var20 + 2] != var16[var20 + 2]
                           || var9[var20 + 3] != var16[var20 + 3]
                     )) {
                     var17 = true;
                  }
               }
            }

            if (var17) {
               if (this.texels[var4] == null) {
                  this.texels[var4] = new byte[1024];
               }

               System.arraycopy(var16, 0, this.texels[var4], 0, 1024);
               if (this.held[var4] == Long.MIN_VALUE) {
                  this.knownColumns += 256;
               }

               this.held[var4] = var5;
               this.mark(var4);
            }
         }
      } else {
         if (this.held[var4] == var5) {
            this.held[var4] = Long.MIN_VALUE;
            this.knownColumns -= 256;
            this.mark(var4);
         }
      }
   }

   private static Heightmap heightmap(WorldChunk var0, Type var1) {
      if (!var0.hasHeightmap(var1)) {
         var0.sampleHeightmap(var1, 0, 0);
      }

      return var0.getHeightmap(var1);
   }

   private static long hash(long[] var0, long[] var1) {
      long var2 = -3750763034362895579L;

      for (long var7 : var0) {
         var2 = (var2 ^ var7) * 1099511628211L;
      }

      for (long var12 : var1) {
         var2 = (var2 ^ var12) * 1099511628211L;
      }

      return var2;
   }

   private void mark(int var1) {
      if (!this.dirty[var1]) {
         this.dirty[var1] = true;
         this.queue[this.queued++] = var1;
      }
   }

   private void spiral(int var1) {
      int var2 = var1 * 2 + 1;
      Integer[] var3 = new Integer[var2 * var2];
      int var4 = 0;

      for (int var5 = -var1; var5 <= var1; var5++) {
         for (int var6 = -var1; var6 <= var1; var6++) {
            if (var6 * var6 + var5 * var5 <= (var1 + 1) * (var1 + 1)) {
               var3[var4++] = var6 << 16 | var5 & 65535;
            }
         }
      }

      Arrays.sort(var3, 0, var4, (var0, var1x) -> Integer.compare(distance(var0), distance(var1x)));
      this.spiral = new int[var4];

      for (int var7 = 0; var7 < var4; var7++) {
         this.spiral[var7] = var3[var7];
      }

      this.spiralReach = var1;
      this.cursor = 0;
   }

   private static int distance(int var0) {
      short var1 = (short)(var0 >> 16);
      short var2 = (short)var0;
      return var1 * var1 + var2 * var2;
   }
}
