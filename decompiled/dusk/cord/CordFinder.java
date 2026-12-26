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
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3fc;

public final class CordFinder extends Module implements ClientModInitializer {
   private final Setting<Integer> interval;
   private final Setting<Integer> slotNumber;
   private final Setting<Boolean> refill;
   private final BoostPace pace = new BoostPace();
   private InventoryScreen refillScreen;
   private int retry;
   private final Setting<String> overworld;
   private final Setting<String> nether;
   private final Setting<String> end;
   private final Setting<Color> color;
   private final Setting<CordFinder.Beam> beam;
   private final Setting<CordFinder.PathStyle> path;
   private Path file;
   private final BlockDodge dodge = new BlockDodge();
   private final Setting<Boolean> steer;
   private final Setting<Boolean> boost;
   private final Setting<Boolean> dodgeEnabled;
   private Vec3d target;
   private Vec3d previous;
   private Vec3d start;
   private Vec3d forward;
   private Vec3d side;
   private Vec3d up;
   private World world;
   private Object rider;
   private double length;
   private final Route.Checkpoints checkpoints = new Route.Checkpoints();
   private double yawRate;
   private double pitchRate;
   private boolean levelGuide;

   public CordFinder() {
      super("Cord Finder", "Enter X Y Z for each dimension. Blank disables a target.", Category.BASE_FINDING);
      this.group("Destinations (X Y Z)");
      this.overworld = this.destination("Overworld");
      this.nether = this.destination("Nether");
      this.end = this.destination("End");
      this.group("Appearance");
      this.color = this.add(new ColorSetting("Color", "Beam and guide color", new Color(53, 230, 255, 255)));
      this.beam = this.add(new EnumSetting<>("Beam", "Destination marker", CordFinder.Beam.Beacon));
      this.path = this.add(new EnumSetting<>("Path", "Direct line through terrain", CordFinder.PathStyle.Arrows));
      this.group("Elytra - hold sneak to pause");
      this.steer = this.add(new BoolSetting("Auto Fly", "Cruise at target Y and climb over water. Enable Block Dodge for terrain.", false));
      this.dodgeEnabled = this.add(new BoolSetting("Block Dodge", "Steer around terrain during Auto Fly. Water checks stay on.", false));
      this.boost = this.add(new BoolSetting("Auto Rockets", "Paced boosts at checkpoints and on slow detours.", false));
      this.interval = this.add(new IntSetting("Boost gap", "Minimum seconds between rockets", 3, 2, 8));
      this.refill = this.add(new BoolSetting("Auto Refill", "Swap inventory rockets into the chosen slot when the hotbar runs out", false));
      this.slotNumber = this.add(new IntSetting("Rocket slot", "Hotbar position, counted from the left", 9, 1, 9));
   }

   private Setting<String> destination(String name) {
      return this.add(new StringSetting(name, "Block coordinates, e.g. -120 64 350. Clear to remove.", ""));
   }

   public void onInitializeClient() {
      SoberClient.MODULES.add(this);
      Path config = FabricLoader.getInstance().getConfigDir().resolve("sober-cord-finder.json");
      if (Files.isRegularFile(config)) {
         try {
            JsonObject data = JsonParser.parseString(Files.readString(config)).getAsJsonObject();

            for (Setting<?> setting : this.getSettings()) {
               if (data.has(setting.name)) {
                  setting.load(data.get(setting.name));
               }
            }

            if (!data.has("Block Dodge") && data.has("blockDodge")) {
               this.dodgeEnabled.set(data.get("blockDodge").getAsBoolean());
            }

            if (data.has("enabled")) {
               this.setEnabledSilently(data.get("enabled").getAsBoolean());
            }
         } catch (Exception var5) {
            System.err.println("Cord Finder load: " + var5);
         }
      }

      this.file = config;

      for (Setting<?> settingx : this.getSettings()) {
         settingx.onChanged(value -> {
            this.dodge.reset();
            this.save();
         });
      }

      ClientTickEvents.END_CLIENT_TICK.register(this::tick);
      WorldRenderEvents.END_MAIN.register((EndMain)context -> {
         if (this.isActive() && client().world != null && client().player != null) {
            this.draw();
         }
      });
   }

