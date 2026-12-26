package dusk.cord;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap.Type;

public final class SurfaceMarks {
   private SurfaceMarks() {
   }

   public static int y(int var0, BlockPos var1) {
      ClientWorld var2 = MinecraftClient.getInstance().world;
      if (var2 == null) {
         return var0;
      } else {
         int var3 = var1.getX();
         int var4 = var1.getZ();
         int var5 = Integer.MIN_VALUE;

         for (byte var6 = 1; var6 < 16; var6 += 4) {
            for (byte var7 = 1; var7 < 16; var7 += 4) {
               var5 = Math.max(var5, var2.getTopY(Type.MOTION_BLOCKING_NO_LEAVES, var3 + var6, var4 + var7));
            }
         }

         return var5 <= -63 ? var0 : var5;
      }
   }
}
