package dev.sober.util;

import dev.sober.SoberClient;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import net.minecraft.class_11897;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.CheckedRandom;
import net.minecraft.util.math.random.ChunkRandom;
import net.minecraft.util.math.random.RandomSeed;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.gen.carver.CarverContext;
import net.minecraft.world.gen.carver.CarvingMask;
import net.minecraft.world.gen.carver.ConfiguredCarver;
import net.minecraft.world.gen.chunk.AquiferSampler;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.chunk.AquiferSampler.FluidLevel;
import net.minecraft.world.gen.noise.NoiseConfig;

public final class SeedCarvers {
   private static final ExecutorService WORKER = Executors.newFixedThreadPool(2, r -> {
      Thread t = new Thread(r, "Sober seed carvers");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static final Long2ObjectOpenHashMap<CarvingMask> CHUNKS = new Long2ObjectOpenHashMap();
   private static final Set<Long> PENDING = ConcurrentHashMap.newKeySet();
   private static long forSeed = Long.MIN_VALUE;
   private static volatile boolean warned;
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

   private SeedCarvers() {
   }

   public static CarvingMask in(int cx, int cz) {
      if (SeedWorld.ready() && MinecraftClient.getInstance().world != null) {
         long key = ChunkPos.toLong(cx, cz);
         synchronized (CHUNKS) {
            if (forSeed != SeedWorld.seed()) {
               forSeed = SeedWorld.seed();
               CHUNKS.clear();
               PENDING.clear();
            }

            CarvingMask m = (CarvingMask)CHUNKS.get(key);
            if (m != null) {
               return m;
            }
         }

         if (PENDING.size() < 4000 && PENDING.add(key)) {
            DynamicRegistryManager registries = MinecraftClient.getInstance().world.getRegistryManager();
            long seed = SeedWorld.seed();
            WORKER.execute(() -> {
               try {
                  CarvingMask m = carve(cx, cz, seed, registries);
                  synchronized (CHUNKS) {
                     if (forSeed == seed) {
                        if (CHUNKS.size() > 6000) {
                           CHUNKS.clear();
                        }

                        CHUNKS.put(key, m);
                     }
                  }
               } catch (Throwable var15) {
                  if (!warned) {
                     warned = true;
                     SoberClient.LOG.warn("Seed carvers failed", var15);
                  }
               } finally {
                  PENDING.remove(key);
               }
            });
         }

         return null;
      } else {
         return null;
      }
   }

   public static boolean cut(int x, int y, int z) {
      CarvingMask m = in(x >> 4, z >> 4);
      return m != null && y >= -64 && y < 320 && m.get(x & 15, y, z & 15);
   }

   public static CarvingMask carve(int cx, int cz, long seed, DynamicRegistryManager registries) {
      NoiseChunkGenerator gen = SeedWorld.generator();
      NoiseConfig noise = SeedWorld.noise();
      ChunkPos pos = new ChunkPos(cx, cz);
      ProtoChunk chunk = new ProtoChunk(pos, UpgradeData.NO_UPGRADE_DATA, OVERWORLD, class_11897.method_74159(registries), null);
      ChunkSection[] sections = chunk.getSectionArray();

      for (int s = 0; s < 13 && s < sections.length; s++) {
         ChunkSection sec = sections[s];

         for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
               for (int x = 0; x < 16; x++) {
                  sec.setBlockState(x, y, z, s < 4 ? Blocks.DEEPSLATE.getDefaultState() : Blocks.STONE.getDefaultState(), false);
               }
            }
         }
      }

      CarvingMask mask = chunk.getOrCreateCarvingMask(net.minecraft.world.gen.GenerationStep.Carver.AIR);
      AquiferSampler aquifer = AquiferSampler.seaLevel((x, y, z) -> new FluidLevel(Integer.MIN_VALUE, Blocks.AIR.getDefaultState()));
      CarverContext context = new CarverContext(gen, registries, OVERWORLD, null, noise, null);
      ChunkRandom random = new ChunkRandom(new CheckedRandom(RandomSeed.getSeed()));
      Function<BlockPos, RegistryEntry<Biome>> biomeAt = p -> gen.getBiomeSource()
         .getBiome(BiomeCoords.fromBlock(p.getX()), BiomeCoords.fromBlock(p.getY()), BiomeCoords.fromBlock(p.getZ()), noise.getMultiNoiseSampler());

      for (int dx = -8; dx <= 8; dx++) {
         for (int dz = -8; dz <= 8; dz++) {
            ChunkPos from = new ChunkPos(cx + dx, cz + dz);
            RegistryEntry<Biome> biome = gen.getBiomeSource()
               .getBiome(BiomeCoords.fromBlock(from.getStartX()), 0, BiomeCoords.fromBlock(from.getStartZ()), noise.getMultiNoiseSampler());
            int index = 0;

            for (RegistryEntry<ConfiguredCarver<?>> entry : biome.value().getGenerationSettings().getCarversForStep(net.minecraft.world.gen.GenerationStep.Carver.AIR)) {
               ConfiguredCarver<?> carver = entry.value();
               random.setCarverSeed(seed + index, from.x, from.z);
               if (carver.shouldCarve(random)) {
                  carver.carve(context, chunk, biomeAt, random, aquifer, from, mask);
               }

               index++;
            }
         }
      }

      return mask;
   }
}