   @Override
   public void onEnable() {
      this.save();
   }

   @Override
   public void onDisable() {
      this.resetRoute();
      this.save();
   }

   private void save() {
      if (this.file != null) {
         try {
            JsonObject data = new JsonObject();

            for (Setting<?> setting : this.getSettings()) {
               data.add(setting.name, setting.save());
            }

            data.addProperty("enabled", this.isActive());
            Files.writeString(this.file, data.toString());
         } catch (Exception var4) {
            System.err.println("Cord Finder save: " + var4);
         }
      }
   }

   private static MinecraftClient client() {
      return MinecraftClient.getInstance();
   }

   public static Vec3d parse(String text) {
      String[] parts = text.trim().split("(?:\\s*,\\s*|\\s+)");
      if (parts.length != 3) {
         return null;
      } else {
         try {
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            int z = Integer.parseInt(parts[2]);
            return Math.abs((long)x) <= 30000000L && Math.abs((long)z) <= 30000000L && y >= -2048 && y <= 2047 ? new Vec3d(x + 0.5, y, z + 0.5) : null;
         } catch (NumberFormatException var5) {
            return null;
         }
      }
   }

   private void resetSteering() {
      this.dodge.reset();
      this.yawRate = this.pitchRate = 0.0;
   }

   private void resetRoute() {
      this.resetSteering();
      this.pace.cancel();
      this.target = this.previous = this.start = null;
      this.world = null;
      this.rider = null;
   }

   private double height() {
      return this.beam.get() == CordFinder.Beam.Post ? 3.0 : 96.0;
   }

   private void anchor(Vec3d pos) {
      this.checkpoints.reset();
      this.levelGuide = this.steer.get() && client().player.isGliding();
      this.start = this.levelGuide ? new Vec3d(pos.x, this.target.y, pos.z) : pos;
      Vec3d delta = this.target.subtract(this.start);
      this.length = delta.length();
      this.forward = delta.normalize();
      this.side = this.forward.crossProduct(new Vec3d(0.0, 1.0, 0.0)).normalize();
      if (this.side.lengthSquared() < 0.01) {
         this.side = new Vec3d(1.0, 0.0, 0.0);
      }

      this.up = this.side.crossProduct(this.forward);
   }

   private static int findRocket(ClientPlayerEntity player, int from, int to) {
      for (int i = from; i < to; i++) {
         if (player.getInventory().getStack(i).isOf(Items.FIREWORK_ROCKET)) {
            return i;
         }
      }

      return -1;
   }

   private boolean mayRefill(MinecraftClient game) {
      ClientPlayerEntity p = game.player;
      return p != null
         && p == this.rider
         && game.world == this.world
         && p.isAlive()
         && p.isGliding()
         && !p.isSpectator()
         && !p.isUsingItem()
         && !p.isSneaking()
         && !p.isTouchingWater()
         && game.isWindowFocused()
         && game.interactionManager != null
         && this.isActive()
         && this.boost.get()
         && this.refill.get()
         && p.currentScreenHandler == p.playerScreenHandler
         && p.playerScreenHandler.getCursorStack().isEmpty()
         && !p.getOffHandStack().isOf(Items.FIREWORK_ROCKET)
         && findRocket(p, 0, 9) < 0;
   }

   private void refillTick(MinecraftClient game) {
      InventoryScreen screen = this.refillScreen;
      this.refillScreen = null;
      if (game.currentScreen == screen) {
         try {
            if (this.mayRefill(game)) {
               int from = findRocket(game.player, 9, 36);
               if (from >= 0) {
                  game.interactionManager.clickSlot(game.player.playerScreenHandler.syncId, from, this.slotNumber.get() - 1, SlotActionType.SWAP, game.player);
               }

               return;
            }
         } finally {
            if (game.currentScreen == screen) {
               screen.close();
            }
         }
      }
   }

