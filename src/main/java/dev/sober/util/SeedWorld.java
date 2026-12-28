package dev.sober.util;

import dev.sober.SoberClient;
import java.lang.reflect.Constructor;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.biome.source.MultiNoiseBiomeSource;
import net.minecraft.world.biome.source.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.biome.source.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.minecraft.world.gen.densityfunction.DensityFunction.DensityFunctionVisitor;
import net.minecraft.world.gen.densityfunction.DensityFunction.UnblendedNoisePos;
import net.minecraft.world.gen.noise.NoiseConfig;

public final class SeedWorld {
   private static final ExecutorService WORKER = Executors.newFixedThreadPool(2, r -> {
      Thread t = new Thread(r, "Sober seed world");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static final ExecutorService URGENT = Executors.newFixedThreadPool(2, r -> {
      Thread t = new Thread(r, "Sober seed world (near)");
      t.setDaemon(true);
      return t;
   });
   private static long seed = Long.MIN_VALUE;
   private static volatile NoiseChunkGenerator generator;
   private static volatile NoiseConfig config;
   private static volatile boolean failed;
   private static volatile boolean building;
   private static volatile WrapperLookup registries;
   private static final HeightLimitView OVERWORLD = new HeightLimitView() {
      @Override
      public int getHeight() {
         return 384;
      }

      @Override
      public int getBottomY() {
         return -64;
      }
   };
   private static final Map<Long, boolean[]> COLUMNS = new LinkedHashMap<Long, boolean[]>(4096, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<Long, boolean[]> eldest) {
         return this.size() > 60000;
      }
   };
   private static final Set<Long> PENDING = ConcurrentHashMap.newKeySet();
   private static final Set<Long> PENDING_NEAR = ConcurrentHashMap.newKeySet();
   private static volatile DensityFunction exact;
   private static NoiseConfig exactFor;
   private static volatile boolean exactWarned;
   private static final ExecutorService CAVE_WORKER = Executors.newFixedThreadPool(3, r -> {
      Thread t = new Thread(r, "Sober seed caves");
      t.setDaemon(true);
      return t;
   });
   private static final Map<Long, boolean[]> CAVES = new LinkedHashMap<Long, boolean[]>(4096, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<Long, boolean[]> eldest) {
         return this.size() > 80000;
      }
   };
   private static final Set<Long> CAVE_PENDING = ConcurrentHashMap.newKeySet();
   private static long caveSeed = Long.MIN_VALUE;
   private static volatile boolean caveFailWarned;

   private SeedWorld() {
   }

