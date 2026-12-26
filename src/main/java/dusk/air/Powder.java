package dusk.air;

import dusk.Atmosphere;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap.Type;

public final class Powder {
   static final int N = 21;
   static final Powder.Cap[] caps = new Powder.Cap[441];
   static final Powder.Puff[] dust = new Powder.Puff[320];
   static final Random rng = new Random();
   static float now;
   static float scan;
   static int index;
   static ClientWorld world;
   static float variant;

   static void reset() {
      Arrays.fill(caps, null);
      Arrays.fill(dust, null);
      world = null;
      scan = -1.0F;
   }

   static float rand() {
      return rng.nextFloat();
   }

   static float clamp(float var0) {
      return Math.min(1.0F, Math.max(0.0F, var0));
   }

   static float growth(Powder.Cap var0, float var1) {
      return clamp((now - var0.born) * (0.08F + 0.14F * var1) * (0.75F + var0.seed * 0.55F));
   }

   static void burst(Powder.Cap var0, double var1, double var3, boolean var5) {
      float var6 = (float)Math.atan2(var0.z + 0.5 - var3, var0.x + 0.5 - var1);

      for (int var7 = 0; var7 < (var5 ? 8 : 23); var7++) {
         float var8 = var5 ? var6 + (rand() - 0.5F) * 1.8F : rand() * 6.283F;
         boolean var9 = var7 % 3 == 0;
         float var10 = (0.6F + rand() * 1.8F) * (var5 ? 1.9F : 1.0F) * (var9 ? 0.42F : 1.0F);
         dust[index++ % dust.length] = new Powder.Puff(
            var0.x + 0.18 + rand() * 0.64,
            var0.y + 0.06,
            var0.z + 0.18 + rand() * 0.64,
            (float)Math.cos(var8) * var10,
            var9 ? 0.24F + rand() * 0.52F : 0.6F + rand() * 2.6F,
            (float)Math.sin(var8) * var10,
            now,
            var9 ? 1.05F + rand() * 0.6F : 0.42F + rand() * 0.44F,
            var9 ? 0.32F + rand() * 0.35F : 0.025F + rand() * 0.065F,
            var9
         );
         index = index % dust.length;
      }
   }

   public static void blast(double var0, double var2, double var4, float var6) {
      if (world != null) {
         double var7 = Math.min(5.0, Math.max(2.4, var6 * 0.8));

         for (Powder.Cap var12 : caps) {
            if (var12 != null && now - var12.born > 0.25F) {
               double var13 = var12.x + 0.5 - var0;
               double var15 = var12.z + 0.5 - var4;
               double var17 = var12.y - var2;
               if (var13 * var13 + var17 * var17 + var15 * var15 < var7 * var7) {
                  burst(var12, var0, var4, true);
                  var12.born = now + 0.55F;
               }
            }
         }
      }
   }

   static int hash(int var0, int var1) {
      int var2 = var0 * 73856093 + var1 * 19349663 + 931547;
      var2 = (var2 ^ var2 >>> 16) * 73244475;
      return var2 ^ var2 >>> 16;
   }

   static boolean peak(int var0, int var1) {
      int var2 = hash(var0, var1);

      for (int var3 = -2; var3 <= 2; var3++) {
         for (int var4 = -2; var4 <= 2; var4++) {
            if (var3 * var3 + var4 * var4 <= 5 && hash(var0 + var3, var1 + var4) > var2) {
               return false;
            }
         }
      }

      return true;
   }

