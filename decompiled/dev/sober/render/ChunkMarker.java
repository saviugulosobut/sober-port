package dev.sober.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.world.Heightmap.Type;

public final class ChunkMarker {
   private ChunkMarker() {
   }

   public static double top(int cx, int cz) {
      MinecraftClient mc = MinecraftClient.getInstance();
      int max = mc.world.getBottomY();

      for (int i = 0; i <= 16; i += 4) {
         for (int j = 0; j <= 16; j += 4) {
            max = Math.max(max, mc.world.getTopY(Type.MOTION_BLOCKING_NO_LEAVES, cx * 16 + Math.min(15, i), cz * 16 + Math.min(15, j)));
         }
      }

      return max + 0.25;
   }

   public static void draw(Render3D r, int cx, int cz, double y, int rgb, float fill, float edge) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world != null && mc.world.getChunkManager().isChunkLoaded(cx, cz)) {
         float x1 = cx * 16.0F;
         float z1 = cz * 16.0F;
         float x2 = x1 + 16.0F;
         float z2 = z1 + 16.0F;
         float fy = (float)y;
         if (fill > 0.003F) {
            float[] v = new float[]{x1, fy, z1, x2, fy, z1, x2, fy, z2, x1, fy, z2};
            int[] q = new int[]{0, 1, 2, 3};
            int c = Glow.argb(rgb, Math.min(1.0F, fill));
            int[] cols = new int[]{c, c, c, c};
            Glow.body = 1.0F;
            float keep = Glow.lightScale;
            Glow.lightScale = 0.35F;
            Glow.mesh(r, v, q, 1, cols, true);
            Glow.lightScale = keep;
            Glow.body = 0.5F;
         }

         if (edge > 0.003F) {
            float[] seg = new float[]{x1, fy, z1, x2, fy, z1, x2, fy, z1, x2, fy, z2, x2, fy, z2, x1, fy, z2, x1, fy, z2, x1, fy, z1};
            float[] al = new float[]{edge, edge, edge, edge};
            Glow.segments(r, seg, al, 4, rgb, 0.22F, 0.012F, true);
         }
      }
   }
}
