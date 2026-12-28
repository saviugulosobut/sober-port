package dev.sober.util;

import dev.sober.SoberClient;
import dev.sober.mixin.ChunkGeneratorAccessor;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongListIterator;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.ChunkRandom;
import net.minecraft.util.math.random.RandomSeed;
import net.minecraft.util.math.random.Xoroshiro128PlusPlusRandom;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep.Feature;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.feature.UndergroundPlacedFeatures;
import net.minecraft.world.gen.feature.util.PlacedFeatureIndexer.IndexedFeatures;
import net.minecraft.world.gen.noise.NoiseConfig;

public final class SeedGeodes {
   private static final ExecutorService WORKER = Executors.newFixedThreadPool(Math.max(1, Math.min(2, Runtime.getRuntime().availableProcessors() / 4)), r -> {
      Thread t = new Thread(r, "Sober seed geodes");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static final Long2ObjectOpenHashMap<Optional<SeedGeodes.Geode>> CHUNKS = new Long2ObjectOpenHashMap();
   private static final Set<Long> PENDING = ConcurrentHashMap.newKeySet();
   private static long forSeed = Long.MIN_VALUE;
   private static volatile RegistryEntry<PlacedFeature> feature;
   private static volatile int index = -1;
   private static final Map<String, String> ALIAS = new HashMap<>();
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

   public static int stage(BlockState s) {
      if (s.isOf(Blocks.SMALL_AMETHYST_BUD)) {
         return 1;
      } else if (s.isOf(Blocks.MEDIUM_AMETHYST_BUD)) {
         return 2;
      } else if (s.isOf(Blocks.LARGE_AMETHYST_BUD)) {
         return 3;
      } else if (s.isOf(Blocks.AMETHYST_CLUSTER)) {
         return 4;
      } else {
         return !s.isAir() && (!s.isOf(Blocks.WATER) || !s.getFluidState().isStill()) ? -1 : 0;
      }
   }

   private SeedGeodes() {
   }

   private static synchronized boolean prepare() {
      if (!SeedWorld.ready()) {
         return false;
      } else {
         if (forSeed != SeedWorld.seed()) {
            forSeed = SeedWorld.seed();
            synchronized (CHUNKS) {
               CHUNKS.clear();
            }

            PENDING.clear();
            feature = null;
            index = -1;
         }

         if (feature == null) {
            try {
               RegistryEntry<PlacedFeature> f = SeedWorld.registries()
                  .getWrapperOrThrow(RegistryKeys.PLACED_FEATURE)
                  .getOrThrow(UndergroundPlacedFeatures.AMETHYST_GEODE);
               List<IndexedFeatures> lists = ((ChunkGeneratorAccessor)(Object)SeedWorld.generator()).sober$indexedFeatures().get();
               int step = Feature.LOCAL_MODIFICATIONS.ordinal();
               index = lists.get(step).indexMapping().applyAsInt(f.value());
               feature = f;
               SoberClient.LOG.info("Seed geodes: amethyst geode is feature {} of step {}", index, step);
            } catch (Throwable var3) {
               SoberClient.LOG.error("Seed geodes could not find the geode feature", var3);
               return false;
            }
         }

         return true;
      }
   }

   public static Optional<SeedGeodes.Geode> in(int cx, int cz) {
      if (!prepare()) {
         return null;
      } else {
         long key = ChunkPos.toLong(cx, cz);
         synchronized (CHUNKS) {
            Optional<SeedGeodes.Geode> g = (Optional<SeedGeodes.Geode>)CHUNKS.get(key);
            if (g != null) {
               return g;
            }
         }

         if (PENDING.size() < 2000 && PENDING.add(key)) {
            WORKER.execute(() -> {
               Optional<SeedGeodes.Geode> g;
               try {
                  gx = Optional.ofNullable(generate(cx, cz));
               } catch (Throwable var7) {
                  SoberClient.LOG.warn("Seed geode failed at chunk {} {}: {}", new Object[]{cx, cz, var7.toString()});
                  gx = Optional.empty();
               }

               synchronized (CHUNKS) {
                  if (CHUNKS.size() > 50000) {
                     CHUNKS.clear();
                  }

                  CHUNKS.put(key, gx);
               }

               PENDING.remove(key);
            });
         }

         return null;
      }
   }

   public static SeedGeodes.Geode generateNow(int cx, int cz) {
      return prepare() ? generate(cx, cz) : null;
   }

   private static SeedGeodes.Geode generate(int cx, int cz) {
      long seed = SeedWorld.seed();
      NoiseChunkGenerator gen = SeedWorld.generator();
      NoiseConfig noise = SeedWorld.noise();
      ChunkRandom random = new ChunkRandom(new Xoroshiro128PlusPlusRandom(RandomSeed.getSeed()));
      long population = random.setPopulationSeed(seed, cx * 16, cz * 16);
      random.setDecoratorSeed(population, index, Feature.LOCAL_MODIFICATIONS.ordinal());
      SeedGeodes.Stand world = new SeedGeodes.Stand(seed, gen, noise);
      StructureWorldAccess access = (StructureWorldAccess)Proxy.newProxyInstance(
         StructureWorldAccess.class.getClassLoader(), new Class[]{StructureWorldAccess.class}, world
      );
      boolean made = feature.value().generate(access, gen, random, new BlockPos(cx * 16, -64, cz * 16));
      if (made && !world.placed.isEmpty()) {
         LongArrayList budding = new LongArrayList();
         int buds = 0;
         int startClusters = 0;
         long sx = 0L;
         long sy = 0L;
         long sz = 0L;
         int n = 0;
         ObjectIterator faceSides = world.placed.long2ObjectEntrySet().iterator();

         while (faceSides.hasNext()) {
            Entry<BlockState> e = (Entry<BlockState>)faceSides.next();
            BlockState s = (BlockState)e.getValue();
            BlockPos p = BlockPos.fromLong(e.getLongKey());
            if (s.isOf(Blocks.BUDDING_AMETHYST)) {
               budding.add(e.getLongKey());
            } else if (s.isOf(Blocks.AMETHYST_CLUSTER)) {
               startClusters++;
               buds++;
            } else if (s.isOf(Blocks.SMALL_AMETHYST_BUD) || s.isOf(Blocks.MEDIUM_AMETHYST_BUD) || s.isOf(Blocks.LARGE_AMETHYST_BUD)) {
               buds++;
            }

            if (s.isOf(Blocks.AMETHYST_BLOCK) || s.isOf(Blocks.BUDDING_AMETHYST)) {
               sx += p.getX();
               sy += p.getY();
               sz += p.getZ();
               n++;
            }
         }

         if (!budding.isEmpty() && n != 0) {
            Long2IntLinkedOpenHashMap faceSidesx = new Long2IntLinkedOpenHashMap();
            LongListIterator var33 = budding.iterator();

            while (var33.hasNext()) {
               long b = (Long)var33.next();
               BlockPos px = BlockPos.fromLong(b);

               for (Direction d : Direction.values()) {
                  BlockPos q = px.offset(d);
                  if (stage(world.state(q)) >= 0) {
                     faceSidesx.addTo(q.asLong(), 1);
                  }
               }
            }

            long[] faces = new long[faceSidesx.size()];
            byte[] start = new byte[faces.length];
            byte[] sides = new byte[faces.length];
            int i = 0;

            for (ObjectBidirectionalIterator var39 = faceSidesx.long2IntEntrySet().iterator(); var39.hasNext(); i++) {
               it.unimi.dsi.fastutil.longs.Long2IntMap.Entry ex = (it.unimi.dsi.fastutil.longs.Long2IntMap.Entry)var39.next();
               faces[i] = ex.getLongKey();
               start[i] = (byte)stage(world.state(BlockPos.fromLong(ex.getLongKey())));
               sides[i] = (byte)ex.getIntValue();
            }

            return new SeedGeodes.Geode(
               (int)(sx / n), (int)(sy / n), (int)(sz / n), budding.size(), faces.length, buds, startClusters, budding.toLongArray(), faces, start, sides
            );
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   static {
      ALIAS.put("method_10278", "getBlockState");
      ALIAS.put("method_10462", "getBlockState");
      ALIAS.put("method_10943", "getHeight");
      ALIAS.put("method_11371", "getSeed");
      ALIAS.put("method_11681", "getBlockState");
      ALIAS.put("method_11713", "getHeight");
      ALIAS.put("method_12010", "setBlockState");
      ALIAS.put("method_12234", "getFluidState");
      ALIAS.put("method_12254", "getBlockState");
      ALIAS.put("method_12255", "getFluidState");
      ALIAS.put("method_12256", "setBlockState");
      ALIAS.put("method_12497", "getSeed");
      ALIAS.put("method_12578", "getBlockState");
      ALIAS.put("method_13153", "setBlockState");
      ALIAS.put("method_13964", "getHeight");
      ALIAS.put("method_14286", "getBlockState");
      ALIAS.put("method_14326", "getBiome");
      ALIAS.put("method_15759", "getBlockState");
      ALIAS.put("method_15763", "getHeight");
      ALIAS.put("method_15788", "getHeight");
      ALIAS.put("method_16358", "testBlockState");
      ALIAS.put("method_16397", "getHeight");
      ALIAS.put("method_16675", "setBlockState");
      ALIAS.put("method_1669", "getHeight");
      ALIAS.put("method_17397", "getHeight");
      ALIAS.put("method_17413", "getSeed");
      ALIAS.put("method_17682", "getHeight");
      ALIAS.put("method_17686", "getHeight");
      ALIAS.put("method_1810", "getHeight");
      ALIAS.put("method_1818", "getHeight");
      ALIAS.put("method_2032", "getHeight");
      ALIAS.put("method_20784", "getHeight");
      ALIAS.put("method_20785", "getHeight");
      ALIAS.put("method_22347", "isAir");
      ALIAS.put("method_22352", "breakBlock");
      ALIAS.put("method_22393", "getBiome");
      ALIAS.put("method_23377", "getHeight");
      ALIAS.put("method_23753", "getBiome");
      ALIAS.put("method_25364", "getHeight");
      ALIAS.put("method_26215", "isAir");
      ALIAS.put("method_26227", "getFluidState");
      ALIAS.put("method_26993", "getHeight");
      ALIAS.put("method_28028", "getSeed");
      ALIAS.put("method_2899", "breakBlock");
      ALIAS.put("method_29050", "getHeight");
      ALIAS.put("method_30092", "setBlockState");
      ALIAS.put("method_30093", "breakBlock");
      ALIAS.put("method_30394", "getHeight");
      ALIAS.put("method_30458", "getHeight");
      ALIAS.put("method_30461", "getBlockState");
      ALIAS.put("method_30496", "getHeight");
      ALIAS.put("method_31597", "getTopSectionCoord");
      ALIAS.put("method_31600", "getTopYInclusive");
      ALIAS.put("method_31605", "getHeight");
      ALIAS.put("method_31607", "getBottomY");
      ALIAS.put("method_31687", "scheduleBlockTick");
      ALIAS.put("method_31928", "getHeight");
      ALIAS.put("method_31929", "getBottomY");
      ALIAS.put("method_32661", "getHeight");
      ALIAS.put("method_32891", "getBottomSectionCoord");
      ALIAS.put("method_32992", "getHeight");
      ALIAS.put("method_33004", "getHeight");
      ALIAS.put("method_3320", "getHeight");
      ALIAS.put("method_33868", "getBottomY");
      ALIAS.put("method_33946", "getBlockState");
      ALIAS.put("method_35237", "testFluidState");
      ALIAS.put("method_35303", "getHeight");
      ALIAS.put("method_35361", "getBottomY");
      ALIAS.put("method_35946", "setBlockState");
      ALIAS.put("method_35947", "setBlockState");
      ALIAS.put("method_35980", "getBlockState");
      ALIAS.put("method_35984", "setBlockState");
      ALIAS.put("method_35986", "setBlockState");
      ALIAS.put("method_36044", "removeBlock");
      ALIAS.put("method_36972", "setCurrentlyGeneratingStructureName");
      ALIAS.put("method_37368", "isValidForSetBlock");
      ALIAS.put("method_38109", "getBiome");
      ALIAS.put("method_38293", "getBiome");
      ALIAS.put("method_38318", "getBlockState");
      ALIAS.put("method_38323", "getBlockState");
      ALIAS.put("method_39001", "getSeed");
      ALIAS.put("method_39344", "getHeight");
      ALIAS.put("method_39963", "getBlockState");
      ALIAS.put("method_40371", "isAir");
      ALIAS.put("method_41945", "setBlockState");
      ALIAS.put("method_4323", "getHeight");
      ALIAS.put("method_43235", "getSeed");
      ALIAS.put("method_43236", "getSeed");
      ALIAS.put("method_43311", "getBlockState");
      ALIAS.put("method_43317", "isAir");
      ALIAS.put("method_4507", "getHeight");
      ALIAS.put("method_4555", "getHeight");
      ALIAS.put("method_45815", "getHeight");
      ALIAS.put("method_46422", "getHeight");
      ALIAS.put("method_46728", "getBiome");
      ALIAS.put("method_48725", "getSeed");
      ALIAS.put("method_48883", "setBlockState");
      ALIAS.put("method_48884", "getBlockState");
      ALIAS.put("method_49714", "getHeight");
      ALIAS.put("method_53475", "getHeight");
      ALIAS.put("method_54455", "setBlockState");
      ALIAS.put("method_54456", "getBlockState");
      ALIAS.put("method_57623", "getBlockState");
      ALIAS.put("method_57761", "getHeight");
      ALIAS.put("method_59992", "getHeight");
      ALIAS.put("method_59996", "getHeight");
      ALIAS.put("method_61630", "getHeight");
      ALIAS.put("method_61816", "getBlockState");
      ALIAS.put("method_61817", "getBlockState");
      ALIAS.put("method_61983", "getHeight");
      ALIAS.put("method_64310", "scheduleBlockTick");
      ALIAS.put("method_64311", "scheduleBlockTick");
      ALIAS.put("method_64312", "scheduleFluidTick");
      ALIAS.put("method_64313", "scheduleFluidTick");
      ALIAS.put("method_65370", "getBlockState");
      ALIAS.put("method_65582", "getSeed");
      ALIAS.put("method_66433", "getHeight");
      ALIAS.put("method_66475", "getBlockState");
      ALIAS.put("method_66480", "setBlockState");
      ALIAS.put("method_6962", "getBlockState");
      ALIAS.put("method_72095", "getHeight");
      ALIAS.put("method_75301", "getHeight");
      ALIAS.put("method_75823", "getHeight");
      ALIAS.put("method_76622", "getHeight");
      ALIAS.put("method_8158", "getHeight");
      ALIAS.put("method_8316", "getFluidState");
      ALIAS.put("method_8320", "getBlockState");
      ALIAS.put("method_8412", "getSeed");
      ALIAS.put("method_8501", "setBlockState");
      ALIAS.put("method_8650", "removeBlock");
      ALIAS.put("method_8651", "breakBlock");
      ALIAS.put("method_8652", "setBlockState");
      ALIAS.put("method_9494", "getBlockState");
      ALIAS.put("method_9495", "setBlockState");
      ALIAS.put("method_9545", "getFluidState");
      ALIAS.put("method_9655", "getBlockState");
   }

   public record Geode(
      int x, int y, int z, int budding, int faces, int buds, int startClusters, long[] buddingBlocks, long[] faceBlocks, byte[] faceStart, byte[] faceSides
   ) {
   }

   static final class Stand implements InvocationHandler {
      Function<BlockPos, BlockState> base;
      BiFunction<Integer, Integer, Object> chunks;
      final Long2ObjectOpenHashMap<BlockState> placed = new Long2ObjectOpenHashMap();
      private final Long2ObjectOpenHashMap<BlockState> terrain = new Long2ObjectOpenHashMap();
      private final long seed;
      private final NoiseChunkGenerator gen;
      private final NoiseConfig noise;
      private static final Set<String> WARNED = new HashSet<>();
      private final Long2ObjectOpenHashMap<VerticalBlockSample> columns = new Long2ObjectOpenHashMap();

      Stand(long seed, NoiseChunkGenerator gen, NoiseConfig noise) {
         this.seed = seed;
         this.gen = gen;
         this.noise = noise;
      }

      VerticalBlockSample column(int x, int z) {
         long k = (long)x << 32 | z & 4294967295L;
         VerticalBlockSample c = (VerticalBlockSample)this.columns.get(k);
         if (c == null) {
            c = this.gen.getColumnSample(x, z, SeedGeodes.OVERWORLD, this.noise);
            this.columns.put(k, c);
         }

         return c;
      }

      BlockState state(BlockPos pos) {
         long k = pos.asLong();
         BlockState s = (BlockState)this.placed.get(k);
         if (s != null) {
            return s;
         } else {
            s = (BlockState)this.terrain.get(k);
            if (s == null && this.base != null) {
               s = this.base.apply(pos);
               if (s != null) {
                  return s;
               }
            }

            if (s == null) {
               int y = pos.getY();
               if (y <= -64) {
                  s = Blocks.BEDROCK.getDefaultState();
               } else if (SeedWorld.solidNow(pos.getX(), y, pos.getZ())) {
                  s = y < 0 ? Blocks.DEEPSLATE.getDefaultState() : Blocks.STONE.getDefaultState();
               } else {
                  BlockState fluid = this.column(pos.getX(), pos.getZ()).getState(y);
                  if (!fluid.isOf(Blocks.WATER) && !fluid.isOf(Blocks.LAVA)) {
                     s = y < -54 ? Blocks.LAVA.getDefaultState() : Blocks.CAVE_AIR.getDefaultState();
                  } else {
                     s = fluid;
                  }
               }

               this.terrain.put(k, s);
            }

            return s;
         }
      }

      @Override
      public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
         if (this.chunks != null && args != null && args.length >= 1 && Chunk.class.isAssignableFrom(method.getReturnType())) {
            if (args.length >= 2 && args[0] instanceof Integer x && args[1] instanceof Integer z) {
               return this.chunks.apply(x, z);
            }

            if (args[0] instanceof BlockPos p) {
               return this.chunks.apply(p.getX() >> 4, p.getZ() >> 4);
            }
         }

         if (this.chunks != null
            && args != null
            && args.length == 3
            && method.getReturnType() == int.class
            && args[0] instanceof Type type
            && args[1] instanceof Integer x
            && args[2] instanceof Integer z
            && this.chunks.apply(x >> 4, z >> 4) instanceof Chunk ch) {
            return ch.sampleHeightmap(type, x & 15, z & 15) + 1;
         } else {
            String name = SeedGeodes.ALIAS.getOrDefault(method.getName(), method.getName());
            switch (name) {
               case "getBlockState":
                  return this.state((BlockPos)args[0]);
               case "getFluidState":
                  return this.state((BlockPos)args[0]).getFluidState();
               case "setBlockState":
                  this.placed.put(((BlockPos)args[0]).asLong(), (BlockState)args[1]);
                  return true;
               case "removeBlock":
               case "breakBlock":
                  this.placed.put(((BlockPos)args[0]).asLong(), Blocks.AIR.getDefaultState());
                  return true;
               case "testBlockState":
                  return ((Predicate)args[1]).test(this.state((BlockPos)args[0]));
               case "testFluidState":
                  return ((Predicate)args[1]).test(this.state((BlockPos)args[0]).getFluidState());
               case "isAir":
                  return this.state((BlockPos)args[0]).isAir();
               case "getBottomY":
                  return -64;
               case "getHeight":
                  return 384;
               case "getTopYInclusive":
                  return 319;
               case "getBottomSectionCoord":
                  return -4;
               case "getTopSectionCoord":
                  return 20;
               case "getSeed":
                  return this.seed;
               case "isValidForSetBlock":
                  return true;
               case "getBiome":
                  BlockPos p = (BlockPos)args[0];
                  return this.gen
                     .getBiomeSource()
                     .getBiome(
                        BiomeCoords.fromBlock(p.getX()), BiomeCoords.fromBlock(p.getY()), BiomeCoords.fromBlock(p.getZ()), this.noise.getMultiNoiseSampler()
                     );
               case "scheduleBlockTick":
               case "scheduleFluidTick":
               case "setCurrentlyGeneratingStructureName":
                  return null;
               case "hashCode":
                  return System.identityHashCode(proxy);
               case "equals":
                  return proxy == args[0];
               case "toString":
                  return "SeedGeodes.Stand";
               default:
                  if (method.isDefault()) {
                     return InvocationHandler.invokeDefault(proxy, method, args);
                  } else {
                     synchronized (WARNED) {
                        if (WARNED.add(name)) {
                           SoberClient.LOG.info("Seed geodes: stand in world asked for {}", name);
                        }
                     }

                     Class<?> r = method.getReturnType();
                     if (r == boolean.class) {
                        return false;
                     } else if (r == int.class) {
                        return 0;
                     } else if (r == long.class) {
                        return 0L;
                     } else if (r == float.class) {
                        return 0.0F;
                     } else {
                        return r == double.class ? 0.0 : null;
                     }
                  }
            }
         }
      }
   }
}