   static void sample(int var0, int var1, float var2) {
      int var3 = Math.floorMod(var0, 21) * 21 + Math.floorMod(var1, 21);
      Powder.Cap var4 = caps[var3];
      if (var4 != null && (var4.x != var0 || var4.z != var1)) {
         var4 = null;
         caps[var3] = null;
      }

      if (!world.isPosLoaded(var0, var1)) {
         caps[var3] = null;
      } else {
         int var5 = world.getTopY(Type.MOTION_BLOCKING, var0, var1);
         BlockPos var6 = new BlockPos(var0, var5, var1);
         BlockState var7 = world.getBlockState(var6);
         if (var7.getBlock() != Blocks.SNOW) {
            var6 = new BlockPos(var0, --var5, var1);
            var7 = world.getBlockState(var6);
         }

         boolean var8 = var7.getBlock() == Blocks.SNOW;
         float var9 = var8 ? var5 + var7.get(Properties.LAYERS).intValue() * 0.125F : var5 + 1;
         if (var4 != null && (var9 != var4.y || var8 != var4.real)) {
            if ((var9 < var4.y || var4.real && !var8) && now > var4.born + 0.18F) {
               burst(var4, 0.0, 0.0, false);
            }

            var4 = null;
            caps[var3] = null;
         }

         int var10 = var0 * 73856093 ^ var1 * 19349663;
         var10 = (var10 ^ var10 >>> 16) * 73244475;
         var10 ^= var10 >>> 16;
         if (var8 || !((var10 & 65535) / 65536.0F >= var2) && var7.isSideSolidFullSquare(world, var6, Direction.UP)) {
            if (var4 == null) {
               caps[var3] = var4 = new Powder.Cap();
               var4.x = var0;
               var4.z = var1;
               var4.y = var9;
               var4.real = var8;
               var4.pile = peak(var0, var1);
               var4.seed = (var10 >>> 16) / 65536.0F;
               var4.born = now - (var8 ? 1.8F : 0.0F);
            }
         } else {
            if (var4 != null && var7.isAir() && now > var4.born + 0.18F) {
               burst(var4, 0.0, 0.0, false);
            }

            caps[var3] = null;
         }
      }
   }

   static void emit(float var0, float var1, float var2, float var3, int var4, float var5, float var6, float var7) {
      u.emit(
         var0,
         var1,
         var2,
         var3,
         var4,
         var5,
         var4 == 7 ? variant : 0.0F,
         0.0F,
         0.0F,
         1.0F,
         0.0F,
         0.0F,
         0.91F * var7,
         0.965F * var7,
         var7,
         var6,
         0.0F,
         0.0F,
         0.0F,
         0.0F
      );
   }

   static void draw(ClientWorld var0, double var1, double var3, double var5, float var7, float var8) {
      Atmosphere var9 = Atmosphere.WEATHER;
      if (var9.enabled() && var9.ground.enabled() && "Snow".equals(var9.mode.get())) {
         if (world != var0 || var7 < now) {
            reset();
            world = var0;
         }

         now = var7;
         float var10 = var9.coverage.floatValue();
         float var11 = var9.intensity.floatValue();
         if (var7 >= scan) {
            scan = var7 + 0.05F;

            for (int var12 = -10; var12 <= 10; var12++) {
               for (int var13 = -10; var13 <= 10; var13++) {
                  sample((int)Math.floor(var1) + var12, (int)Math.floor(var5) + var13, var10);
               }
            }
         }

         for (Powder.Puff var15 : dust) {
            if (var15 != null) {
               float var16 = var7 - var15.born;
               float var17 = var16 / var15.life;
               if (!(var17 >= 1.0F)) {
                  float var18 = var15.vy * var16 - (var15.cloud ? 0.21F : 5.8F) * var16 * var16;
                  emit(
                     (float)(var15.x - var1) + var15.vx * var16,
                     (float)(var15.y - var3) + var18,
                     (float)(var15.z - var5) + var15.vz * var16,
                     var15.radius * (var15.cloud ? 0.34F + var17 : 1.0F - var17 * var17),
                     var15.cloud ? 8 : 9,
                     0.0F,
                     (1.0F - var17) * (var15.cloud ? 0.31F : 1.0F),
                     var8
                  );
               }
            }
         }

         for (Powder.Cap var28 : caps) {
            if (var28 != null) {
               float var29 = (float)(var28.x + 0.5 - var1);
               float var30 = (float)(var28.z + 0.5 - var5);
               float var31 = (float)(var28.y - var3) + 0.004F;
               float var19 = clamp((100.0F - var29 * var29 - var30 * var30 - var31 * var31) / 32.0F);
               if (var19 != 0.0F && !(var31 > 0.12F) && var28.pile) {
                  float var20 = clamp((now - var28.born - 0.95F) * (0.055F + 0.075F * var11));
                  if (!(var20 < 0.025F)) {
                     float var21 = (0.125F + 0.12F * var28.seed) * var20;
                     float var22 = var19 * clamp(var20 * 4.0F);
                     variant = var28.seed;
                     emit(var29, var31, var30, 0.495F, 7, var21, var22, var8);
                  }
               }
            }
         }
      } else {
         if (world != null) {
            reset();
         }
      }
   }

   static final class Cap {
      int x;
      int z;
      float y;
      float born;
      float seed;
      boolean real;
      boolean pile;
   }

   record Puff(double x, double y, double z, float vx, float vy, float vz, float born, float life, float radius, boolean cloud) {
   }
}
