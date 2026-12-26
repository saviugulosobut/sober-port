package dusk.cord;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Vector3fc;

public final class FieldKit implements ClientModInitializer {
   static FieldKit kit;
   static final String STORAGE = "Chests,Trapped chests,Ender chests,Barrels,Shulkers,Hoppers";
   static final String MORE = "Furnaces,Dispensers,Spawners,Enchanting tables,Brewing stands,Beacons";
   final FieldKit.Storage storage = new FieldKit.Storage();
   final FieldKit.Blocks blocks = new FieldKit.Blocks();
   final FieldKit.Debug debug = new FieldKit.Debug();
   final FieldKit.Activity activity = new FieldKit.Activity();
   final List<FieldKit.Lens> lenses = List.of(this.storage, this.blocks, this.debug, this.activity);
   final Path file = FabricLoader.getInstance().getConfigDir().resolve("sober-field-kit.json");
   Object world;
   int scan;
   int tick;
   long lastLog;
   final Map<BlockPos, Integer> previous = new LinkedHashMap<>();
   final Map<BlockPos, Long> marks = new LinkedHashMap<>();
   final Map<BlockPos, Long> plants = new LinkedHashMap<>();
   private static Vec3d forward;
   private static Vec3d left;
   private static Vec3d up;
   private static double unit;

   static MinecraftClient game() {
      return MinecraftClient.getInstance();
   }

   static String family(String id) {
      if (id.endsWith("shulker_box")) {
         return "Shulkers";
      } else if (id.endsWith("_sign")) {
         return "Signs";
      } else if (id.endsWith("_bed")) {
         return "Beds";
      } else if (id.endsWith("_piston") || id.equals("piston")) {
         return "Pistons";
      } else if (!id.equals("blast_furnace") && !id.equals("smoker")) {
         if (id.endsWith("_ore")) {
            id = id.replace("deepslate_", "").replace("nether_gold", "gold").replace("_ore", "");
         }
         return switch (id) {
            case "chest" -> "Chests";
            case "trapped_chest" -> "Trapped chests";
            case "ender_chest" -> "Ender chests";
            case "barrel" -> "Barrels";
            case "hopper" -> "Hoppers";
            case "furnace" -> "Furnaces";
            case "dispenser", "dropper" -> "Dispensers";
            case "spawner", "trial_spawner" -> "Spawners";
            case "enchanting_table" -> "Enchanting tables";
            case "brewing_stand" -> "Brewing stands";
            case "ancient_debris" -> "Ancient debris";
            case "nether_portal" -> "Portals";
            case "crafting_table" -> "Crafting tables";
            case "beacon" -> "Beacons";
            case "obsidian" -> "Obsidian";
            case "diamond", "gold", "redstone", "iron", "copper", "coal", "emerald", "lapis" -> Character.toUpperCase(id.charAt(0)) + id.substring(1);
            default -> "Other entities";
         };
      } else {
         return "Furnaces";
      }
   }

