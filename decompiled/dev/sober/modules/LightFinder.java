package dev.sober.modules;

import dev.sober.SoberClient;
import dev.sober.mixin.ChunkLightProviderAccessor;
import dev.sober.mixin.ChunkToNibbleArrayMapAccessor;
import dev.sober.mixin.LightStorageAccessor;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.render.Color;
import dev.sober.render.Render3D;
import dev.sober.render.ShapeMode;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.ChunkToNibbleArrayMap;
import net.minecraft.world.chunk.light.ChunkLightProvider;

public class LightFinder extends Module {
   private final Setting<Integer> maxY = this.add(new IntSetting("Max Y", "Only show light below this Y level.", 0, -64, 320));
   private final Setting<Integer> minLight = this.add(new IntSetting("Min Light", "Minimum block light level to show.", 1, 1, 15));
   private final Setting<Integer> range = this.add(new IntSetting("Range", "Horizontal range in chunks.", 8, 1, 32));
   private final Setting<Integer> maxBlocks = this.add(new IntSetting("Max Blocks", "Limit of rendered blocks to keep the framerate up.", 20000, 100, 100000));
   private final Setting<Integer> updateInterval = this.add(new IntSetting("Update Interval", "Ticks between light scans.", 20, 1, 200));
   private final Setting<LightFinder.Show> show;
   private final Setting<ShapeMode> shapeMode;
   private final Setting<Color> dimColor;
   private final Setting<Color> brightColor;
   private volatile List<LightFinder.LitBlock> litBlocks;
   private volatile List<LightFinder.LitBlock> sources = List.of();
   private int timer;
   private long[] pendingKeys;
   private int pendingIndex;
   private int perTick;
   private List<LightFinder.LitBlock> building;
   private boolean first;

   public LightFinder() {
      super("Light Finder", "Finds torches, lanterns and other placed lights underground, through walls, for base finding.", Category.BASE_FINDING);
      this.group("Render");
      this.show = this.add(
         new EnumSetting<>("Show", "Sources marks each light (torch, lantern, glowstone). Lit Area outlines the space they light up.", LightFinder.Show.Sources)
      );
      this.shapeMode = this.add(new EnumSetting<>("Shape Mode", "How the lit area is drawn.", ShapeMode.Sides))
         .visible(() -> this.show.get() != LightFinder.Show.Sources);
      this.dimColor = this.add(new ColorSetting("Dim Color", "Color for light level 1.", new Color(255, 170, 60, 40)));
      this.brightColor = this.add(new ColorSetting("Bright Color", "Color for light level 15.", new Color(255, 214, 90, 150)));
      this.litBlocks = List.of();
      this.perTick = 1;
   }

   @Override
   public void onEnable() {
      this.timer = 0;
      this.litBlocks = List.of();
      this.sources = List.of();
      this.pendingKeys = null;
      this.building = null;
      this.first = true;
   }

   @Override
   public void onDisable() {
      this.litBlocks = List.of();
      this.pendingKeys = null;
      this.building = null;
   }

   @Override
   public void onTick() {
      try {
         if (this.pendingKeys == null) {
            if (this.timer-- > 0) {
               return;
            }

            long[] keys = this.arrays() == null ? new long[0] : this.arrays().keySet().toLongArray();
            if (this.first) {
               this.first = false;
               this.pendingKeys = keys;
               this.pendingIndex = 0;
               this.building = new ArrayList<>();
               this.collectStep(keys.length);
               return;
            }

            this.pendingKeys = keys;
            this.pendingIndex = 0;
            this.building = new ArrayList<>();
            this.perTick = Math.max(1, (keys.length + this.updateInterval.get() - 1) / Math.max(1, this.updateInterval.get()));
         }

         this.collectStep(this.perTick);
      } catch (Exception var2) {
         SoberClient.LOG.error("LightFinder failed to read light data", var2);
         this.litBlocks = List.of();
         this.pendingKeys = null;
         this.timer = this.updateInterval.get();
      }
   }

   private Long2ObjectMap<ChunkNibbleArray> arrays() {
      if (mc.world.getLightingProvider().get(LightType.BLOCK) instanceof ChunkLightProvider<?, ?> provider) {
         ChunkToNibbleArrayMap<? extends ChunkToNibbleArrayMap<?>> storage = (ChunkToNibbleArrayMap<? extends ChunkToNibbleArrayMap<?>>)((LightStorageAccessor)((ChunkLightProviderAccessor)provider)
               .sober$getLightStorage())
            .sober$getStorage();
         return ((ChunkToNibbleArrayMapAccessor)storage).sober$getArrays();
      } else {
         return null;
      }
   }