   private void tick(MinecraftClient game) {
      if (this.refillScreen != null) {
         this.refillTick(game);
      } else {
         if (this.retry > 0) {
            this.retry--;
         }

         ClientPlayerEntity player = game.player;
         if (this.isActive()
            && player != null
            && game.world != null
            && player.isAlive()
            && !player.isSpectator()
            && game.currentScreen == null
            && !game.isPaused()
            && game.isWindowFocused()) {
            RegistryKey<World> dim = game.world.getRegistryKey();
            Setting<String> slot = dim.equals(World.OVERWORLD)
               ? this.overworld
               : (dim.equals(World.NETHER) ? this.nether : (dim.equals(World.END) ? this.end : null));
            Vec3d point = slot == null ? null : parse(slot.get());
            if (point == null) {
               this.resetRoute();
            } else {
               Vec3d pos = player.getEntityPos();
               if (this.world != game.world || this.rider != player || !point.equals(this.target) || this.previous.squaredDistanceTo(pos) > 4096.0) {
                  this.resetRoute();
                  this.world = game.world;
                  this.rider = player;
                  this.target = point;
                  this.previous = pos;
                  this.anchor(pos);
               }

               Vec3d rel = this.previous.subtract(point);
               Vec3d motion = pos.subtract(this.previous);
               this.previous = pos;
               if (Route.touches(rel.x, rel.y, rel.z, motion.x, motion.y, motion.z, this.height())) {
                  this.resetRoute();
                  slot.set("");
                  game.inGameHud.setOverlayMessage(Text.literal("Point reached"), false);
               } else {
                  Vec3d offset = pos.subtract(this.start);
                  if (this.levelGuide) {
                     offset = new Vec3d(offset.x, 0.0, offset.z);
                  }

                  double along = offset.dotProduct(this.forward);
                  if (this.levelGuide != (this.steer.get() && player.isGliding())
                     || along < -12.0
                     || along >= this.length
                     || offset.subtract(this.forward.multiply(along)).lengthSquared() > 144.0) {
                     this.anchor(pos);
                     along = 0.0;
                  }
                  int every = switch ((CordFinder.PathStyle)this.path.get()) {
                     case Arrows -> 2;
                     case Tunnel, Both -> 1;
                     case Off -> 0;
                  };
                  boolean checkpoint = this.checkpoints.cross(along, this.length, every);
                  if (player.isGliding() && !player.isSneaking() && !player.isTouchingWater()) {
                     Vec3d delta = point.subtract(pos);
                     Vec3d velocity = player.getVelocity();
                     double horizontal = delta.horizontalLength();
                     boolean climbing = false;
                     if (this.steer.get()) {
                        double yaw = horizontal <= 0.1 ? player.getYaw() : Math.toDegrees(Math.atan2(-delta.x, delta.z));
                        double pitch = FlightPlan.cruise(delta.y, velocity.y);
                        FlightPlan.Heading heading = new FlightPlan.Heading(yaw, pitch);
                        climbing = this.dodge.waterAhead(game, heading);
                        if (climbing) {
                           heading = new FlightPlan.Heading(yaw, Math.min(-23.0, pitch));
                        }

                        if (!this.dodgeEnabled.get() && !climbing) {
                           this.dodge.reset();
                        } else {
                           heading = this.dodge.choose(game, heading, Math.max(12.0, delta.length()));
                           if (heading == null) {
                              this.yawRate = this.pitchRate = 0.0;
                              return;
                           }
                        }

                        this.yawRate = FlightPlan.ease(FlightPlan.wrap(heading.yaw() - player.getYaw()), this.yawRate, 6.0);
                        this.pitchRate = FlightPlan.ease(heading.pitch() - player.getPitch(), this.pitchRate, climbing ? 5.0 : 3.0);
                        player.setYaw((float)(player.getYaw() + this.yawRate));
                        player.setPitch((float)(player.getPitch() + this.pitchRate));
                     } else {
                        this.resetSteering();
                     }

                     if (!this.boost.get() || game.interactionManager == null || player.isUsingItem()) {
                        this.pace.cancel();
                     } else if (this.retry == 0 && this.mayRefill(game) && findRocket(player, 9, 36) >= 0) {
                        this.retry = 40;
                        this.refillScreen = new InventoryScreen(player);
                        game.setScreen(this.refillScreen);
                     } else {
                        long now = System.nanoTime();
                        boolean detour = this.dodge.diverting() || climbing;
                        if (this.pace.ready(now, this.interval.get(), checkpoint, detour, velocity.length(), delta.length())) {
                           if (!climbing || !(player.getPitch() > -12.0F)) {
                              if (detour || !(player.getRotationVector().dotProduct(delta.normalize()) < 0.85)) {
                                 if (this.dodge.clearForBoost(game, detour)) {
                                    PlayerInventory inventory = player.getInventory();
                                    int old = inventory.getSelectedSlot();
                                    Hand hand = Hand.MAIN_HAND;
                                    if (!player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
                                       if (player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
                                          hand = Hand.OFF_HAND;
                                       } else {
                                          if (!this.refill.get()) {
                                             return;
                                          }

                                          int preferred = this.slotNumber.get() - 1;
                                          int rocketIndex = inventory.getStack(preferred).isOf(Items.FIREWORK_ROCKET) ? preferred : findRocket(player, 0, 9);
                                          if (rocketIndex < 0) {
                                             return;
                                          }

                                          inventory.setSelectedSlot(rocketIndex);
                                       }
                                    }

                                    try {
                                       if (game.interactionManager.interactItem(player, hand).isAccepted()) {
                                          this.pace.used(now);
                                       }
                                    } finally {
                                       if (inventory.getSelectedSlot() != old) {
                                          inventory.setSelectedSlot(old);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  } else {
                     this.resetSteering();
                     this.pace.cancel();
                  }
               }
            }
         } else {
            this.resetRoute();
         }
      }
   }

   private static int tint(int rgb, double alpha) {
      return rgb | (int)Math.clamp(alpha, 0.0, 255.0) << 24;
   }

   private void draw() {
      if (this.target != null && client().world == this.world && client().player == this.rider) {
         Camera cam = client().gameRenderer.getCamera();
         Vec3d camera = cam.getCameraPos();
         Vec3d base = this.target.subtract(camera);
         int rgb = this.color.get().packed() & 16777215;
         int ice = this.color.get().lerp(Color.WHITE, 0.72).packed() & 16777215;
         double time = System.nanoTime() * 1.0E-9;
         BufferBuilder b = Gfx.begin();
         double progress = camera.subtract(this.start).dotProduct(this.forward);
         if (this.path.get() != CordFinder.PathStyle.Off) {
            double first = Route.first(progress);

            for (double d = first; d < Math.min(this.length - 3.0, first + 200.0); d += 25.0) {
               double gap = d - progress;
               double fade = Route.fade(gap) * Route.fade((201.0 - gap) * 0.3);
               if (!(fade <= 0.0)) {
                  Vec3d center = this.start.add(this.forward.multiply(d)).subtract(camera).add(0.0, this.levelGuide ? 0.0 : 0.8, 0.0);
                  if (this.path.get() != CordFinder.PathStyle.Tunnel) {
                     for (int i = 0; i < 2; i++) {
                        Vec3d tip = center.add(this.up.multiply(0.24 - i * 0.58)).subtract(this.forward.multiply(i * 0.55));
                        double opacity = fade * (0.85 + 0.15 * Math.sin(time * 3.0 - d * 0.04 - i * 0.6)) * (1.0 - i * 0.45);

                        for (int sign = -1; sign <= 1; sign += 2) {
                           Vec3d wing = tip.add(this.side.multiply(0.94 * sign)).subtract(this.forward.multiply(1.1)).subtract(this.up.multiply(0.48));
                           this.line(b, wing, tip, 0.23, tint(rgb, 38.0 * opacity));
                           this.line(b, wing, tip, 0.105, tint(rgb, 230.0 * opacity));
                           this.line(b, wing, tip, 0.041, tint(ice, 245.0 * opacity));
                        }
                     }
                  }

                  if (this.path.get() != CordFinder.PathStyle.Arrows) {
                     this.ring(b, center, this.side, this.up, 2.4, 0.045, tint(rgb, 155.0 * fade));
                  }
               }
            }
         }

         double height = this.height();
         Vec3d top = base.add(0.0, height, 0.0);
         double pulse = 0.5 + 0.5 * Math.sin(time * 3.4);
         double scale = Math.clamp(base.horizontalLength() * 0.002, 1.0, 3.0);

         for (int layer = 6; layer >= 1; layer--) {
            this.line(b, base, top, scale * (0.09 + layer * layer * 0.018) * (0.91 + 0.17 * pulse), tint(rgb, 12 + (6 - layer) * 6));
         }

         this.line(b, base, top, scale * 0.107, tint(rgb, 206.0));
         this.line(b, base, top, scale * (0.026 + 0.018 * pulse), tint(ice, 193.0 + 60.0 * pulse));
         Vec3d east = new Vec3d(1.0, 0.0, 0.0);
         Vec3d south = new Vec3d(0.0, 0.0, 1.0);
         this.ring(b, base.add(0.0, 0.05, 0.0), east, south, 1.05, 0.036, tint(rgb, 211.0));
         double wave = time * 0.65 % 1.0;
         this.ring(b, base.add(0.0, 0.06, 0.0), east, south, 1.05 + wave * 1.65, 0.05, tint(rgb, 175.0 * (1.0 - wave)));
         int count = this.beam.get() == CordFinder.Beam.Post ? 1 : 5;

         for (int i = 0; i < count; i++) {
            double phase = (wave + i) / count;
            double glow = Math.sin(phase * Math.PI);
            Vec3d p = base.add(0.0, height * phase, 0.0);
            double extent = height / count * 0.11;
            this.line(b, p.add(0.0, -extent, 0.0), p.add(0.0, extent, 0.0), scale * 0.14, tint(ice, 110.0 * glow));
            float size = (float)(scale * (0.65 + glow * 0.6));
            Vector3fc l = cam.getDiagonalPlane();
            Vector3fc u = cam.getVerticalPlane();
            Gfx.softDisc(
               b,
               (float)p.x,
               (float)p.y,
               (float)p.z,
               l.x() * size,
               l.y() * size,
               l.z() * size,
               u.x() * size,
               u.y() * size,
               u.z() * size,
               tint(rgb, glow * this.color.get().a() * 0.68),
               20
            );
         }

         if (this.beam.get() == CordFinder.Beam.Post) {
            this.line(b, top.subtract(this.side.multiply(0.65)), top.add(this.side.multiply(0.65)), 0.09, tint(ice, 244.0));
         } else if (this.beam.get() == CordFinder.Beam.Lightning) {
            for (int arm = 0; arm < 3; arm++) {
               Vec3d last = base;

               for (int i = 1; i <= 20; i++) {
                  double a = arm * 2.094 + i * 0.35 + time * 0.9;
                  double radius = Math.sin(i * Math.PI / 20.0) * (1.3 + 0.54 * Math.sin(i * 73 + time * 8.0));
                  Vec3d next = base.add(radius * Math.cos(a), i, radius * Math.sin(a));
                  this.line(b, last, next, 0.08, tint(rgb, 91.0));
                  this.line(b, last, next, 0.022, tint(ice, 209.0));
                  last = next;
               }
            }
         }

         Gfx.draw(Gfx.BLEND_NO_DEPTH, b);
      }
   }

   private void ring(BufferBuilder b, Vec3d p, Vec3d x, Vec3d y, double r, double width, int tint) {
      Vec3d prev = p.add(x.multiply(r));

      for (int i = 1; i <= 32; i++) {
         double a = i * Math.PI / 16.0;
         Vec3d next = p.add(x.multiply(r * Math.cos(a))).add(y.multiply(r * Math.sin(a)));
         this.line(b, prev, next, width, tint);
         prev = next;
      }
   }

   private void line(BufferBuilder b, Vec3d a, Vec3d z, double width, int color) {
      int opacity = (color >>> 24) * this.color.get().a() / 255;
      color = color & 16777215 | opacity << 24;
      Vec3d normal = a.crossProduct(z).normalize();
      if (normal.lengthSquared() < 0.01) {
         normal = new Vec3d(1.0, 0.0, 0.0);
      }

      Vec3d offset = normal.multiply(width);
      vertex(b, a.add(offset), color);
      vertex(b, z.add(offset), color);
      vertex(b, z.subtract(offset), color);
      vertex(b, a.subtract(offset), color);
   }

   private static void vertex(BufferBuilder b, Vec3d v, int color) {
      b.vertex((float)v.x, (float)v.y, (float)v.z).color(color);
   }

   public static enum Beam {
      Beacon,
      Post,
      Lightning;
   }

   public static enum PathStyle {
      Arrows,
      Tunnel,
      Both,
      Off;
   }
}
