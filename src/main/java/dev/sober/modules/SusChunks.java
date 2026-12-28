package dev.sober.modules;

import dev.sober.gui.CrispText;
import dev.sober.gui.Smooth;
import dev.sober.gui.WorldLabel;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.render.ChunkMarker;
import dev.sober.render.Color;
import dev.sober.render.Glow;
import dev.sober.render.Render3D;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import dev.sober.util.GeodeClock;
import dev.sober.util.LightLeak;
import dev.sober.util.SeedCarvers;
import dev.sober.util.SeedGeodes;
import dev.sober.util.SeedWorld;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;

public final class SusChunks extends Module {
   private static SusChunks instance;
   private final Setting<String> seedText = this.add(new StringSetting("Seed", "World seed of the server.", "6608149111735331168"));
   private final Setting<Integer> sensitivity = this.add(
      new IntSetting(
         "Sensitivity",
         "Higher marks spots where people spent less time. Amethyst is fully grown after about 3 to 6 hours, so 1 marks only geodes that are surely full; 10 marks half an hour.",
         6,
         1,
         10
      )
   );
   private final Setting<Boolean> mined = this.add(
      new BoolSetting("Mined Geodes", "Also count geodes someone broke amethyst out of (they were right there).", true)
   );
   private final Setting<Integer> fill = this.add(new IntSetting("Fill Opacity", "How strong the marked ground is filled in, in percent.", 22, 0, 100));
   private final Setting<Integer> edge = this.add(new IntSetting("Edge Opacity", "How strong the glowing edge is, in percent.", 85, 0, 100));
   private final Setting<Color> color = this.add(new ColorSetting("Color", "Color of sus chunks.", new Color(255, 186, 72, 255)));
   private final Setting<Boolean> showGeodes = this.add(
      new BoolSetting("Show Geodes", "Show every geode in range with how long players have been near it.", false)
   );
   private final Setting<Integer> markerY = this.add(new IntSetting("Marker Y", "The height the flat chunk markers sit at.", 64, -64, 320));
   private final Setting<Boolean> labels = this.add(new BoolSetting("Labels", "Floating text over the markers. Off: just the flat chunk markers.", false));
   private final Setting<Boolean> notify = this.add(new BoolSetting("Notifications", "Say in chat when a new sus area is found.", true));
   private final Long2ObjectOpenHashMap<SusChunks.Read> reads = new Long2ObjectOpenHashMap();
   private final Long2DoubleOpenHashMap own = new Long2DoubleOpenHashMap();
   private List<SusChunks.Area> areas = new ArrayList<>();
   private final LongOpenHashSet told = new LongOpenHashSet();
   private int ticks;
   private int[][] order;
   private int orderR = -1;
   private int working;
   private int total;
   private final Long2ObjectOpenHashMap<int[]> lightsIn = new Long2ObjectOpenHashMap();
   private long lightScan;
   private final Long2ObjectOpenHashMap<long[]> sectionFinds = new Long2ObjectOpenHashMap();
   private final Long2ObjectOpenHashMap<SusChunks.Flag> flags = new Long2ObjectOpenHashMap();
   private final Long2ObjectOpenHashMap<long[]> silent = new Long2ObjectOpenHashMap();

   public SusChunks() {
      super("Sus Chunks", "Finds where players spent hours from how far the amethyst geodes round them grew since the seed made them.", Category.BASE_FINDING);
      instance = this;
   }

   @Override
   public void onDisable() {
      this.areas = new ArrayList<>();
      this.reads.clear();
      this.flags.clear();
      this.silent.clear();
      this.sectionFinds.clear();
   }

   @Override
   public void onGameLeft() {
      this.onDisable();
      this.told.clear();
      this.own.clear();
   }

   private double needed() {
      double[] h = new double[]{4.0, 3.5, 3.0, 2.8, 2.6, 2.4, 2.0, 1.5, 1.0, 0.5};
      return h[Math.max(0, Math.min(9, this.sensitivity.get() - 1))];
   }

   private int sim() {
      return Math.max(2, Math.min(12, mc.world.getSimulationDistance()));
   }

   private long seed() {
      String t = this.seedText.get().trim();

      try {
         return Long.parseLong(t);
      } catch (NumberFormatException var3) {
         return t.hashCode();
      }
   }

