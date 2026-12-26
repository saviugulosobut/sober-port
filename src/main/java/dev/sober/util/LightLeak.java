package dev.sober.util;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import net.minecraft.network.packet.s2c.play.LightData;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;

public final class LightLeak {
   private static final Long2ObjectLinkedOpenHashMap<byte[]> BLOCK = new Long2ObjectLinkedOpenHashMap();
   private static final Long2ObjectLinkedOpenHashMap<byte[]> SKY = new Long2ObjectLinkedOpenHashMap();
   private static final Long2LongOpenHashMap WHEN = new Long2LongOpenHashMap();
   private static final ArrayDeque<long[]> FRESH = new ArrayDeque<>();
   private static final Long2ObjectOpenHashMap<long[]> CHANGED = new Long2ObjectOpenHashMap();

   private LightLeak() {
   }

   public static synchronized void clear() {
      BLOCK.clear();
      SKY.clear();
      WHEN.clear();
      FRESH.clear();
   }

   public static synchronized void update(int cx, int cz, LightData data, int bottomSection) {
      List<byte[]> bn = data.getBlockNibbles();
      BitSet bi = data.getInitedBlock();
      int k = 0;
      long now = System.currentTimeMillis();

      for (int i = bi.nextSetBit(0); i >= 0 && k < bn.size(); k++) {
         int sy = bottomSection - 1 + i;
         if (sy * 16 < 16 && sy >= -4) {
            long key = ChunkSectionPos.asLong(cx, sy, cz);
            byte[] fresh = (byte[])bn.get(k).clone();
            byte[] old = (byte[])BLOCK.get(key);
            long[] changed = new long[0];
            if (old != null) {
               LongArrayList ch = new LongArrayList();

               for (int idx = 0; idx < 4096 && ch.size() < 400; idx++) {
                  if (nib(old, idx) != nib(fresh, idx)) {
                     ch.add(BlockPos.asLong(cx * 16 + (idx & 15), sy * 16 + (idx >> 8 & 15), cz * 16 + (idx >> 4 & 15)));
                  }
               }

               changed = ch.toLongArray();
            }

            BLOCK.putAndMoveToLast(key, fresh);
            WHEN.put(key, now);
            FRESH.addLast(new long[]{key, now, old == null ? -1L : changed.length});
            CHANGED.put(key, changed);

            while (BLOCK.size() > 6000) {
               long oldest = BLOCK.firstLongKey();
               BLOCK.removeFirst();
               WHEN.remove(oldest);
               CHANGED.remove(oldest);
            }
         }

         i = bi.nextSetBit(i + 1);
      }

      List<byte[]> sn = data.getSkyNibbles();
      BitSet si = data.getInitedSky();
      k = 0;

      for (int i = si.nextSetBit(0); i >= 0 && k < sn.size(); k++) {
         int sy = bottomSection - 1 + i;
         if (sy * 16 < 16 && sy >= -4) {
            SKY.putAndMoveToLast(ChunkSectionPos.asLong(cx, sy, cz), (byte[])sn.get(k).clone());

            while (SKY.size() > 6000) {
               SKY.removeFirst();
            }
         }

         i = si.nextSetBit(i + 1);
      }

      BitSet dark = data.getUninitedBlock();

      for (int i = dark.nextSetBit(0); i >= 0; i = dark.nextSetBit(i + 1)) {
         int sy = bottomSection - 1 + i;
         if (sy * 16 < 16 && sy >= -4) {
            long key = ChunkSectionPos.asLong(cx, sy, cz);
            BLOCK.putAndMoveToLast(key, new byte[2048]);
            WHEN.put(key, now);
         }
      }
   }

   private static int nib(byte[] a, int i) {
      byte b = a[i >> 1];
      return (i & 1) == 0 ? b & 15 : b >> 4 & 15;
   }

   public static synchronized long[] changed(long sectionKey) {
      long[] c = (long[])CHANGED.get(sectionKey);
      return c == null ? new long[0] : c;
   }

   public static synchronized int sky(int x, int y, int z) {
      byte[] a = (byte[])SKY.get(ChunkSectionPos.asLong(x >> 4, y >> 4, z >> 4));
      return a == null ? -1 : nib(a, (y & 15) << 8 | (z & 15) << 4 | x & 15);
   }

   public static synchronized int block(int x, int y, int z) {
      byte[] a = (byte[])BLOCK.get(ChunkSectionPos.asLong(x >> 4, y >> 4, z >> 4));
      if (a == null) {
         return -1;
      } else {
         int i = (y & 15) << 8 | (z & 15) << 4 | x & 15;
         byte b = a[i >> 1];
         return (i & 1) == 0 ? b & 15 : b >> 4 & 15;
      }
   }

   public static synchronized List<long[]> fresh() {
      List<long[]> out = new ArrayList<>(FRESH);
      FRESH.clear();
      return out;
   }

   public static synchronized long when(long sectionKey) {
      return WHEN.get(sectionKey);
   }

   public static synchronized long[] sections() {
      return BLOCK.keySet().toLongArray();
   }

   public static synchronized int size() {
      return BLOCK.size();
   }

   public static String what(int level) {
      return switch (level) {
         case 1, 2, 3, 4, 5, 6 -> "amethyst";
         case 7 -> "amethyst / glow lichen";
         default -> "light " + level;
         case 10 -> "soul torch / soul lantern";
         case 13 -> "lit furnace";
         case 14 -> "torch";
         case 15 -> "lantern / glowstone / lava";
      };
   }
}