   public static synchronized void use(long next) {
      if (next != seed || generator == null && !failed && !building) {
         seed = next;
         generator = null;
         config = null;
         failed = false;
         synchronized (COLUMNS) {
            COLUMNS.clear();
         }

         PENDING.clear();
         PENDING_NEAR.clear();
         building = true;
         CompletableFuture.runAsync(
            () -> {
               try {
                  WrapperLookup lookup = BuiltinRegistries.createWrapperLookup();
                  Reference<ChunkGeneratorSettings> settings = lookup.getWrapperOrThrow(RegistryKeys.CHUNK_GENERATOR_SETTINGS)
                     .getOrThrow(ChunkGeneratorSettings.OVERWORLD);
                  Reference<MultiNoiseBiomeSourceParameterList> params = lookup.getWrapperOrThrow(RegistryKeys.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST)
                     .getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD);
                  NoiseChunkGenerator gen = new NoiseChunkGenerator(MultiNoiseBiomeSource.create(params), settings);
                  NoiseConfig noise = NoiseConfig.create(lookup.createRegistryLookup(), ChunkGeneratorSettings.OVERWORLD, next);
                  if (seed == next) {
                     registries = lookup;
                     config = noise;
                     generator = gen;
                     SoberClient.LOG.info("Seed world ready for seed {}", next);
                  }
               } catch (Throwable var10) {
                  failed = true;
                  SoberClient.LOG.error("Could not build the seed world", var10);
               } finally {
                  if (seed == next) {
                     building = false;
                  }
               }
            },
            WORKER
         );
      }
   }

   public static long seed() {
      return seed;
   }

   public static NoiseChunkGenerator generator() {
      return generator;
   }

   public static NoiseConfig noise() {
      return config;
   }

   public static WrapperLookup registries() {
      return registries;
   }

   private static DensityFunction buildExact(NoiseConfig cfg) {
      try {
         ChunkGeneratorSettings settings = generator.getSettings().value();
         String name = FabricLoader.getInstance().getMappingResolver().mapClassName("intermediary", "net.minecraft.class_7138$class_7271");
         Constructor<?> ctor = Class.forName(name).getDeclaredConstructor(NoiseConfig.class, long.class, boolean.class);
         ctor.setAccessible(true);
         DensityFunctionVisitor wiring = (DensityFunctionVisitor)ctor.newInstance(cfg, seed, settings.usesLegacyRandom());
         return ExactDensity.of(settings.noiseRouter().finalDensity().apply(wiring));
      } catch (Throwable var6) {
         if (!exactWarned) {
            exactWarned = true;
            SoberClient.LOG.warn("Exact terrain could not be built, using the plain terrain function", var6);
         }

         try {
            return ExactDensity.of(cfg.getNoiseRouter().finalDensity());
         } catch (Throwable var5) {
            return cfg.getNoiseRouter().finalDensity();
         }
      }
   }

   public static double density(int x, int y, int z) {
      NoiseConfig cfg = config;
      DensityFunction f = exact;
      if (f == null || exactFor != cfg) {
         synchronized (SeedWorld.class) {
            if (exact == null || exactFor != cfg) {
               exact = buildExact(cfg);
               exactFor = cfg;
            }

            f = exact;
         }
      }

      return f.sample(new UnblendedNoisePos(x, y, z));
   }

   public static boolean solidNow(int x, int y, int z) {
      return y < -63 ? true : density(x, y, z) > 0.0;
   }

   public static boolean[] caves(int x, int z) {
      if (!ready()) {
         return null;
      } else {
         long k = key(x, z);
         synchronized (CAVES) {
            if (caveSeed != seed) {
               caveSeed = seed;
               CAVES.clear();
               CAVE_PENDING.clear();
            }

            boolean[] c = CAVES.get(k);
            if (c != null) {
               return c;
            }
         }

         if (CAVE_PENDING.size() < 30000 && CAVE_PENDING.add(k)) {
            NoiseConfig cfg = config;
            long forSeed = seed;
            CAVE_WORKER.execute(() -> {
               try {
                  boolean[] out = new boolean[32];

                  for (int l = 0; l < 32; l++) {
                     int y = -64 + l * 2;
                     out[l] = y > -60 && density(x, y, z) <= 0.0;
                  }

                  synchronized (CAVES) {
                     if (forSeed == seed) {
                        CAVES.put(k, out);
                     }
                  }
               } catch (Throwable var15) {
                  if (!caveFailWarned) {
                     caveFailWarned = true;
                     SoberClient.LOG.warn("Seed cave column failed", var15);
                  }
               } finally {
                  CAVE_PENDING.remove(k);
               }
            });
         }

         return null;
      }
   }

   public static boolean ready() {
      return generator != null && config != null;
   }

   public static int cached() {
      synchronized (COLUMNS) {
         return COLUMNS.size();
      }
   }

   public static int pending() {
      return PENDING.size();
   }

   public static boolean failed() {
      return failed;
   }

   private static long key(int x, int z) {
      return (long)x << 32 | z & 4294967295L;
   }

   public static int solid(int x, int y, int z) {
      boolean[] col = column(x, z, false);
      if (col == null) {
         return -1;
      } else {
         int i = y + 64;
         return i >= 0 && i < col.length ? (col[i] ? 1 : 0) : -1;
      }
   }

   public static int solidNear(int x, int y, int z) {
      boolean[] col = column(x, z, true);
      if (col == null) {
         return -1;
      } else {
         int i = y + 64;
         return i >= 0 && i < col.length ? (col[i] ? 1 : 0) : -1;
      }
   }

   public static boolean[] column(int x, int z) {
      return column(x, z, false);
   }

   public static boolean[] column(int x, int z, boolean near) {
      if (!ready()) {
         return null;
      } else {
         long k = key(x, z);
         boolean[] col;
         synchronized (COLUMNS) {
            col = COLUMNS.get(k);
         }

         if (col != null) {
            return col;
         } else {
            Set<Long> pending = near ? PENDING_NEAR : PENDING;
            if (near && PENDING.contains(k)) {
               pending = PENDING_NEAR;
            }

            if (pending.size() < (near ? 4000 : 20000) && pending.add(k)) {
               Set<Long> mine = pending;
               NoiseChunkGenerator gen = generator;
               NoiseConfig cfg = config;
               CompletableFuture.runAsync(() -> {
                  try {
                     VerticalBlockSample sample = gen.getColumnSample(x, z, OVERWORLD, cfg);
                     DensityFunction density = cfg.getNoiseRouter().finalDensity();
                     boolean[] out = new boolean[384];

                     for (int y = -64; y < 40; y++) {
                        out[y + 64] = y < -59 || density(x, y, z) > 0.0;
                     }

                     for (int y = 40; y < 320; y++) {
                        BlockState s = sample.getState(y);
                        out[y + 64] = !s.isAir() && s.getFluidState().isEmpty();
                     }

                     synchronized (COLUMNS) {
                        COLUMNS.put(k, out);
                     }
                  } catch (Throwable var18) {
                  } finally {
                     mine.remove(k);
                  }
               }, near ? URGENT : WORKER);
            }

            return null;
         }
      }
   }

   public static int surface(int x, int z) {
      boolean[] col = column(x, z);
      if (col == null) {
         return Integer.MIN_VALUE;
      } else {
         for (int i = col.length - 1; i >= 0; i--) {
            if (col[i]) {
               return i - 64;
            }
         }

         return -64;
      }
   }
}