   @Override
   public void onTick() {
      if (mc.world != null && mc.player != null) {
         SeedWorld.use(this.seed());
         if (SeedWorld.ready()) {
            this.ticks++;
            int s0 = this.sim();
            int mx = mc.player.getBlockX() >> 4;
            int mz = mc.player.getBlockZ() >> 4;

            for (int dx = -s0; dx <= s0; dx++) {
               for (int dz = -s0; dz <= s0; dz++) {
                  this.own.addTo(ChunkPos.toLong(mx + dx, mz + dz), 1.388888888888889E-5);
               }
            }

            ObjectIterator var22 = this.flags.values().iterator();

            while (var22.hasNext()) {
               SusChunks.Flag f = (SusChunks.Flag)var22.next();
               f.shown = Math.min(1.0F, f.shown + 0.06F);
            }

            if (this.ticks % 20 == 0) {
               long now = System.currentTimeMillis();
               int pcx = mc.player.getBlockX() >> 4;
               int pcz = mc.player.getBlockZ() >> 4;
               int r = Math.min(16, mc.options.getViewDistance().getValue());
               List<SusChunks.Read> list = new ArrayList<>();
               if (this.order == null || this.orderR != r) {
                  List<int[]> offs = new ArrayList<>();

                  for (int dx = -r; dx <= r; dx++) {
                     for (int dz = -r; dz <= r; dz++) {
                        offs.add(new int[]{dx, dz});
                     }
                  }

                  offs.sort(Comparator.comparingInt(ox -> ox[0] * ox[0] + ox[1] * ox[1]));
                  this.order = offs.toArray(new int[0][]);
                  this.orderR = r;
               }

               this.working = 0;
               this.total = 0;

               for (int[] o : this.order) {
                  int dx = o[0];
                  int dz = o[1];
                  Optional<SeedGeodes.Geode> og = SeedGeodes.in(pcx + dx, pcz + dz);
                  if (og == null) {
                     this.working++;
                  } else if (!og.isEmpty()) {
                     this.total++;
                     SeedGeodes.Geode g = og.get();
                     long key = ChunkPos.toLong(pcx + dx, pcz + dz);
                     SusChunks.Read rd = (SusChunks.Read)this.reads.get(key);
                     if (rd == null || now - rd.time() > (Math.abs(dx) + Math.abs(dz) < 4 ? 2000L : 6000L)) {
                        rd = new SusChunks.Read(g, GeodeClock.measure(g, mc.world), now, GeodeClock.byChunk(g, mc.world));
                        this.reads.put(key, rd);
                     }

                     list.add(rd);
                  }
               }

               this.reads
                  .long2ObjectEntrySet()
                  .removeIf(e -> Math.max(Math.abs(ChunkPos.getPackedX(e.getLongKey()) - pcx), Math.abs(ChunkPos.getPackedZ(e.getLongKey()) - pcz)) > r + 2);
               this.areas = this.place(list);

               for (SusChunks.Area a : this.areas) {
                  long mid = ChunkPos.toLong((int)Math.floor(a.cx) >> 4, (int)Math.floor(a.cz) >> 4);
                  String name = "Sus · " + hours(a.hours, a.atLeast) + " here";
                  String sub = a.geodes + (a.geodes == 1 ? " geode" : " geodes") + (a.mined > 0 ? " · " + a.mined + " mined" : "");
                  boolean midIn = a.chunks.contains(mid);
                  boolean first = true;
                  LongIterator var37 = a.chunks.iterator();

                  while (var37.hasNext()) {
                     long ch = (Long)var37.next();
                     boolean tagged = midIn ? ch == mid : first;
                     first = false;
                     this.flag(ch, name, sub, tagged);
                  }
               }

               this.addLights(this.areas);
               this.silentGeodes(list);
               long now2 = System.currentTimeMillis();
               int keepR = (Math.min(16, mc.options.getViewDistance().getValue()) + 6) * 16;
               this.flags
                  .long2ObjectEntrySet()
                  .removeIf(
                     e -> now2 - ((SusChunks.Flag)e.getValue()).time > 1800000L
                        || Math.max(
                              Math.abs(ChunkPos.getPackedX(e.getLongKey()) * 16 + 8 - mc.player.getX()),
                              Math.abs(ChunkPos.getPackedZ(e.getLongKey()) * 16 + 8 - mc.player.getZ())
                           )
                           > keepR
                  );
            }
         }
      }
   }

