package dusk.air;

import dusk.Atmosphere;
import java.nio.ByteBuffer;
import java.util.Arrays;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;

public final class Settling {
   static final Settling.Spot[] recent = new Settling.Spot[1024];
   static ClientWorld world;

   static void set(ClientWorld var0) {
      if (var0 != world) {
         Arrays.fill(recent, null);
         world = var0;
      }
   }

   static int slot(int var0, int var1) {
      return (var0 & 31) + 32 * (var1 & 31);
   }

   public static void placed(ClientWorld var0, int var1, int var2, int var3) {
      Atmosphere var4 = Atmosphere.WEATHER;
      if (var4.enabled() && var4.ground.enabled() && var4.mode.is("Snow")) {
         set(var0);
         recent[slot(var1, var3)] = new Settling.Spot(var1, var2, var3, System.nanoTime());

         for (Powder.Cap var8 : Powder.caps) {
            if (var8 != null && var8.x == var1 && var8.z == var3 && var8.y >= var2 && var8.y <= var2 + 1) {
               var8.born = Powder.now;
            }
         }
      }
   }

   static float age(float var0, float var1) {
      return Math.min(1.0F, Math.max(0.0F, (var0 - 0.55F) * (0.055F + 0.075F * var1)));
   }

   static ByteBuffer fill(ByteBuffer var0, int var1, int var2, long var3, float var5) {
      var0.limit(4384).position(288);

      for (int var6 = 0; var6 < 1024; var6++) {
         Settling.Spot var7 = recent[var6];
         float var8 = 1.0F;
         if (var7 != null) {
            float var9 = age((float)(var3 - var7.start) * 1.0E-9F, var5);
            if (var9 >= 1.0F) {
               recent[var6] = null;
            } else if (Math.abs(var7.x - var1) < 16 && Math.abs(var7.z - var2) < 16) {
               var8 = var7.y * 2.0F + var9;
            }
         }

         var0.putFloat(var8);
      }

      return var0.flip();
   }

   public static ByteBuffer uniforms(ByteBuffer var0, Vec3d var1, ClientWorld var2) {
      set(var2);
      return fill(var0, (int)Math.floor(var1.x), (int)Math.floor(var1.z), System.nanoTime(), Atmosphere.WEATHER.intensity.floatValue());
   }

   record Spot(int x, int y, int z, long start) {
   }
}
