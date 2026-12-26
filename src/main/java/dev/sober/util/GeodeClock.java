package dev.sober.util;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos.Mutable;

public final class GeodeClock {
   public static final double STEPS_PER_HOUR = 1.7578125;
   private static final double[] HOURS = new double[140];

   private GeodeClock() {
   }

   public static GeodeClock.Measure measure(SeedGeodes.Geode g, ClientWorld w) {
      return measure(g, w, Long.MIN_VALUE);
   }

   public static Long2ObjectOpenHashMap<GeodeClock.Measure> byChunk(SeedGeodes.Geode g, ClientWorld w) {
      LongOpenHashSet chunks = new LongOpenHashSet();

      for (long b : g.buddingBlocks()) {
         chunks.add(ChunkPos.toLong(BlockPos.unpackLongX(b) >> 4, BlockPos.unpackLongZ(b) >> 4));
      }

      Long2ObjectOpenHashMap<GeodeClock.Measure> out = new Long2ObjectOpenHashMap();
      if (chunks.size() < 2) {
         return out;
      } else {
         LongIterator var9 = chunks.iterator();

         while (var9.hasNext()) {
            long c = (Long)var9.next();
            out.put(c, measure(g, w, c));
         }

         return out;
      }
   }

   private static long parentChunk(SeedGeodes.Geode g, LongOpenHashSet budding, BlockState s, int x, int y, int z) {
      if (s.contains(Properties.field_12525)) {
         Direction d = s.get(Properties.field_12525);
         long b = BlockPos.asLong(x - d.getOffsetX(), y - d.getOffsetY(), z - d.getOffsetZ());
         if (budding.contains(b)) {
            return ChunkPos.toLong(BlockPos.unpackLongX(b) >> 4, BlockPos.unpackLongZ(b) >> 4);
         }
      }

      for (Direction d : Direction.values()) {
         long b = BlockPos.asLong(x + d.getOffsetX(), y + d.getOffsetY(), z + d.getOffsetZ());
         if (budding.contains(b)) {
            return ChunkPos.toLong(BlockPos.unpackLongX(b) >> 4, BlockPos.unpackLongZ(b) >> 4);
         }
      }

      return -9223372036854775807L;
   }

   public static GeodeClock.Measure measure(SeedGeodes.Geode g, ClientWorld w, long only) {
      Mutable m = new Mutable();
      int confirmed = 0;
      int mined = 0;
      LongOpenHashSet buddingSet = only == Long.MIN_VALUE ? null : new LongOpenHashSet(g.buddingBlocks());

      for (long b : g.buddingBlocks()) {
         int x = BlockPos.unpackLongX(b);
         int y = BlockPos.unpackLongY(b);
         int z = BlockPos.unpackLongZ(b);
         if (w.getChunkManager().isChunkLoaded(x >> 4, z >> 4) && (only == Long.MIN_VALUE || ChunkPos.toLong(x >> 4, z >> 4) == only)) {
            BlockState s = w.getBlockState(m.set(x, y, z));
            if (s.isOf(Blocks.BUDDING_AMETHYST)) {
               confirmed++;
            } else if (s.isAir() && (y >= 16 || neighbourShown(w, m))) {
               mined++;
            }
         }
      }

      int n = g.faceBlocks().length;
      int grew = 0;
      int empty = 0;
      int lit = 0;
      int[] from = new int[n];
      int[] to = new int[n];
      int[] sides = new int[n];
      int k = 0;
      int seen = 0;
      int full = 0;
      int wrong = 0;

      for (int i = 0; i < n; i++) {
         long f = g.faceBlocks()[i];
         int x = BlockPos.unpackLongX(f);
         int y = BlockPos.unpackLongY(f);
         int z = BlockPos.unpackLongZ(f);
         if (w.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
            BlockState s = w.getBlockState(m.set(x, y, z));
            if (buddingSet == null || parentChunk(g, buddingSet, s, x, y, z) == only) {
               int now = SeedGeodes.stage(s);
               if (y < 16 && now <= 0 && !buddingNext(w, m)) {
                  int fromLight = lightStage(x, y, z);
                  if (fromLight == -2) {
                     continue;
                  }

                  now = fromLight;
                  lit++;
               }

               if (now < 0) {
                  if (y >= 16) {
                     wrong++;
                     seen++;
                  }
               } else {
                  seen++;
                  int start = g.faceStart()[i];
                  if (now == 4) {
                     full++;
                  }

                  if (now < start) {
                     if (now == 0) {
                        mined++;
                     }
                  } else if (start < 4) {
                     if (start == 0 && now == 0) {
                        empty++;
                     } else {
                        if (now > start) {
                           grew++;
                        }

                        from[k] = start;
                        to[k] = now;
                        sides[k] = Math.max(1, g.faceSides()[i]);
                        k++;
                     }
                  }
               }
            }
         }
      }

      if (lit >= 3) {
         confirmed = Math.max(confirmed, 2);
      }

      if (k == 0) {
         return new GeodeClock.Measure(seen, 0, full, mined, confirmed, wrong, 0.0, 0.0, Double.POSITIVE_INFINITY, grew, empty);
      } else {
         double[] ll = new double[HOURS.length];
         double best = Double.NEGATIVE_INFINITY;
         int bi = 0;

         for (int h = 0; h < HOURS.length; h++) {
            double sum = 0.0;

            for (int ix = 0; ix < k; ix++) {
               double mu = 1.7578125 * HOURS[h] * (from[ix] == 0 ? 1.0 + (sides[ix] - 1) * 0.25 : 1.0);
               int steps = to[ix] - from[ix];
               double p = to[ix] == 4 ? atLeast(steps, mu) : exactly(steps, mu);
               if (from[ix] == 0) {
                  p /= Math.max(1.0E-12, 1.0 - exactly(0, mu));
               }

               sum += Math.log(Math.max(p, 1.0E-300));
            }

            ll[h] = sum;
            if (sum > best) {
               best = sum;
               bi = h;
            }
         }

         int lo = bi;

         while (lo > 0 && ll[lo - 1] >= best - 1.35) {
            lo--;
         }

         int hi = bi;

         while (hi < HOURS.length - 1 && ll[hi + 1] >= best - 1.35) {
            hi++;
         }

         double high = hi == HOURS.length - 1 ? Double.POSITIVE_INFINITY : HOURS[hi];
         return new GeodeClock.Measure(seen, k, full, mined, confirmed, wrong, HOURS[bi], HOURS[lo], high, grew, empty);
      }
   }