   public void onInitializeClient() {
      JsonObject saved = new JsonObject();

      try {
         if (Files.exists(this.file)) {
            saved = JsonParser.parseString(Files.readString(this.file)).getAsJsonObject();
         }
      } catch (Exception var7) {
      }

      for (FieldKit.Lens l : this.lenses) {
         SoberClient.MODULES.add(l);
         if (saved.has(l.name)) {
            try {
               JsonObject v = saved.getAsJsonObject(l.name);

               for (Setting<?> s : l.getSettings()) {
                  if (v.has(s.name)) {
                     s.load(v.get(s.name));
                  }
               }

               l.setEnabledSilently(v.get("enabled").getAsBoolean());
            } catch (Exception var8) {
            }
         }

         l.refresh();

         for (Setting<?> sx : l.getSettings()) {
            sx.onChanged(vx -> {
               l.refresh();
               this.scan = 0;
               this.save();
            });
         }
      }

      kit = this;
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)mc -> this.step());
      WorldRenderEvents.END_MAIN.register((EndMain)ctx -> this.render(ctx.worldState().cameraRenderState.pos));
   }

   void save() {
      JsonObject root = new JsonObject();

      for (FieldKit.Lens l : this.lenses) {
         JsonObject o = new JsonObject();
         o.addProperty("enabled", l.isActive());

         for (Setting<?> s : l.getSettings()) {
            if (s != this.activity.mark && s != this.activity.clear) {
               o.add(s.name, s.save());
            }
         }

         root.add(l.name, o);
      }

      try {
         Files.writeString(this.file, root.toString());
      } catch (Exception var7) {
         System.err.println(var7);
      }
   }

   void reset() {
      this.marks.clear();
      this.plants.clear();
   }

   static void say(String text) {
      game().player.sendMessage(Text.literal(text), false);
   }

   static boolean near(BlockPos pos, int range) {
      return game().player.getBlockPos().getSquaredDistance(pos) <= range * range;
   }

   static void put(FieldKit.Lens l, BlockPos p, String type) {
      if (type != null && near(p, l.range.get()) && l.boxes.size() < l.limit.get()) {
         l.boxes.put(p.toImmutable(), type);
      }
   }

   static int spread(int n) {
      return n % 2 == 0 ? n / 2 : -(n + 1) / 2;
   }

   void step() {
      MinecraftClient mc = game();
      if (this.world != mc.world) {
         this.world = mc.world;
         this.reset();
         this.previous.clear();
         this.scan = 0;

         for (FieldKit.Lens l : this.lenses) {
            l.boxes.clear();
         }
      }

      if (this.world != null && mc.player != null) {
         BlockPos p = mc.player.getBlockPos();
         long now = System.nanoTime();
         if (this.activity.clear.get()) {
            this.reset();
            this.activity.clear.set(false);
         }

         if (this.activity.mark.get()) {
            this.activity.mark.set(false);
            if (this.activity.isActive()) {
               this.mark(p, "Manual");
            } else {
               say("Enable Activity Inspector first.");
            }
         }

         if (this.activity.isActive()) {
            while (this.marks.size() > this.activity.limit.get()) {
               this.marks.remove(this.marks.keySet().iterator().next());
            }

            this.marks.values().removeIf(t -> now - t > this.activity.life.get().intValue() * 1000000000L);
            this.plants.values().removeIf(t -> now - t > this.activity.window.get().intValue() * 1000000000L);
         }

         int radius = 0;

         for (FieldKit.Lens l : this.lenses) {
            if (l != this.activity && l.isActive()) {
               radius = Math.max(radius, l.range.get());
            }
         }

         if (radius != 0) {
            if (++this.tick % 10 == 1) {
               for (FieldKit.Lens lx : this.lenses) {
                  if (lx != this.activity && lx.isActive()) {
                     lx.boxes
                        .keySet()
                        .removeIf(posx -> !near(posx, l.range.get()) || !mc.world.isChunkLoaded(posx) || l.match(mc.world.getBlockState(posx)) == null);
                  }
               }
            }

            int side = (radius + 15) / 16 * 2 + 1;
            int rows = side * side;
            int top = Math.min(mc.world.getTopSectionCoord(), p.getY() + radius >> 4);
            int bottom = Math.max(mc.world.getBottomSectionCoord(), p.getY() - radius >> 4);
            if (top >= bottom) {
               int total = rows * (top - bottom + 1);
               int count = 0;

               for (int j = 0; j < Math.min(total, 48); j++) {
                  int i = this.scan % total;
                  this.scan = (i + 1) % total;
                  int x = (p.getX() >> 4) + spread(i % side);
                  int z = (p.getZ() >> 4) + spread(i / side % side);
                  int sy = bottom + Math.floorMod((p.getY() >> 4) - bottom + spread(i / rows), top - bottom + 1);
                  WorldChunk chunk = mc.world.getChunkManager().getChunk(x, z, ChunkStatus.FULL, false);
                  if (chunk != null) {
                     if (i < rows) {
                        for (Entry<BlockPos, BlockEntity> e : chunk.getBlockEntities().entrySet()) {
                           BlockState state = e.getValue().getCachedState();
                           if (this.storage.isActive()) {
                              put(this.storage, e.getKey(), this.storage.match(state));
                           }

                           if (this.debug.isActive()) {
                              put(this.debug, e.getKey(), this.debug.match(state));
                           }
                        }
                     }

                     boolean ores = this.blocks.isActive() && this.blocks.boxes.size() < this.blocks.limit.get();
                     boolean pistons = this.storage.isActive()
                        && (this.storage.include.get("Pistons").get() || !this.storage.ids.isEmpty())
                        && this.storage.boxes.size() < this.storage.limit.get();
                     if (ores || pistons) {
                        ChunkSection sec = chunk.getSection(mc.world.sectionCoordToIndex(sy));
                        if (!sec.isEmpty() && sec.hasAny(s -> ores && this.blocks.match(s) != null || pistons && this.storage.match(s) != null)) {
                           for (int n = 0; n < 4096; n++) {
                              int a = n & 15;
                              int b = n >> 8;
                              int c = n >> 4 & 15;
                              BlockState statex = sec.getBlockState(a, b, c);
                              if (!statex.isAir()) {
                                 String one = ores ? this.blocks.match(statex) : null;
                                 String two = pistons ? this.storage.match(statex) : null;
                                 if (one != null || two != null) {
                                    BlockPos pos = new BlockPos(x * 16 + a, sy * 16 + b, z * 16 + c);
                                    put(this.blocks, pos, one);
                                    put(this.storage, pos, two);
                                 }
                              }
                           }

                           if (++count == 2) {
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   void mark(BlockPos p, String reason) {
      BlockPos key = new BlockPos(p.getX() & -16, 0, p.getZ() & -16);
      if (this.marks.put(key, System.nanoTime()) == null && this.activity.alerts.get()) {
         say("Activity Inspector / " + reason + " / " + key.getX() + ", " + key.getZ());
      }

      while (this.marks.size() > this.activity.limit.get()) {
         this.marks.remove(this.marks.keySet().iterator().next());
      }
   }

   static boolean plant(String id) {
      return id.equals("short_grass") || id.equals("tall_grass");
   }

   public static void change(BlockPos p, BlockState before, BlockState after) {
      FieldKit f = kit;
      if (f != null && game().player != null && before != after && f.world == game().world) {
         FieldKit.Activity a = f.activity;
         if (a.isActive()) {
            BlockPos q = game().player.getBlockPos();
            if (Math.abs(q.getY() - p.getY()) <= a.vertical.get()
               && Math.abs(q.getX() - p.getX()) <= a.range.get()
               && Math.abs(q.getZ() - p.getZ()) <= a.range.get()) {
               String id = Registries.BLOCK.getId(after.getBlock()).getPath();
               if (a.kelp.get() && (id.equals("kelp") || id.equals("kelp_plant"))) {
                  f.mark(p, "Kelp");
               }

               if (a.grass.get() && id.equals("grass_block")) {
                  f.mark(p, "Grass block");
               }

               if (a.plants.get() && plant(id) && !plant(Registries.BLOCK.getId(before.getBlock()).getPath())) {
                  long now = System.nanoTime();
                  f.plants.put(p.toImmutable(), now);

                  while (f.plants.size() > 512) {
                     f.plants.remove(f.plants.keySet().iterator().next());
                  }

                  int count = 0;

                  for (Entry<BlockPos, Long> e : f.plants.entrySet()) {
                     if (now - e.getValue() <= a.window.get().intValue() * 1000000000L && e.getKey().getSquaredDistance(p) <= 64.0) {
                        if (++count >= a.amount.get()) {
                           f.mark(p, "Grass patch");
                           break;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void update(BlockEntityUpdateS2CPacket packet) {
      FieldKit f = kit;
      if (f != null && game().player != null && game().world != null) {
         FieldKit.Debug d = f.debug;
         BlockPos p = packet.getPos();
         if (d.isActive() && d.updates.get() && near(p, d.range.get()) && game().world.isChunkLoaded(p)) {
            BlockState state = game().world.getBlockState(p);
            if (d.match(state) != null) {
               int hash = Objects.hash(packet.getBlockEntityType(), packet.getNbt());
               if (!d.unique.get() || !Objects.equals(f.previous.put(p.toImmutable(), hash), hash)) {
                  if (f.previous.size() > 512) {
                     f.previous.remove(f.previous.keySet().iterator().next());
                  }

                  long now = System.nanoTime();
                  if (now - f.lastLog >= 300000000L) {
                     f.lastLog = now;
                     String text = d.nbt.get() ? String.valueOf(packet.getNbt()) : "";
                     say(
                        "Block update / "
                           + Registries.BLOCK.getId(state.getBlock()).getPath()
                           + " "
                           + p.toShortString()
                           + " "
                           + text.substring(0, Math.min(text.length(), 160))
                     );
                  }
               }
            }
         }
      }
   }

   private static Vec3d vector(Vector3fc v) {
      return new Vec3d(v.x(), v.y(), v.z());
   }

   void render(Vec3d eye) {
      MinecraftClient mc = game();
      if (mc.world != null && this.world == mc.world && mc.player != null && !mc.options.hudHidden) {
         Camera camera = mc.gameRenderer.getCamera();
         if (eye != null) {
            forward = vector(camera.getHorizontalPlane());
            left = vector(camera.getDiagonalPlane());
            up = vector(camera.getVerticalPlane());
            unit = Math.tan(Math.toRadians(mc.options.getFov().getValue().intValue() * 0.5)) / Math.max(1, mc.getWindow().getFramebufferHeight());
            float partial = camera.getLastTickProgress();
            Vec3d playerEye = mc.player.getCameraPosVec(partial);
            Vec3d origin = playerEye.subtract(eye);
            boolean detached = camera.isThirdPerson() || origin.lengthSquared() > 0.09;
            if (!detached) {
               for (Module m : SoberClient.MODULES.all()) {
                  if (m.isActive() && (m.getClass().getSimpleName().equals("Freecam") || m.getClass().getSimpleName().equals("Freelook"))) {
                     detached = true;
                     break;
                  }
               }
            }

            origin = detached ? origin.add(0.0, -0.35, 0.0) : forward.multiply(0.8);
            BufferBuilder buf = null;

            for (FieldKit.Lens l : this.lenses) {
               if (l.isActive()) {
                  if (l != this.activity) {
                     for (Entry<BlockPos, String> e : l.boxes.entrySet()) {
                        if (buf == null) {
                           buf = Gfx.begin();
                        }

                        Color col = l.individual.get() && l.palette.containsKey(e.getValue()) ? l.palette.get(e.getValue()).get() : l.color.get();
                        box(buf, Vec3d.of(e.getKey()).subtract(eye).add(0.015, 0.015, 0.015), 0.97, 0.97, l, col, origin);
                     }
                  } else if (this.activity.show.get()) {
                     for (BlockPos p : this.marks.keySet()) {
                        if (!(Math.abs(mc.player.getX() - p.getX() - 8.0) > this.activity.range.get() + 8)
                           && !(Math.abs(mc.player.getZ() - p.getZ() - 8.0) > this.activity.range.get() + 8)) {
                           if (buf == null) {
                              buf = Gfx.begin();
                           }

                           box(
                              buf,
                              new Vec3d(p.getX() + 0.03, SurfaceMarks.y(this.activity.y.get(), p), p.getZ() + 0.03).subtract(eye),
                              15.94,
                              this.activity.height.get().intValue(),
                              l,
                              l.color.get(),
                              origin
                           );
                        }
                     }
                  }
               }
            }

            if (buf != null) {
               Gfx.draw(Gfx.BLEND_NO_DEPTH, buf);
            }
         }
      }
   }

   static void box(BufferBuilder b, Vec3d a, double w, double h, FieldKit.Lens l, Color c, Vec3d origin) {
      Vec3d[] v = new Vec3d[8];

      for (int i = 0; i < 8; i++) {
         v[i] = a.add((i & 1) * w, (i >> 1 & 1) * h, (i >> 2) * w);
      }

      int ink = c.scaleAlpha(l.outlineAlpha.get().intValue() * 0.01).packed();
      double thick = l.outlineWidth.get().intValue() * 0.1;
      boolean inside = a.x <= 0.0 && a.x + w >= 0.0 && a.y <= 0.0 && a.y + h >= 0.0 && a.z <= 0.0 && a.z + w >= 0.0;
      if (!inside && l.style.get() != FieldKit.Look.Outline && l.fillAlpha.get() > 0) {
         int tint = c.scaleAlpha(l.fillAlpha.get().intValue() * (l.style.get() == FieldKit.Look.Solid ? 0.01 : 0.005)).packed();

         for (int i = 0; i < 3; i++) {
            int x = 1 << i;
            int y = 1 << (i + 1) % 3;
            int z = 1 << (i + 2) % 3;

            for (int k = 0; k <= x; k += x) {
               quad(b, v[k], v[k | y], v[k | y | z], v[k | z], tint);
            }
         }
      }

      if (thick > 0.0 && l.outlineAlpha.get() > 0) {
         for (int i = 0; i < 8; i++) {
            for (int j = 1; j <= 4; j *= 2) {
               if ((i & j) == 0) {
                  line(b, v[i], v[i | j], thick, ink);
               }
            }
         }
      }

      if (!inside && l.tracers.get() && l.traceAlpha.get() > 0) {
         line(b, origin, a.add(w / 2.0, h / 2.0, w / 2.0), l.traceWidth.get().intValue() * 0.1, c.scaleAlpha(l.traceAlpha.get().intValue() * 0.01).packed());
      }
   }

   static void line(BufferBuilder b, Vec3d u, Vec3d v, double t, int c) {
      double z0 = u.dotProduct(forward);
      double z1 = v.dotProduct(forward);
      double near = 0.055;
      if (!(z0 <= 0.055) || !(z1 <= 0.055)) {
         if (z0 < 0.055) {
            u = u.lerp(v, (0.055 - z0) / (z1 - z0));
            z0 = 0.055;
         }

         if (z1 < 0.055) {
            v = v.lerp(u, (0.055 - z1) / (z0 - z1));
            z1 = 0.055;
         }

         double dx = v.dotProduct(left) / z1 - u.dotProduct(left) / z0;
         double dy = v.dotProduct(up) / z1 - u.dotProduct(up) / z0;
         double len = Math.sqrt(dx * dx + dy * dy);
         if (!(len < 1.0E-7)) {
            double factor = unit * t / len;
            Vec3d screen = left.multiply(-dy * factor).add(up.multiply(dx * factor));
            Vec3d d0 = screen.multiply(z0);
            Vec3d d1 = screen.multiply(z1);
            quad(b, u.add(d0), v.add(d1), v.subtract(d1), u.subtract(d0), c);
         }
      }
   }

   static void quad(BufferBuilder b, Vec3d u, Vec3d v, Vec3d x, Vec3d y, int c) {
      vertex(b, u, c);
      vertex(b, v, c);
      vertex(b, x, c);
      vertex(b, y, c);
   }

   static void vertex(BufferBuilder b, Vec3d v, int c) {
      b.vertex((float)v.x, (float)v.y, (float)v.z).color(c);
   }

   static final class Activity extends FieldKit.Lens {
      Setting<Boolean> plants;
      Setting<Boolean> grass;
      Setting<Boolean> kelp;
      Setting<Boolean> alerts;
      Setting<Boolean> show;
      Setting<Boolean> mark;
      Setting<Boolean> clear;
      Setting<Integer> amount;
      Setting<Integer> window;
      Setting<Integer> life;
      Setting<Integer> y;
      Setting<Integer> height;
      Setting<Integer> vertical;

      Activity() {
         super("Activity Inspector", "Flag nearby grass and kelp changes. Flagged chunks show as sus chunks on the surface. Signals may be natural.", 16749130);
         this.group("Signals");
         this.plants = this.flag("Grass patches", true);
         this.grass = this.flag("Grass blocks", false);
         this.kelp = this.flag("Kelp changes", true);
         this.amount = this.num("Patch size", 3, 1, 12);
         this.window = this.num("Patch seconds", 5, 1, 30);
         this.vertical = this.num("Vertical range", 64, 8, 384);
         this.group("Sus chunks");
         this.show = this.flag("Show chunks", true);
         this.alerts = this.flag("Chat alerts", false);
         this.life = this.num("Lifetime seconds", 120, 5, 900);
         this.y = this.num("Fallback Y", 60, -64, 319);
         this.height = this.num("Plate height", 1, 1, 384);
         this.mark = this.flag("Mark here", false);
         this.clear = this.flag("Clear marks", false);
      }
   }

   static final class Blocks extends FieldKit.Lens {
      Blocks() {
         super("Block ESP", "Select ores, building blocks or custom IDs.", 5627647);
         this.types(
            "Diamond,Ancient debris",
            "Gold,Emerald,Redstone,Iron,Copper,Coal,Lapis,Obsidian,Portals,Crafting tables,Beds,Pistons,Beacons,Spawners,Chests,Trapped chests,Ender chests,Barrels,Shulkers,Hoppers"
         );
      }
   }

   static final class Debug extends FieldKit.Lens {
      Setting<Boolean> nbt;
      Setting<Boolean> unique;
      Setting<Boolean> updates;

      Debug() {
         super("Block Entity Debug", "Highlight loaded block entities and inspect updates locally.", 13802751);
         this.group("Updates");
         this.updates = this.flag("Print updates", false);
         this.nbt = this.flag("Show NBT", false);
         this.unique = this.flag("Deduplicate", true);
         this.types(
            "Chests,Trapped chests,Ender chests,Barrels,Shulkers,Hoppers,Furnaces,Dispensers,Spawners,Enchanting tables,Brewing stands,Beacons,Signs,Beds,Other entities",
            "Pistons"
         );
      }
   }

   static class Lens extends Module {
      final Setting<Integer> range;
      final Setting<Integer> limit;
      final Setting<Boolean> tracers;
      final Setting<Integer> outlineWidth;
      final Setting<Integer> traceWidth;
      final Setting<Integer> outlineAlpha;
      final Setting<Integer> traceAlpha;
      final Setting<Integer> fillAlpha;
      final Setting<FieldKit.Look> style;
      final Setting<Color> color;
      final Map<String, Setting<Boolean>> include = new LinkedHashMap<>();
      final Map<String, Setting<Color>> palette = new HashMap<>();
      final Map<BlockPos, String> boxes = new LinkedHashMap<>();
      Setting<String> custom;
      final Map<BlockState, String> cache = new IdentityHashMap<>();
      Set<String> ids = Set.of();
      Setting<Boolean> individual;

      Lens(String name, String help, int rgb) {
         super(name, help, Category.BASE_FINDING);
         this.group("Appearance");
         this.color = this.add(new ColorSetting("Color", "Open the color wheel", Color.fromPacked(-536870912 | rgb)));
         this.style = this.add(new EnumSetting<>("Shape", "Filled glass, outline or solid", FieldKit.Look.Glass));
         this.outlineWidth = this.add(new IntSetting("Outline width", "Tenths of a screen pixel. 10 = 1 pixel", 10, 0, 50));
         this.outlineAlpha = this.add(new IntSetting("Outline opacity", "Edge strength in percent", 64, 0, 100));
         this.fillAlpha = this.add(
            new IntSetting("Fill opacity", "Solid uses full strength. Glass halves it. Outline has no fill.", name.equals("Activity Inspector") ? 4 : 9, 0, 100)
         );
         this.tracers = this.flag("Tracers", false);
         this.traceWidth = this.add(new IntSetting("Tracer width", "Tenths of a screen pixel. 10 = 1 pixel", 8, 1, 40)).visible(this.tracers::get);
         this.traceAlpha = this.add(new IntSetting("Tracer opacity", "Line strength in percent", 28, 0, 100)).visible(this.tracers::get);
         this.range = this.num("Range", 48, 8, 128);
         this.limit = this.num("Marker limit", 96, 1, 256);
      }

      Setting<Integer> num(String label, int n, int a, int b) {
         return this.add(new IntSetting(label, label, n, a, b));
      }

      Setting<Boolean> flag(String label, boolean on) {
         return this.add(new BoolSetting(label, label, on));
      }

      void types(String defaults, String others) {
         this.group("Show blocks");

         for (String name : (defaults + "," + others).split(",")) {
            Setting<Boolean> toggle = this.flag(name, Arrays.asList(defaults.split(",")).contains(name));
            this.include.put(name, toggle);
         }

         this.custom = this.add(new StringSetting("Other IDs", "Comma separated, e.g. minecraft:beacon,stone", ""));
         this.group("Individual colors");
         Setting<Boolean> per = this.flag("Per type", false);

         for (Entry<String, Setting<Boolean>> e : this.include.entrySet()) {
            this.palette
               .put(
                  e.getKey(),
                  this.add(new ColorSetting(e.getKey() + " color", "Override color", this.color.get())).visible(() -> per.get() && e.getValue().get())
               );
         }

         this.individual = per;
      }

      void refresh() {
         this.boxes.clear();
         this.cache.clear();
         if (this.custom != null) {
            this.ids = new HashSet<>();

            for (String id : this.custom.get().toLowerCase(Locale.ROOT).split("[, ]+")) {
               if (!id.isBlank()) {
                  this.ids.add(id.contains(":") ? id : "minecraft:" + id);
               }
            }
         }
      }

      String match(BlockState state) {
         if (this.cache.containsKey(state)) {
            return this.cache.get(state);
         } else {
            String result = this.resolve(state);
            this.cache.put(state, result);
            return result;
         }
      }

      String resolve(BlockState state) {
         Identifier id = Registries.BLOCK.getId(state.getBlock());
         if (this.ids.contains(id.toString())) {
            return "Other";
         } else {
            String key = FieldKit.family(id.getPath());
            Setting<Boolean> s = this.include.get(key);
            return s != null && s.get() ? key : null;
         }
      }

      @Override
      public void onEnable() {
         this.refresh();
         if (FieldKit.kit != null) {
            FieldKit.kit.save();
         }
      }

      @Override
      public void onDisable() {
         this.boxes.clear();
         if (FieldKit.kit != null) {
            if (this == FieldKit.kit.activity) {
               FieldKit.kit.reset();
            }

            FieldKit.kit.save();
         }
      }
   }

   static enum Look {
      Glass,
      Outline,
      Solid;
   }

   static final class Storage extends FieldKit.Lens {
      Storage() {
         super("Storage ESP", "Highlight selected containers in loaded chunks.", 16761443);
         this.types(
            "Chests,Trapped chests,Ender chests,Barrels,Shulkers,Hoppers", "Furnaces,Dispensers,Spawners,Enchanting tables,Brewing stands,Beacons,Pistons"
         );
      }
   }
}