   private List<SusChunks.Area> place(List<SusChunks.Read> reads) {
      double need = this.needed();
      int s = this.sim();
      List<SusChunks.Obs> list = new ArrayList<>();

      for (SusChunks.Read rd : reads) {
         if (rd.chunks() != null && !rd.chunks().isEmpty()) {
            ObjectIterator groups = rd.chunks().long2ObjectEntrySet().iterator();

            while (groups.hasNext()) {
               Entry<GeodeClock.Measure> e = (Entry<GeodeClock.Measure>)groups.next();
               list.add(new SusChunks.Obs(ChunkPos.getPackedX(e.getLongKey()), ChunkPos.getPackedZ(e.getLongKey()), (GeodeClock.Measure)e.getValue(), rd));
            }
         } else {
            list.add(new SusChunks.Obs(rd.geode().x() >> 4, rd.geode().z() >> 4, rd.m(), rd));
         }
      }

      List<SusChunks.Obs> grown = new ArrayList<>();
      List<SusChunks.Obs> quiet = new ArrayList<>();

      for (SusChunks.Obs rdx : list) {
         GeodeClock.Measure m = rdx.m();
         double mine = this.own.get(ChunkPos.toLong(rdx.cx(), rdx.cz())) * 1.5 + 0.1;
         boolean minedOne = this.mined.get() && m.mined() >= 3 && m.confirmed() >= 2;
         if ((!m.known() || !(m.low() - mine >= need)) && !minedOne) {
            if (m.confirmed() >= 1 && m.grew() == 0 && m.mined() == 0 && m.useful() >= 3 && m.high() < 0.5 && m.wrong() * 4 <= m.seen()) {
               quiet.add(rdx);
            }
         } else {
            grown.add(rdx);
         }
      }

      List<List<SusChunks.Obs>> groups = new ArrayList<>();

      for (SusChunks.Obs rdxx : grown) {
         int gx = rdxx.cx();
         int gz = rdxx.cz();
         List<SusChunks.Obs> hit = null;

         for (List<SusChunks.Obs> grp : groups) {
            for (SusChunks.Obs o : grp) {
               if (Math.abs(o.cx() - gx) <= 2 * s && Math.abs(o.cz() - gz) <= 2 * s) {
                  hit = grp;
                  break;
               }
            }

            if (hit != null) {
               break;
            }
         }

         if (hit == null) {
            hit = new ArrayList<>();
            groups.add(hit);
         }

         hit.add(rdxx);
      }

      List<SusChunks.Area> out = new ArrayList<>();

      for (List<SusChunks.Obs> grp : groups) {
         int minX = Integer.MIN_VALUE;
         int maxX = Integer.MAX_VALUE;
         int minZ = Integer.MIN_VALUE;
         int maxZ = Integer.MAX_VALUE;

         for (SusChunks.Obs rdxx : grp) {
            minX = Math.max(minX, rdxx.cx() - s);
            maxX = Math.min(maxX, rdxx.cx() + s);
            minZ = Math.max(minZ, rdxx.cz() - s);
            maxZ = Math.min(maxZ, rdxx.cz() + s);
         }

         if (minX > maxX || minZ > maxZ) {
            SusChunks.Obs top = grp.get(0);

            for (SusChunks.Obs rdxx : grp) {
               if (rdxx.m().low() > top.m().low()) {
                  top = rdxx;
               }
            }

            minX = top.cx() - s;
            maxX = top.cx() + s;
            minZ = top.cz() - s;
            maxZ = top.cz() + s;
            grp = List.of(top);
         }

         SusChunks.Area a = new SusChunks.Area();

         for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
               boolean out2 = false;

               for (SusChunks.Obs q : quiet) {
                  if (Math.abs(q.cx() - x) <= s && Math.abs(q.cz() - z) <= s) {
                     out2 = true;
                     break;
                  }
               }

               if (!out2) {
                  a.chunks.add(ChunkPos.toLong(x, z));
               }
            }
         }