   static int lightStage(int x, int y, int z) {
      int l = LightLeak.block(x, y, z);
      if (l < 0) {
         return -2;
      } else if (l == 0) {
         return 0;
      } else {
         int max = 0;
         int[][] d = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

         for (int[] o : d) {
            max = Math.max(max, LightLeak.block(x + o[0], y + o[1], z + o[2]));
         }

         if (l < max) {
            return -2;
         } else {
            return l >= 7 ? 4 : (l >= 4 ? (l >= 5 ? 4 : 3) : (l >= 2 ? 2 : 1));
         }
      }
   }

   private static boolean buddingNext(ClientWorld w, Mutable p) {
      int x = p.getX();
      int y = p.getY();
      int z = p.getZ();
      boolean yes = false;

      for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
         if (w.getBlockState(p.set(x + d[0], y + d[1], z + d[2])).isOf(Blocks.BUDDING_AMETHYST)) {
            yes = true;
            break;
         }
      }

      p.set(x, y, z);
      return yes;
   }

   private static boolean neighbourShown(ClientWorld w, Mutable p) {
      int x = p.getX();
      int y = p.getY();
      int z = p.getZ();
      boolean shown = false;

      for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
         BlockState s = w.getBlockState(p.set(x + d[0], y + d[1], z + d[2]));
         if (s.isOf(Blocks.AMETHYST_BLOCK) || s.isOf(Blocks.BUDDING_AMETHYST) || s.isOf(Blocks.CALCITE) || SeedGeodes.stage(s) > 0) {
            shown = true;
            break;
         }
      }

      p.set(x, y, z);
      return shown;
   }

   private static double exactly(int n, double mu) {
      if (mu <= 0.0) {
         return n == 0 ? 1.0 : 0.0;
      } else {
         double logp = -mu + n * Math.log(mu);

         for (int i = 2; i <= n; i++) {
            logp -= Math.log(i);
         }

         return Math.exp(logp);
      }
   }

   private static double atLeast(int n, double mu) {
      if (n <= 0) {
         return 1.0;
      } else {
         double sum = 0.0;

         for (int i = 0; i < n; i++) {
            sum += exactly(i, mu);
         }

         return Math.max(0.0, 1.0 - sum);
      }
   }

   static {
      HOURS[0] = 0.0;
      double h = 0.02;

      for (int i = 1; i < HOURS.length; i++) {
         HOURS[i] = h;
         h *= 1.075;
      }
   }

   public record Measure(int seen, int useful, int grownSpots, int mined, int confirmed, int wrong, double hours, double low, double high, int grew, int empty) {
      public double grownShare() {
         return this.seen == 0 ? 0.0 : (double)this.grownSpots / this.seen;
      }

      public boolean known() {
         return this.useful >= 3 && this.confirmed >= 1 && this.wrong * 4 <= this.seen;
      }

      public boolean full() {
         return Double.isInfinite(this.high);
      }
   }
}
