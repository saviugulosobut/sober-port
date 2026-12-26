package dusk.wave;

import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

final class v {
   private static final int ABOVE = 2;
   private static final int BELOW = 3;
   private static final long KEEP_NANOS = 400000000L;
   private static final float NONE = Float.NaN;
   private final Long2FloatOpenHashMap known = new Long2FloatOpenHashMap();
   private final Mutable pos = new Mutable();
   private long since;

   v() {
      this.known.defaultReturnValue(-Float.MAX_VALUE);
   }

   void clear() {
      this.known.clear();
   }

   void tick(long var1) {
      if (var1 - this.since > 400000000L) {
         this.since = var1;
         this.known.clear();
      }
   }

   float top(BlockView var1, int var2, int var3, double var4) {
      int var6 = MathHelper.floor(var4);
      long var7 = (long)(var2 & 4194303) << 42 | (long)(var3 & 4194303) << 20 | var6 & 1048575;
      float var9 = this.known.get(var7);
      if (var9 != -Float.MAX_VALUE) {
         return var9;
      } else {
         float var10 = this.scan(var1, var2, var3, var6);
         this.known.put(var7, var10);
         return var10;
      }
   }

   private float scan(BlockView var1, int var2, int var3, int var4) {
      boolean var5 = false;

      for (int var6 = var4 + 2; var6 >= var4 - 3; var6--) {
         BlockState var7 = var1.getBlockState(this.pos.set(var2, var6, var3));
         if (var7.isAir()) {
            var5 = true;
         } else {
            if (!var7.getFluidState().isEmpty()) {
               return Float.NaN;
            }

            VoxelShape var8 = var7.getOutlineShape(var1, this.pos);
            boolean var9 = !var8.isEmpty() && var7.isOpaque() && Block.isFaceFullSquare(var8.getFace(Direction.UP), Direction.UP);
            if (var9) {
               return var5 ? (float)(var6 + var8.getMax(Axis.Y)) : Float.NaN;
            }

            if (!var7.getCollisionShape(var1, this.pos).isEmpty()) {
               return Float.NaN;
            }

            var5 = true;
         }
      }

      return Float.NaN;
   }
}