         if (!a.chunks.isEmpty()) {
            double best = 0.0;
            boolean least = false;
            int minedN = 0;
            Set<SusChunks.Read> geodesIn = new HashSet<>();

            for (SusChunks.Obs rdxxx : grp) {
               geodesIn.add(rdxxx.from());
               double h = rdxxx.m().full() ? rdxxx.m().low() : rdxxx.m().hours();
               if (h > best) {
                  best = h;
                  least = rdxxx.m().full();
               }

               minedN += rdxxx.m().mined();
            }

            a.hours = best;
            a.atLeast = least;
            a.geodes = geodesIn.size();
            minedN = 0;

            for (SusChunks.Read rdxxx : geodesIn) {
               minedN += rdxxx.m().mined();
            }

            a.mined = minedN;
            double sx = 0.0;
            double sz = 0.0;
            LongIterator id = a.chunks.iterator();

            while (id.hasNext()) {
               long c = (Long)id.next();
               sx += ChunkPos.getPackedX(c) * 16 + 8;
               sz += ChunkPos.getPackedZ(c) * 16 + 8;
            }

            a.cx = sx / a.chunks.size();
            a.cz = sz / a.chunks.size();

            for (SusChunks.Area old : this.areas) {
               if (old.chunks.equals(a.chunks)) {
                  a.shown = old.shown;
                  a.verts = old.verts;
                  a.quads = old.quads;
                  a.colors = old.colors;
                  a.quadCount = old.quadCount;
                  a.edges = old.edges;
                  a.edgeAlpha = old.edgeAlpha;
                  a.edgeCount = old.edgeCount;
                  a.builtFor = old.builtFor;
                  break;
               }
            }

            long idx = ChunkPos.toLong((int)a.cx >> 4, (int)a.cz >> 4);
            if (this.notify.get() && this.told.add(idx)) {
               this.info(
                  "Sus area at %d %d: someone spent %s here (%d geode%s grew%s)",
                  new Object[]{
                     (int)a.cx, (int)a.cz, hours(a.hours, a.atLeast), a.geodes, a.geodes == 1 ? "" : "s", a.mined > 0 ? ", " + a.mined + " amethyst mined" : ""
                  }
               );
            }

            out.add(a);
         }
      }

      return out;
   }

   private static String biome(int x, int y, int z) {
      try {
         NoiseChunkGenerator gen = SeedWorld.generator();
         RegistryEntry<Biome> e = gen.getBiomeSource()
            .getBiome(BiomeCoords.fromBlock(x), BiomeCoords.fromBlock(y), BiomeCoords.fromBlock(z), SeedWorld.noise().getMultiNoiseSampler());
         return e.getKey().map(k -> k.getValue().getPath()).orElse("");
      } catch (Throwable var5) {
         return "";
      }
   }

   private long[] readSection(long key) {
      long when = LightLeak.when(key);
      long[] had = (long[])this.sectionFinds.get(key);
      if (had != null && had[0] == when) {
         return had;
      } else {
         long[] out = new long[6];
         out[0] = when;
         int cx = ChunkSectionPos.unpackX(key);
         int sy = ChunkSectionPos.unpackY(key);
         int cz = ChunkSectionPos.unpackZ(key);
         int[][] d = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
         Mutable m = new Mutable();

         for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
               for (int x = 0; x < 16; x++) {
                  int wx = cx * 16 + x;
                  int wy = sy * 16 + y;
                  int wz = cz * 16 + z;
                  int sky = LightLeak.sky(wx, wy, wz);
                  int l = LightLeak.block(wx, wy, wz);
                  if (sky > 0 || l == 10 || l >= 13) {
                     BlockState shown = mc.world.getBlockState(m.set(wx, wy, wz));
                     if (shown.isOpaqueFullCube(net.minecraft.world.EmptyBlockView.INSTANCE, net.minecraft.util.math.BlockPos.ORIGIN) && shown.getLuminance() <= 0) {
                        if (sky > 0 && SeedWorld.density(wx, wy, wz) > 0.0 && !SeedCarvers.cut(wx, wy, wz)) {
                           out[5]++;
                        }

                        if (l == 10 || l >= 13) {
                           boolean peak = true;

                           for (int[] o : d) {
                              if (LightLeak.block(wx + o[0], wy + o[1], wz + o[2]) >= l) {
                                 peak = false;
                                 break;
                              }
                           }

                           if (peak) {
                              String b = biome(wx, wy, wz);
                              int kind = l == 13 ? 1 : (l == 15 ? 2 : (l == 14 ? 3 : 4));
                              if ((kind != 3 || !b.contains("lush")) && (kind != 4 || !b.contains("deep_dark"))) {
                                 out[kind]++;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         this.sectionFinds.put(key, out);
         return out;
      }
   }

   private void addLights(List<SusChunks.Area> out) {
      long now = System.currentTimeMillis();
      if (now - this.lightScan > 1000L) {
         this.lightScan = now;
         this.lightsIn.clear();
         int pcx = mc.player.getBlockX() >> 4;
         int pcz = mc.player.getBlockZ() >> 4;
         int r = Math.min(16, mc.options.getViewDistance().getValue());
         int budget = 12;

         for (long key : LightLeak.sections()) {
            int cx = ChunkSectionPos.unpackX(key);
            int cz = ChunkSectionPos.unpackZ(key);
            if (Math.max(Math.abs(cx - pcx), Math.abs(cz - pcz)) <= r) {
               long[] had = (long[])this.sectionFinds.get(key);
               if (had != null && had[0] == LightLeak.when(key) || budget-- > 0) {
                  long[] f = this.readSection(key);
                  int[] c = (int[])this.lightsIn.computeIfAbsent(ChunkPos.toLong(cx, cz), k -> new int[5]);

                  for (int i = 0; i < 5; i++) {
                     c[i] += (int)f[i + 1];
                  }
               }
            }
         }
      }

      int need = Math.max(2, 12 - this.sensitivity.get());
      ObjectIterator var20 = this.lightsIn.long2ObjectEntrySet().iterator();

      while (var20.hasNext()) {
         Entry<int[]> e = (Entry<int[]>)var20.next();
         int[] c = (int[])e.getValue();
         int score = c[0] * 6 + c[1] * 4 + c[2] * 2 + c[3] * 2;
         boolean dug = false;
         if (score >= need || dug) {
            List<String> parts = new ArrayList<>();
            if (c[0] > 0) {
               parts.add(c[0] + (c[0] == 1 ? " furnace" : " furnaces"));
            }

            if (c[1] > 0) {
               parts.add(c[1] + (c[1] == 1 ? " lantern" : " lanterns"));
            }

            if (c[2] > 0) {
               parts.add(c[2] + (c[2] == 1 ? " torch" : " torches"));
            }

            if (c[3] > 0) {
               parts.add(c[3] + " soul light" + (c[3] == 1 ? "" : "s"));
            }

            if (dug) {
               parts.add("a dug way to the sky");
            }

            this.flag(
               e.getLongKey(), dug && score < need ? "Sus · dug to the sky" : "Sus · base lights", String.join(", ", parts) + " under the fake rock", true
            );
         }
      }
   }

   private void flag(long chunk, String name, String sub, boolean tagged) {
      SusChunks.Flag f = (SusChunks.Flag)this.flags.get(chunk);
      if (f == null) {
         f = new SusChunks.Flag();
         this.flags.put(chunk, f);
         if (tagged && this.notify.get() && this.told.add(chunk ^ 25214903917L)) {
            this.info("%s at %d %d: %s", new Object[]{name, ChunkPos.getPackedX(chunk) * 16 + 8, ChunkPos.getPackedZ(chunk) * 16 + 8, sub});
         }
      }

      f.name = name;
      f.sub = sub;
      f.tagged = f.tagged || tagged;
      f.time = System.currentTimeMillis();
   }

   private void silentGeodes(List<SusChunks.Read> list) {
      long now = System.currentTimeMillis();
      int s = this.sim();
      int pcx = mc.player.getBlockX() >> 4;
      int pcz = mc.player.getBlockZ() >> 4;
      int leaking = 0;

      for (SusChunks.Read rd : list) {
         long last = 0L;

         for (long b : rd.geode().buddingBlocks()) {
            last = Math.max(
               last, LightLeak.when(ChunkSectionPos.asLong(BlockPos.unpackLongX(b) >> 4, BlockPos.unpackLongY(b) >> 4, BlockPos.unpackLongZ(b) >> 4))
            );
         }

         if (now - last < 120000L) {
            leaking++;
         }

         long key = BlockPos.asLong(rd.geode().x(), rd.geode().y(), rd.geode().z());
         long[] t = (long[])this.silent.computeIfAbsent(key, k -> new long[3]);
         t[2] = last;
         int gx = rd.geode().x() >> 4;
         int gz = rd.geode().z() >> 4;
         boolean inReach = Math.max(Math.abs(gx - pcx), Math.abs(gz - pcz)) <= s - 1 && rd.geode().y() < 16;
         if (!inReach) {
            t[0] = 0L;
            t[1] = 0L;
         } else {
            if (t[1] == 0L) {
               t[1] = now;
            }

            t[0] = now - t[1];
         }
      }

      if (leaking >= 2) {
         for (SusChunks.Read rd : list) {
            long key = BlockPos.asLong(rd.geode().x(), rd.geode().y(), rd.geode().z());
            long[] t = (long[])this.silent.get(key);
            if (t != null && t[0] >= 45000L && t[2] < t[1]) {
               GeodeClock.Measure m = rd.m();
               if (!m.known() || !(m.high() < 1.0)) {
                  long chunk = ChunkPos.toLong(rd.geode().x() >> 4, rd.geode().z() >> 4);
                  this.flag(chunk, "Sus · geode fully grown", "silent for " + t[0] / 1000L + "s in your reach while " + leaking + " geodes round it grew", true);
               }
            }
         }
      }
   }

   static String hours(double h, boolean atLeast) {
      String v = h >= 10.0 ? String.valueOf(Math.round(h)) : String.format(Locale.ROOT, "%.1f", h);
      return (atLeast ? v + "+" : "~" + v) + " h";
   }

   private void build(SusChunks.Area a, int rgb) {
      int hash = a.chunks.hashCode() * 31 + rgb + this.fill.get() * 7 + this.edge.get();
      if (a.builtFor != hash) {
         a.builtFor = hash;
         List<float[]> v = new ArrayList<>();
         List<int[]> q = new ArrayList<>();
         LongIterator seg = a.chunks.iterator();

         while (seg.hasNext()) {
            long c = (Long)seg.next();
            int bx = ChunkPos.getPackedX(c) * 16;
            int bz = ChunkPos.getPackedZ(c) * 16;
            int base = v.size();

            for (int j = 0; j <= 4; j++) {
               for (int i = 0; i <= 4; i++) {
                  int x = bx + i * 4;
                  int z = bz + j * 4;
                  v.add(new float[]{x, top(x, z) + 0.06F, z});
               }
            }

            for (int j = 0; j < 4; j++) {
               for (int i = 0; i < 4; i++) {
                  int o = base + j * 5 + i;
                  q.add(new int[]{o, o + 1, o + 6, o + 5});
               }
            }
         }

         a.verts = new float[v.size() * 3];
         a.colors = new int[v.size()];

         for (int i = 0; i < v.size(); i++) {
            System.arraycopy(v.get(i), 0, a.verts, i * 3, 3);
         }

         a.quads = new int[q.size() * 4];

         for (int i = 0; i < q.size(); i++) {
            System.arraycopy(q.get(i), 0, a.quads, i * 4, 4);
         }

         a.quadCount = q.size();
         List<float[]> segx = new ArrayList<>();
         LongIterator var25 = a.chunks.iterator();

         while (var25.hasNext()) {
            long c = (Long)var25.next();
            int cx = ChunkPos.getPackedX(c);
            int cz = ChunkPos.getPackedZ(c);
            int[][] sides = new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}};

            for (int[] d : sides) {
               if (!a.chunks.contains(ChunkPos.toLong(cx + d[0], cz + d[1]))) {
                  for (int k = 0; k < 16; k += 2) {
                     int x1;
                     int z1;
                     int x2;
                     int z2;
                     if (d[1] != 0) {
                        z1 = z2 = cz * 16 + (d[1] > 0 ? 16 : 0);
                        x1 = cx * 16 + k;
                        x2 = x1 + 2;
                     } else {
                        x1 = x2 = cx * 16 + (d[0] > 0 ? 16 : 0);
                        z1 = cz * 16 + k;
                        z2 = z1 + 2;
                     }

                     segx.add(new float[]{x1, top(x1, z1) + 0.12F, z1, x2, top(x2, z2) + 0.12F, z2});
                  }
               }
            }
         }

         a.edges = new float[segx.size() * 6];
         a.edgeAlpha = new float[segx.size()];

         for (int i = 0; i < segx.size(); i++) {
            System.arraycopy(segx.get(i), 0, a.edges, i * 6, 6);
            a.edgeAlpha[i] = 1.0F;
         }

         a.edgeCount = segx.size();
      }
   }

   private static float top(int x, int z) {
      return mc.world.getTopY(Type.MOTION_BLOCKING_NO_LEAVES, x, z);
   }

   @Override
   public void onRender(Render3D r) {
      if (mc.player != null) {
         int rgb = this.color.get().packed() & 16777215;
         float t = (float)(System.currentTimeMillis() % 100000L) / 1000.0F;
         float breathe = 0.85F + 0.15F * (float)Math.sin(t * 1.6);
         ObjectIterator var5 = this.flags.long2ObjectEntrySet().iterator();

         while (var5.hasNext()) {
            Entry<SusChunks.Flag> e = (Entry<SusChunks.Flag>)var5.next();
            int cx = ChunkPos.getPackedX(e.getLongKey());
            int cz = ChunkPos.getPackedZ(e.getLongKey());
            float al = ((SusChunks.Flag)e.getValue()).shown;
            ChunkMarker.draw(
               r, cx, cz, this.markerY.get().intValue(), rgb, this.fill.get().intValue() / 100.0F * al * breathe, this.edge.get().intValue() / 100.0F * al
            );
         }

         if (this.showGeodes.get()) {
            var5 = this.reads.values().iterator();

            while (var5.hasNext()) {
               SusChunks.Read rd = (SusChunks.Read)var5.next();
               SeedGeodes.Geode g = rd.geode();
               GeodeClock.Measure m = rd.m();
               int c = !m.known() ? 10128560 : (m.low() >= this.needed() ? rgb : 11824383);
               double gg = Math.max(1.0, mc.player.getEyePos().distanceTo(new Vec3d(g.x(), g.y(), g.z())) / 24.0);
               Glow.sprite(r, 0, g.x() + 0.5, g.y() + 0.5, g.z() + 0.5, 3.0 * gg, 0.0, Glow.argb(c, 0.5F), true);
               Glow.sprite(r, 5, g.x() + 0.5, g.y() + 0.5, g.z() + 0.5, 1.6 * gg, t * 0.4, Glow.argb(16777215, 0.8F), true);
            }
         }
      }
   }

   public static void renderHud(DrawContext c) {
      SusChunks m = instance;
      if (m != null && m.isActive() && m.labels.get() && mc.player != null && !mc.options.hudHidden) {
         float sw = c.getScaledWindowWidth();
         float sh = c.getScaledWindowHeight();
         Vec3d eye = mc.player.getEyePos();
         int rgb = m.color.get().packed() & 16777215;
         List<float[]> taken = new ArrayList<>();
         ObjectIterator var7 = m.flags.long2ObjectEntrySet().iterator();

         while (var7.hasNext()) {
            Entry<SusChunks.Flag> e = (Entry<SusChunks.Flag>)var7.next();
            SusChunks.Flag f = (SusChunks.Flag)e.getValue();
            if (f.tagged) {
               double x = ChunkPos.getPackedX(e.getLongKey()) * 16 + 8;
               double z = ChunkPos.getPackedZ(e.getLongKey()) * 16 + 8;
               double y = m.markerY.get().intValue() + 3.0;
               long ago = (System.currentTimeMillis() - f.time) / 60000L;
               tag(
                  c,
                  sw,
                  sh,
                  new Vec3d(x, y, z),
                  f.name,
                  Math.round(eye.distanceTo(new Vec3d(x, y, z))) + " m · " + f.sub + (ago > 0L ? " · " + ago + " min ago" : ""),
                  rgb,
                  f.shown,
                  taken
               );
            }
         }

         if (m.showGeodes.get()) {
            var7 = m.reads.values().iterator();

            while (var7.hasNext()) {
               SusChunks.Read rd = (SusChunks.Read)var7.next();
               SeedGeodes.Geode g = rd.geode();
               GeodeClock.Measure ms = rd.m();
               if (!(eye.squaredDistanceTo(g.x(), g.y(), g.z()) > 14400.0)) {
                  String pct = Math.round(ms.grownShare() * 100.0) + "% grown";
                  if (ms.seen() == 0) {
                     String under = "Geode · under the fake layer";
                     tag(c, sw, sh, new Vec3d(g.x() + 0.5, g.y() + 2.0, g.z() + 0.5), under, "go below Y 16 near it to read it", 9208480, 0.75F, taken);
                  } else {
                     String name = !ms.known()
                        ? "Geode · " + pct + " · only " + ms.seen() + " spots visible"
                        : "Geode · " + pct + " · " + hours(ms.full() ? ms.low() : ms.hours(), ms.full());
                     String sub = (ms.known() && !ms.full() ? String.format(Locale.ROOT, "%.1f–%.1f h · ", ms.low(), ms.high()) : "")
                        + ms.seen()
                        + " spots seen"
                        + (ms.grew() > 0 ? " · " + ms.grew() + " grew" : "")
                        + (ms.mined() > 0 ? " · " + ms.mined() + " picked" : "");
                     tag(c, sw, sh, new Vec3d(g.x() + 0.5, g.y() + 2.0, g.z() + 0.5), name, sub, 11824383, 0.9F, taken);
                  }
               }
            }
         }
      }
   }

   private static void tag(DrawContext c, float sw, float sh, Vec3d at, String name, String sub, int rgb, float al, List<float[]> taken) {
      float[] p = WorldLabel.project(mc, at, sw, sh);
      if (p != null && !(al < 0.05F)) {
         float nameW = CrispText.width(name, "inter-bold.ttf", 6.2F, 0.0F);
         float subW = CrispText.width(sub, "inter-regular.ttf", 5.4F, 0.0F);
         float w = nameW + subW + 26.0F;
         float h = 14.0F;
         float x0 = p[0] - w / 2.0F;
         float y0 = p[1] - h / 2.0F;

         for (float[] q : taken) {
            if (x0 < q[0] + q[2] + 3.0F && q[0] < x0 + w + 3.0F && y0 < q[1] + q[3] + 2.0F && q[1] < y0 + h + 2.0F) {
               return;
            }
         }

         taken.add(new float[]{x0, y0, w, h});
         Smooth.rect(c, Math.round(x0), Math.round(y0), Math.round(w), Math.round(h), 7, Math.round(al * 185.0F) << 24 | 1053208);
         Smooth.outline(c, Math.round(x0), Math.round(y0), Math.round(w), Math.round(h), 7, Math.round(al * 130.0F) << 24 | rgb);
         Smooth.softDot(c, x0 + 8.0F, y0 + h / 2.0F, 4.5F, Math.round(al * 110.0F) << 24 | rgb);
         Smooth.softDot(c, x0 + 8.0F, y0 + h / 2.0F, 2.0F, Math.round(al * 255.0F) << 24 | rgb);
         CrispText.draw(c, name, "inter-bold.ttf", x0 + 14.0F, y0 + 9.4F, 6.2F, 0.0F, Math.round(al * 255.0F) << 24 | 16119546);
         CrispText.draw(c, sub, "inter-regular.ttf", x0 + 20.0F + nameW, y0 + 9.2F, 5.4F, 0.0F, Math.round(al * 160.0F) << 24 | 16777215);
      }
   }

   @Override
   public String getInfoString() {
      if (!SeedWorld.ready()) {
         return "loading seed";
      } else {
         int read = 0;
         ObjectIterator geodes = this.reads.values().iterator();

         while (geodes.hasNext()) {
            SusChunks.Read rd = (SusChunks.Read)geodes.next();
            read += rd.m().known() ? 1 : 0;
         }

         String geodesx = read + "/" + this.total + " geodes read" + (this.working > 0 ? ", working out " + this.working : "");
         return this.flags.isEmpty() ? geodesx : this.flags.size() + " sus · " + geodesx;
      }
   }

   public String report() {
      StringBuilder b = new StringBuilder();
      ObjectIterator var2 = this.reads.values().iterator();

      while (var2.hasNext()) {
         SusChunks.Read rd = (SusChunks.Read)var2.next();
         GeodeClock.Measure m = rd.m();
         b.append(
            String.format(
               Locale.ROOT,
               " [geode %d %d %d seen %d useful %d full %d grew %d empty %d mined %d confirmed %d wrong %d hours %.2f (%.2f-%.2f)]",
               rd.geode().x(),
               rd.geode().y(),
               rd.geode().z(),
               m.seen(),
               m.useful(),
               m.grownSpots(),
               m.grew(),
               m.empty(),
               m.mined(),
               m.confirmed(),
               m.wrong(),
               m.hours(),
               m.low(),
               m.high()
            )
         );
      }

      for (SusChunks.Area a : this.areas) {
         StringBuilder cs = new StringBuilder();
         LongIterator var5 = a.chunks.iterator();

         while (var5.hasNext()) {
            long c = (Long)var5.next();
            cs.append(' ').append(ChunkPos.getPackedX(c)).append(',').append(ChunkPos.getPackedZ(c));
         }

         b.append(
            String.format(
               Locale.ROOT, " {AREA %.0f %.0f chunks %d hours %.1f%s geodes %d:%s}", a.cx, a.cz, a.chunks.size(), a.hours, a.atLeast ? "+" : "", a.geodes, cs
            )
         );
      }

      return b.toString();
   }

   static final class Area {
      LongOpenHashSet chunks = new LongOpenHashSet();
      double hours;
      boolean atLeast;
      int geodes;
      int mined;
      double cx;
      double cz;
      float shown;
      float[] verts = new float[0];
      int[] quads = new int[0];
      int[] colors = new int[0];
      int quadCount;
      float[] edges = new float[0];
      float[] edgeAlpha = new float[0];
      int edgeCount;
      int builtFor = -1;
      String lights;
   }

   static final class Flag {
      String name;
      String sub;
      boolean tagged;
      long time;
      float shown;
   }

   record Obs(int cx, int cz, GeodeClock.Measure m, SusChunks.Read from) {
   }

   record Read(SeedGeodes.Geode geode, GeodeClock.Measure m, long time, Long2ObjectOpenHashMap<GeodeClock.Measure> chunks) {
   }
}