   private void collectStep(int count) {
      Long2ObjectMap<ChunkNibbleArray> arrays = this.arrays();
      int playerChunkX = mc.player.getChunkPos().x;
      int playerChunkZ = mc.player.getChunkPos().z;
      int chunkRange = this.range.get();
      int yLimit = this.maxY.get();
      int min = this.minLight.get();
      int limit = this.maxBlocks.get();
      List<LightFinder.LitBlock> result = this.building;
      int end = Math.min(this.pendingKeys.length, this.pendingIndex + count);
      boolean full = false;

      label77:
      while (this.pendingIndex < end && !full && arrays != null) {
         long key = this.pendingKeys[this.pendingIndex++];
         ChunkNibbleArray array = (ChunkNibbleArray)arrays.get(key);
         if (array != null && !array.isArrayUninitialized()) {
            ChunkSectionPos section = ChunkSectionPos.from(key);
            if (section.getMinY() < yLimit
               && Math.abs(section.getSectionX() - playerChunkX) <= chunkRange
               && Math.abs(section.getSectionZ() - playerChunkZ) <= chunkRange) {
               for (int x = 0; x < 16; x++) {
                  for (int y = 0; y < 16; y++) {
                     int worldY = section.getMinY() + y;
                     if (worldY >= yLimit) {
                        break;
                     }

                     for (int z = 0; z < 16; z++) {
                        int level = array.get(x, y, z);
                        if (level >= min) {
                           result.add(new LightFinder.LitBlock(section.getMinX() + x, worldY, section.getMinZ() + z, level));
                           if (result.size() >= limit) {
                              full = true;
                              continue label77;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (full || arrays == null || this.pendingIndex >= this.pendingKeys.length) {
         this.finish(result);
         this.pendingKeys = null;
         this.building = null;
         this.timer = 0;
      }
   }

   private void finish(List<LightFinder.LitBlock> all) {
      Long2IntOpenHashMap levels = new Long2IntOpenHashMap(all.size() * 2);

      for (LightFinder.LitBlock b : all) {
         levels.put(BlockPos.asLong(b.x, b.y, b.z), b.level);
      }

      List<LightFinder.LitBlock> shell = new ArrayList<>();
      List<LightFinder.LitBlock> found = new ArrayList<>();
      int[][] dirs = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

      for (LightFinder.LitBlock b : all) {
         boolean edge = false;
         boolean peak = b.level >= 9;

         for (int[] d : dirs) {
            int n = levels.getOrDefault(BlockPos.asLong(b.x + d[0], b.y + d[1], b.z + d[2]), 0);
            if (n == 0) {
               edge = true;
            }

            if (n > b.level) {
               peak = false;
            }
         }

         if (edge) {
            shell.add(b);
         }

         if (peak) {
            found.add(b);
         }
      }

      this.litBlocks = shell;
      this.sources = found;
   }

   @Override
   public void onRender(Render3D renderer) {
      if (this.show.get() != LightFinder.Show.LitArea) {
         for (LightFinder.LitBlock s : this.sources) {
            double cx = s.x + 0.5;
            double cy = s.y + 0.5;
            double cz = s.z + 0.5;
            float k = s.level / 15.0F;
            Color core = new Color(255, 214, 90, Math.round(90.0F + 80.0F * k));
            renderer.box(s.x + 0.2, s.y + 0.2, s.z + 0.2, s.x + 0.8, s.y + 0.8, s.z + 0.8, core, new Color(255, 236, 160, 230), ShapeMode.Both);
            renderer.billboardGlow(cx, cy, cz, 0.9 + 0.5 * k, new Color(255, 200, 80, Math.round(110.0F * k)), new Color(255, 160, 40, 0), 20);
         }
      }

      if (this.show.get() != LightFinder.Show.Sources) {
         Color dim = this.dimColor.get();
         Color bright = this.brightColor.get();
         Color[] palette = new Color[16];

         for (int level = 1; level < 16; level++) {
            palette[level] = dim.lerp(bright, (level - 1) / 14.0);
         }

         for (LightFinder.LitBlock block : this.litBlocks) {
            Color color = palette[Math.max(1, Math.min(15, block.level))];
            renderer.box(block.x, block.y, block.z, block.x + 1, block.y + 1, block.z + 1, color, color, this.shapeMode.get());
         }
      }
   }

   private record LitBlock(int x, int y, int z, int level) {
   }

   public static enum Show {
      Sources,
      LitArea,
      Both;
   }
}
