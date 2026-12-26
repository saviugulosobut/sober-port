package dusk.cord;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_10799;
import net.minecraft.class_11908;
import net.minecraft.class_11910;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public final class ClientWidgets implements ClientModInitializer {
   private static ClientWidgets active;
   private final Liquid liquid = new Liquid();
   private final Path config = FabricLoader.getInstance().getConfigDir().resolve("sober-widgets.properties");
   private final Deque<Long> left = new ArrayDeque<>();
   private final Deque<Long> right = new ArrayDeque<>();
   private static long sample;
   private static long worldTime;
   private static int connection;
   private static double tps;
   private String regionLabel = "";
   private Set<String> last;
   private Set<String> staff = Set.of();
   private String notice = "";
   private String live = "";
   private long expires;
   private int ticks;
   private LivingEntity focus;
   private long focused;
   private int ax;
   private int ay;
   private int col;
   private boolean ready;
   private final ClientWidgets.Hud hud = new ClientWidgets.Hud();
   private final ClientWidgets.Frames fps = new ClientWidgets.Frames();
   private final ClientWidgets.Position coords = new ClientWidgets.Position();
   private final ClientWidgets.Clicks cps = new ClientWidgets.Clicks();
   private final ClientWidgets.Keyboard keyboard = new ClientWidgets.Keyboard();
   private final ClientWidgets.Creamy creamy = new ClientWidgets.Creamy();
   private final List<ClientWidgets.Widget> widgets = ScHudInput.soundsOnly(this.hud, this.fps, this.coords, this.cps, this.keyboard, this.creamy);
   private static final Identifier CAPS = texture("caps");
   private static final Identifier GLOW = texture("halo");
   private static final Identifier PRESSED = texture("pressed");
   private static final Map<Integer, Identifier> assets = new HashMap<>();
   private ClientWidgets.Widget dragging;
   private int grabX;
   private int grabY;
   private final List<ClientWidgets.Widget> hits = new ArrayList<>();
   private int screenW;
   private int screenH;

   private List<ClientWidgets.Widget> all() {
      ArrayList<ClientWidgets.Widget> a = new ArrayList<>(this.widgets);
      this.hud.tiles.values();
      boolean var10000 = false;
      return a;
   }

   public static void timeSample(Object source, long game) {
      int next = System.identityHashCode(source);
      long now = System.nanoTime();
      double seconds = (now - sample) * 1.0E-9;
      if (connection != next || seconds > 10.0 || game < worldTime) {
         tps = 0.0;
      } else if (seconds > 0.1) {
         double v = Math.min(20.0, (game - worldTime) / seconds);
         tps = tps == 0.0 ? v : tps * 0.7 + v * 0.3;
      }

      connection = next;
      sample = now;
      worldTime = game;
   }

   private void notifyHud(String text) {
      this.notice = text;
      this.expires = System.nanoTime() + this.hud.duration.get().intValue() * 1000000000L;
      if (this.hud.yes("Sound")) {
         (switch ((ClientWidgets.Tone)this.hud.tone.get()) {
            case Soft -> ClientWidgets.ClickSound.Creamy;
            case Click -> ClientWidgets.ClickSound.Mouse;
            case Honey -> ClientWidgets.ClickSound.Honey;
         }).play(this.hud.level.get());
      }
   }

   private void update(MinecraftClient mc) {
      if (this.hud.isActive() && mc.player != null && mc.world != null) {
         if (this.hud.yes("Toggle island")) {
            Set<String> now = new LinkedHashSet<>();

            for (Module m : SoberClient.MODULES.all()) {
               if (m.isActive()) {
                  now.add(m.name);
               }
            }

            if (this.last != null && !this.last.equals(now)) {
               for (String s : this.last) {
                  if (!now.contains(s)) {
                     this.notifyHud(s + " off");
                  }
               }

               for (String sx : now) {
                  if (!this.last.contains(sx)) {
                     this.notifyHud(sx + " on");
                  }
               }
            }

            this.last = now;
         } else {
            this.last = null;
         }

         if (this.hud.yes("Target") && mc.targetedEntity instanceof LivingEntity t && (this.hud.yes("Include mobs") || t instanceof PlayerEntity)) {
            this.focus = t;
            this.focused = System.nanoTime();
         } else if (this.focus != null
            && (this.focus.isRemoved() || !this.focus.isAlive() || System.nanoTime() - this.focused > this.hud.linger.get().intValue() * 1000000000L)) {
            this.focus = null;
         }

         if (++this.ticks % 20 == 1) {
            if (this.hud.yes("Region")) {
               this.regionLabel = (mc.player.getBlockX() >> 9) + "  " + (mc.player.getBlockZ() >> 9);
               if (mc.getCurrentServerEntry() != null && mc.getCurrentServerEntry().address.toLowerCase(Locale.ROOT).contains("donutsmp.net")) {
                  try {
                     Object reg = Class.forName("dev.sober.gui.RegionMap")
                        .getMethod("at", double.class, double.class)
                        .invoke(null, mc.player.getX(), mc.player.getZ());
                     if (reg != null) {
                        this.regionLabel = reg.getClass().getMethod("server").invoke(reg) + "  " + reg.getClass().getMethod("number").invoke(reg);
                     }
                  } catch (ReflectiveOperationException var7) {
                  }
               }
            }

            if (this.hud.yes("Staff list") && mc.getNetworkHandler() != null) {
               Set<String> found = new TreeSet<>();
               List<String> search = Arrays.asList(this.hud.names.get().toLowerCase(Locale.ROOT).split("[, ]+"));

               for (PlayerListEntry info : mc.getNetworkHandler().getPlayerList()) {
                  String name = info.getProfile().name();
                  if (search.contains(name.toLowerCase(Locale.ROOT))) {
                     found.add(name);
                  }
               }

               if (this.hud.yes("Staff alerts") && !found.equals(this.staff)) {
                  this.notifyHud("Staff online  " + found.size());
               }

               this.staff = found;
            }

            if (this.hud.yes("Staff live")) {
               this.live = "Off";

               for (Module mx : SoberClient.MODULES.all()) {
                  if (mx.isActive() && mx.getClass().getSimpleName().equals("StaffLive")) {
                     try {
                        ArrayList<String> shows = new ArrayList<>();

                        for (Object entry : (List)mx.getClass().getMethod("entries").invoke(mx)) {
                           if (Boolean.TRUE.equals(entry.getClass().getMethod("live").invoke(entry))) {
                              shows.add((String)entry.getClass().getMethod("name").invoke(entry));
                           }
                        }

                        this.live = shows.isEmpty() ? "None" : String.join(", ", shows);
                     } catch (Exception var8) {
                        this.live = "Unavailable";
                     }
                  }
               }
            }
         }
      } else {
         this.last = null;
         this.focus = null;
         this.staff = Set.of();
         this.live = "";
      }
   }

   private void box(DrawContext g, ClientWidgets.Widget w, int width, int height, boolean edit, int mx, int my) {
      float scale = Math.min(w.percent * 0.01F, Math.min((float)g.getScaledWindowWidth() / width, (g.getScaledWindowHeight() - 17.0F) / height));
      if (w.ry < 0.0 && this.ay + Math.round(height * scale) > g.getScaledWindowHeight() - 17) {
         this.ax = this.ax + this.col + 5;
         this.ay = 5;
         this.col = 0;
      }

      this.place(g, w, this.ax, this.ay, width, height, edit, mx, my);
      if (w.ry < 0.0) {
         this.ay = this.ay + w.height + 2;
         this.col = Math.max(this.col, w.width);
      }

      this.transform(g, w);
   }

   private void backdrop(DrawContext g, ClientWidgets.Widget w, int width, int h) {
      int a = w.alpha();
      this.liquid.draw(g, 0, width, h, a);
      g.fill(1, 0, width - 1, h, a * 2 / 3 << 24 | 1055532);
      g.fill(2, 0, width - 2, 1, a << 24 | 14873855);
      g.fill(2, h - 1, width - 2, h, a / 2 << 24 | 13166079);
   }

   private void extras(DrawContext g, boolean edit, int mx, int my, int y) {
      MinecraftClient mc = MinecraftClient.getInstance();
      ClientPlayerEntity p = mc.player;
      TextRenderer f = mc.textRenderer;
      this.ax = 6;
      this.ay = y;
      this.col = this.keyboard.isActive() ? this.keyboard.width : 96;
      Iterator var9 = this.hud.tiles.values().iterator();

      while (true) {
         ClientWidgets.Widget w;
         List<ClientWidgets.Row> lines;
         label259:
         while (true) {
            if (!var9.hasNext()) {
               return;
            }

            w = (ClientWidgets.Widget)var9.next();
            if (w.isActive() || w.name.equals("Toggle island") && this.hud.yes("Staff alerts") && System.nanoTime() < this.expires) {
               lines = new ArrayList<>();
               String width = w.name;
               switch (width) {
                  case "Info line":
                     List<String> info = new ArrayList<>();
                     if (this.hud.yes("Ping") && mc.getNetworkHandler() != null) {
                        PlayerListEntry i = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
                        if (i != null) {
                           info.add(i.getLatency() + " ms");
                        }
                     }

                     if (this.hud.yes("Server")) {
                        info.add(mc.getCurrentServerEntry() == null ? "Local" : mc.getCurrentServerEntry().address);
                     }

                     if (this.hud.yes("Clock")) {
                        info.add(LocalTime.now().toString().substring(0, 5));
                     }

                     if (!info.isEmpty() || edit) {
                        lines.add(this.measure("", info.isEmpty() ? "Info" : String.join("  /  ", info)));
                     }
                     break label259;
                  case "Speed":
                     lines.add(this.measure("BPS", String.valueOf(Math.round(p.getVelocity().horizontalLength() * 200.0) / 10.0)));
                     break label259;
                  case "TPS":
                     lines.add(
                        this.measure("TPS", System.nanoTime() - sample <= 6000000000L && tps != 0.0 ? String.valueOf(Math.round(tps * 10.0) / 10.0) : "--")
                     );
                     break label259;
                  case "Region":
                     lines.add(this.measure("Region", this.regionLabel));
                     break label259;
                  case "Staff list":
                     lines.add(this.measure("Staff", this.staff.size() + ""));
                     this.staff.stream().limit(this.hud.staffLimit.get().intValue()).forEach(n -> lines.add(this.measure("", n)));
                     break label259;
                  case "Staff live":
                     lines.add(this.measure("Live", this.live));
                     break label259;
                  case "Toggle island":
                     if (edit || System.nanoTime() < this.expires) {
                        lines.add(this.measure("", edit ? "Module updates" : this.notice));
                     }
                     break label259;
                  case "Hotkeys":
                     for (Module m : SoberClient.MODULES.all()) {
                        if (m.isActive() && m.getKey() >= 32 && m.getKey() <= 348) {
                           lines.add(this.measure(m.name, Type.KEYSYM.createFromCode(m.getKey()).getLocalizedText().getString()));
                        }
                     }

                     if (lines.isEmpty() && edit) {
                        lines.add(this.measure("Hotkeys", "-"));
                     }
                     break label259;
                  case "Target":
                     if (this.focus != null || edit) {
                        LivingEntity t = (LivingEntity)(this.focus == null ? p : this.focus);
                        lines.add(
                           this.measure(f.trimToWidth(t.getName().getString(), 105), Math.round(t.getHealth()) + " / " + Math.round(t.getMaxHealth()) + " HP")
                        );
                     }
                     break label259;
                  case "Armor":
                  case "Inventory":
                     boolean armor = w.name.equals("Armor");
                     int widthx = armor ? 76 : 166;
                     int height = armor ? 22 : 58;
                     this.box(g, w, widthx, height, edit, mx, my);
                     this.backdrop(g, w, widthx, height);
                     List<EquipmentSlot> slots = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

                     for (int ix = 0; ix < (armor ? 4 : 27); ix++) {
                        ItemStack item = armor ? p.getEquippedStack(slots.get(ix)) : p.getInventory().getStack(ix + 9);
                        int sx = 3 + ix % 9 * 18;
                        int sy = 3 + ix / 9 * 18;
                        if (this.hud.yes("Empty slots") || !item.isEmpty()) {
                           g.fill(sx, sy, sx + 16, sy + 16, 654311423);
                        }

                        if (!item.isEmpty()) {
                           g.drawItem(item, sx, sy);
                           g.drawItemInSlot(f, item, sx, sy);
                        }
                     }

                     dev.sober.compat.Matriz2D.of(g).popMatrix();
                     break label259;
                  case "Keystrokes":
                     this.box(g, w, 58, 40, edit, mx, my);
                     int ix = 0;

                     for (KeyBinding key : List.of(mc.options.forwardKey, mc.options.leftKey, mc.options.backKey, mc.options.rightKey)) {
                        int x = ix == 0 ? 20 : 1 + 19 * (ix - 1);
                        int yy = ix == 0 ? 1 : 20;
                        ix++;
                        boolean held = !edit && key.isPressed();
                        if (held || this.hud.yes("Key background")) {
                           g.fill(x, yy, x + 18, yy + 18, held ? -83886081 : w.alpha() << 24 | 1647416);
                        }

                        String keyName = f.trimToWidth(key.getBoundKeyLocalizedText().getString(), 16);
                        g.method_51433(f, keyName, x + 9 - f.getWidth(keyName) / 2, yy + 5, held ? -15260872 : -1, !held);
                     }

                     dev.sober.compat.Matriz2D.of(g).popMatrix();
                     break label259;
                  case "Radar":
                     this.box(g, w, 96, 96, edit, mx, my);
                     if (this.hud.yes("Radar glass")) {
                        this.backdrop(g, w, 96, 96);
                     }

                     double r = this.hud.range.get().intValue();
                     double a = this.hud.yes("Rotate") ? Math.toRadians(180.0F - p.getYaw()) : 0.0;
                     double cs = Math.cos(a);
                     double sn = Math.sin(a);
                     if (this.hud.yes("Chunk grid")) {
                        double step = 720.0 / r;
                        dev.sober.compat.Matriz2D.of(g).pushMatrix();
                        dev.sober.compat.Matriz2D.of(g).translate(48.0F, 48.0F);
                        dev.sober.compat.Matriz2D.of(g).rotate((float)a);

                        for (int axis = 0; axis < 2; axis++) {
                           double pos = axis == 0 ? p.getX() : p.getZ();
                           double offset = (Math.floor(pos / 16.0) * 16.0 - pos) * 45.0 / r;

                           for (double i = offset - Math.ceil(44.0 / step) * step; i <= 44.0; i += step) {
                              if (!(i < -44.0)) {
                                 int bound = (int)Math.sqrt(1936.0 - i * i);
                                 int at = (int)Math.round(i);
                                 if (axis == 0) {
                                    g.fill(at, -bound, at + 1, bound, 838860799);
                                 } else {
                                    g.fill(-bound, at, bound, at + 1, 838860799);
                                 }
                              }
                           }
                        }

                        dev.sober.compat.Matriz2D.of(g).popMatrix();
                     }

                     for (Entity e : mc.world.getEntities()) {
                        boolean player = e instanceof PlayerEntity;
                        if (e != p && e.isAlive() && !e.isInvisibleTo(p) && (player ? this.hud.yes("Players") : this.hud.yes("Mobs") && e instanceof MobEntity)
                           )
                         {
                           double dx = (e.getX() - p.getX()) * 45.0 / r;
                           double dz = (e.getZ() - p.getZ()) * 45.0 / r;
                           int x = (int)Math.round(dx * cs - dz * sn);
                           int z = (int)Math.round(dx * sn + dz * cs);
                           if (Math.abs(x) <= 45 && Math.abs(z) <= 45) {
                              g.fill(47 + x, 47 + z, 50 + x, 50 + z, player ? -8590593 : -16779);
                           }
                        }
                     }

                     g.fill(46, 46, 51, 51, -1);
                     dev.sober.compat.Matriz2D.of(g).popMatrix();
                  default:
                     break label259;
               }
            }
         }

         if (!lines.isEmpty()) {
            int width = 0;
            int height = 0;

            for (ClientWidgets.Row row : lines) {
               width = Math.max(width, row.width);
               height += row.height;
            }

            this.box(g, w, width, height, edit, mx, my);
            int dy = 0;

            for (ClientWidgets.Row row : lines) {
               this.panel(g, w, 0, dy, row);
               dy += row.height;
            }

            dev.sober.compat.Matriz2D.of(g).popMatrix();
         }
      }
   }

   public void onInitializeClient() {
      this.hud.setup();

      for (ClientWidgets.Widget w : this.widgets) {
         SoberClient.MODULES.add(w);
      }

      if (Files.isRegularFile(this.config)) {
         try (InputStream input = Files.newInputStream(this.config)) {
            Properties p = new Properties();
            p.load(input);

            for (ClientWidgets.Widget w : this.all()) {
               w.setEnabledSilently(Boolean.parseBoolean(p.getProperty(w.name)));
               w.percent = Math.clamp((long)Integer.parseInt(p.getProperty(w.name + ".scale", "100")), 20, 250);
               if (w.opacity != null) {
                  w.opacity.set(Integer.parseInt(p.getProperty(w.name + ".opacity", "100")));
               }

               w.rx = Double.parseDouble(p.getProperty(w.name + ".x", "-1"));
               w.ry = Double.parseDouble(p.getProperty(w.name + ".y", "-1"));
            }

            for (Setting<?> opt : this.hud.getSettings()) {
               if (p.containsKey("option." + opt.name)) {
                  try {
                     opt.load(JsonParser.parseString(p.getProperty("option." + opt.name)));
                  } catch (Exception var7) {
                  }
               }
            }

            this.hud.refract.set(Boolean.parseBoolean(p.getProperty("liquid", "true")));
            this.hud.glass.set(Integer.parseInt(p.getProperty("allGlass", "55")));
            this.hud.style.set(ClientWidgets.Style.valueOf(p.getProperty("glass", "Night")));
            this.creamy.keys.set(ClientWidgets.ClickSound.valueOf(p.getProperty("keySound", "Honey")));
            this.creamy.buttons.set(ClientWidgets.ClickSound.valueOf(p.getProperty("mouseSound", "Mouse")));
            this.creamy.mouseVolume.set(Integer.parseInt(p.getProperty("mouseVolume", "35")));
            this.creamy.volume.set(Integer.parseInt(p.getProperty("volume", "35")));
         } catch (Exception var9) {
            System.err.println("Sober widget load: " + var9);
         }
      }

      this.ready = true;
      active = this;
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)mc -> this.liquid.release());
      WorldRenderEvents.END_MAIN
         .register(
            (EndMain)context -> {
               MinecraftClient mc = MinecraftClient.getInstance();
               this.liquid
                  .capture(
                     this.hud.refract.get()
                        && !mc.options.hudHidden
                        && this.hud.glass.get() > 0
                        && (playing(mc) || mc.currentScreen instanceof ChatScreen)
                        && (this.hud.isActive() || this.fps.isActive() || this.coords.isActive() || this.cps.isActive() || this.keyboard.isActive())
                  );
            }
         );
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)mc -> {
         this.update(mc);
         if (!(mc.currentScreen instanceof ChatScreen)) {
            this.finishDrag();
            this.hits.clear();
         }

         if (!playing(mc)) {
            this.clear();
         } else {
            this.trim(System.nanoTime());
         }
      });
      HudElementRegistry.addLast(Identifier.of("sobercord", "widgets"), (g, t) -> this.draw(g));
   }

   private void save() {
      if (this.ready) {
         Properties p = new Properties();

         for (ClientWidgets.Widget w : this.all()) {
            p.setProperty(w.name, String.valueOf(w.isActive()));
            p.setProperty(w.name + ".scale", Integer.toString(w.percent));
            if (w.opacity != null) {
               p.setProperty(w.name + ".opacity", w.opacity.get().toString());
            }

            p.setProperty(w.name + ".x", Double.toString(w.rx));
            p.setProperty(w.name + ".y", Double.toString(w.ry));
         }

         for (Setting<?> opt : this.hud.getSettings()) {
            p.setProperty("option." + opt.name, opt.save().toString());
         }

         p.setProperty("liquid", this.hud.refract.get().toString());
         p.setProperty("allGlass", this.hud.glass.get().toString());
         p.setProperty("glass", this.hud.style.get().name());
         p.setProperty("keySound", this.creamy.keys.get().name());
         p.setProperty("mouseSound", this.creamy.buttons.get().name());
         p.setProperty("mouseVolume", this.creamy.mouseVolume.get().toString());
         p.setProperty("volume", this.creamy.volume.get().toString());

         try (OutputStream out = Files.newOutputStream(this.config)) {
            p.store(out, "Sober Client");
         } catch (Exception var7) {
            System.err.println("Sober widget save: " + var7);
         }
      }
   }

   private static boolean playing(MinecraftClient mc) {
      return mc.player != null && mc.world != null && mc.currentScreen == null && mc.isWindowFocused() && !mc.isPaused();
   }

   private void clear() {
      this.left.clear();
      this.right.clear();
   }

   private void trim(long now) {
      while (!this.left.isEmpty() && now - this.left.peekFirst() >= 1000000000L) {
         this.left.removeFirst();
      }

      while (!this.right.isEmpty() && now - this.right.peekFirst() >= 1000000000L) {
         this.right.removeFirst();
      }
   }

   public static void mouse(long window, int action, class_11910 event) {
      ClientWidgets w = active;
      if (w != null && action == 1) {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (playing(mc) && window == mc.getWindow().getHandle()) {
            if (w.creamy.isActive() && event.comp_4801() >= 0 && event.comp_4801() <= 2) {
               w.creamy.buttons.get().play(w.creamy.mouseVolume.get());
            }

            if (w.cps.isActive()) {
               if (event.comp_4801() == 0) {
                  w.left.addLast(System.nanoTime());
               }

               if (event.comp_4801() == 1) {
                  w.right.addLast(System.nanoTime());
               }
            }
         }
      }
   }

   public static void keyboard(long window, int action, class_11908 event) {
      ClientWidgets w = active;
      if (w != null && action != 2) {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (window == mc.getWindow().getHandle()) {
            if (playing(mc) && action == 1 && event.comp_4795() >= 0) {
               if (w.creamy.isActive() && SoberClient.MODULES.all().stream().noneMatch(m -> m.name.equals("Creamy Keys") && m.isActive())) {
                  w.creamy.keys.get().play(w.creamy.volume.get());
               }
            }
         }
      }
   }

   private static Identifier texture(String name) {
      return Identifier.of("sobercord", "textures/hud/" + name + ".png");
   }

   private Identifier skin(int width) {
      int id = this.hud.style.get() == ClientWidgets.Style.Pearl ? -width : width;
      return assets.computeIfAbsent(id, n -> texture((n < 0 ? "pearl" : "night") + width));
   }

   private void finishDrag() {
      if (this.dragging != null) {
         this.dragging = null;
         this.save();
      }
   }

   public static boolean scroll(int x, int y, double wheel) {
      if (active != null && active.dragging == null && wheel != 0.0) {
         for (int i = active.hits.size() - 1; i >= 0; i--) {
            ClientWidgets.Widget w = active.hits.get(i);
            if (w.isActive() && w.contains(x, y)) {
               int next = Math.clamp((long)(wheel > 0.0 ? w.percent + 5 : Math.min(w.percent, Math.round(w.scale * 100.0F)) - 5), 20, 250);
               if (next != w.percent) {
                  double ratio = next / (100.0 * w.scale);
                  w.rx = anchor(x, w.x, w.width, active.screenW, ratio);
                  w.ry = anchor(y, w.y, w.height, active.screenH - 17, ratio);
                  w.percent = next;
                  active.save();
               }

               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static double anchor(int cursor, int origin, int size, int limit, double ratio) {
      return Math.clamp((cursor - (cursor - origin) * ratio) / Math.max(1.0, limit - size * ratio), 0.0, 1.0);
   }

   public static boolean grab(int x, int y) {
      if (active == null) {
         return false;
      } else {
         for (int i = active.hits.size() - 1; i >= 0; i--) {
            ClientWidgets.Widget w = active.hits.get(i);
            if (w.isActive() && w.contains(x, y)) {
               active.dragging = w;
               active.grabX = x - w.x;
               active.grabY = y - w.y;
               return true;
            }
         }

         return false;
      }
   }

   public static void editor(DrawContext g, int x, int y) {
      if (active != null) {
         if (active.hud.isActive() && !active.hud.yes("Chat editing")) {
            active.hits.clear();
            active.finishDrag();
         } else {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && !mc.options.hudHidden) {
               active.layout(g, true, x, y);
               if (GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) != 1) {
                  active.finishDrag();
               }
            } else {
               active.hits.clear();
               active.finishDrag();
            }
         }
      }
   }

   private void place(DrawContext g, ClientWidgets.Widget w, int x, int y, int width, int height, boolean edit, int mx, int my) {
      w.scale = Math.min(w.percent * 0.01F, Math.min((float)g.getScaledWindowWidth() / width, (g.getScaledWindowHeight() - 17.0F) / height));
      width = Math.round(width * w.scale);
      height = Math.round(height * w.scale);
      int maxX = Math.max(0, g.getScaledWindowWidth() - width);
      int maxY = Math.max(0, g.getScaledWindowHeight() - height - 17);
      if (edit && this.dragging == w) {
         if (this.hud.isActive() && this.hud.yes("Snap edges")) {
            if (Math.abs(mx - this.grabX - 6) < 5) {
               mx = this.grabX + 6;
            }

            if (Math.abs(my - this.grabY - 5) < 5) {
               my = this.grabY + 5;
            }

            if (Math.abs(mx - this.grabX - maxX + 6) < 5) {
               mx = this.grabX + maxX - 6;
            }

            if (Math.abs(my - this.grabY - maxY + 5) < 5) {
               my = this.grabY + maxY - 5;
            }
         }

         w.rx = Math.clamp((double)(mx - this.grabX) / Math.max(1, maxX), 0.0, 1.0);
         w.ry = Math.clamp((double)(my - this.grabY) / Math.max(1, maxY), 0.0, 1.0);
      }

      if (w == this.hud) {
         x = g.getScaledWindowWidth() - width - 6;
      }

      w.x = w.rx < 0.0 ? Math.clamp((long)x, 0, maxX) : (int)Math.round(w.rx * maxX);
      w.y = w.ry < 0.0 ? Math.clamp((long)y, 0, maxY) : (int)Math.round(w.ry * maxY);
      w.width = width;
      w.height = height;
      if (edit) {
         this.hits.add(w);
      }
   }

   private void transform(DrawContext g, ClientWidgets.Widget w) {
      dev.sober.compat.Matriz2D.of(g).pushMatrix();
      dev.sober.compat.Matriz2D.of(g).translate(w.x, w.y);
      dev.sober.compat.Matriz2D.of(g).scale(w.scale, w.scale);
   }

   private ClientWidgets.Row measure(String label, String value) {
      TextRenderer f = MinecraftClient.getInstance().textRenderer;
      int offset = f.getWidth(label) + (!label.isEmpty() && !value.isEmpty() ? 3 : 0);
      int height = 9 + 7;
      return new ClientWidgets.Row(label, value, offset, Math.max(height + 1, offset + f.getWidth(value) + 10), height);
   }

   private void panel(DrawContext g, ClientWidgets.Widget w, int x, int y, ClientWidgets.Row row) {
      dev.sober.compat.Matriz2D.of(g).pushMatrix();
      dev.sober.compat.Matriz2D.of(g).translate(x, y);
      int width = row.width;
      int h = row.height;
      int alpha = w.alpha();
      this.liquid.draw(g, 0, width, h, alpha);
      if (alpha > 0) {
         RenderPipeline pipe = class_10799.field_56883;
         Identifier tex = this.skin(88);
         int tint = alpha << 24 | 16777215;
         int cap = h / 2;
         g.method_25293(pipe, tex, 0, 0, 0.0F, 0.0F, cap, h, 12, 24, 88, 24, tint);
         g.method_25293(pipe, tex, cap, 0, 12.0F, 0.0F, width - 2 * cap, h, 64, 24, 88, 24, tint);
         g.method_25293(pipe, tex, width - cap, 0, 76.0F, 0.0F, cap, h, 12, 24, 88, 24, tint);
      }

      TextRenderer f = MinecraftClient.getInstance().textRenderer;
      boolean light = this.hud.style.get() == ClientWidgets.Style.Pearl;
      int tx = (width - row.offset - f.getWidth(row.value)) / 2;
      if (!row.label.isEmpty()) {
         g.method_51433(f, row.label, tx, 4, light ? -13416087 : -1576708, !light);
      }

      if (!row.value.isEmpty()) {
         g.method_51433(f, row.value, tx + row.offset, 4, light ? -15722200 : -1, !light);
      }

      dev.sober.compat.Matriz2D.of(g).popMatrix();
   }

   private int pill(DrawContext g, ClientWidgets.Widget w, int y, String label, String value, boolean edit, int mx, int my) {
      ClientWidgets.Row row = this.measure(label, value);
      this.place(g, w, 6, y, row.width, row.height, edit, mx, my);
      this.transform(g, w);
      this.panel(g, w, 0, 0, row);
      dev.sober.compat.Matriz2D.of(g).popMatrix();
      return y + w.height + 1;
   }

   private void draw(DrawContext g) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (playing(mc) && !mc.options.hudHidden) {
         this.layout(g, false, 0, 0);
      }
   }

   private void layout(DrawContext g, boolean edit, int mx, int my) {
      if (edit) {
         this.hits.clear();
         this.screenW = g.getScaledWindowWidth();
         this.screenH = g.getScaledWindowHeight();
      }

      MinecraftClient mc = MinecraftClient.getInstance();
      int y = 5;
      if (this.fps.isActive()) {
         y = this.pill(g, this.fps, y, "FPS", Integer.toString(mc.getCurrentFps()), edit, mx, my);
      }

      if (this.coords.isActive()) {
         BlockPos p = mc.player.getBlockPos();
         y = this.pill(g, this.coords, y, "XYZ", p.getX() + "  " + p.getY() + "  " + p.getZ(), edit, mx, my);
      }

      if (this.cps.isActive()) {
         this.trim(System.nanoTime());
         y = this.pill(g, this.cps, y, "CPS", "L " + this.left.size() + "   R " + this.right.size(), edit, mx, my);
      }

      if (this.keyboard.isActive()) {
         this.place(g, this.keyboard, 6, y, 210, 87, edit, mx, my);
         this.transform(g, this.keyboard);
         RenderPipeline pipe = class_10799.field_56883;
         this.liquid.draw(g, 0, 210, 87, this.keyboard.alpha());
         int alpha = this.keyboard.alpha();
         if (alpha > 0) {
            g.method_25291(pipe, this.skin(210), 0, 0, 0.0F, 0.0F, 210, 87, 210, 87, alpha << 24 | 16777215);
         }

         g.method_25290(pipe, CAPS, 0, 0, 0.0F, 0.0F, 210, 87, 210, 87);
         if (!edit) {
            for (KeyBed key : KeyBed.KEYS) {
               if (GLFW.glfwGetKey(mc.getWindow().getHandle(), key.code()) == 1) {
                  dev.sober.compat.Matriz2D.of(g).pushMatrix();
                  dev.sober.compat.Matriz2D.of(g).translate(key.x() - 3.0F, key.y() - 3.0F);
                  dev.sober.compat.Matriz2D.of(g).scale((key.width() + 6) / 17.0F, 1.0F);
                  g.method_25290(pipe, GLOW, 0, 0, 0.0F, 0.0F, 17, 17, 17, 17);
                  dev.sober.compat.Matriz2D.of(g).popMatrix();
                  g.method_25290(pipe, PRESSED, key.x(), key.y(), key.x(), key.y(), key.width(), 11, 210, 87);
               }
            }
         }

         dev.sober.compat.Matriz2D.of(g).popMatrix();
      }

      if (this.hud.isActive()) {
         this.extras(g, edit, mx, my, y + (this.keyboard.isActive() && this.keyboard.ry < 0.0 ? this.keyboard.height + 2 : 0));
         this.hud.rows.clear();
         if (this.hud.yes("Watermark")) {
            this.hud.rows.add(this.measure("SOBER", ""));
         }

         if (this.hud.yes("Module list")) {
            for (Module m : SoberClient.MODULES.all()) {
               if (m != this.hud && m.isActive()) {
                  for (String line : m.name.split("\\R")) {
                     while (!line.isEmpty()) {
                        String part = mc.textRenderer.trimToWidth(line, 245);
                        if (part.isEmpty()) {
                           break;
                        }

                        this.hud.rows.add(this.measure("", part));
                        line = line.substring(part.length());
                     }
                  }
               }
            }
         }

         if (this.hud.rows.isEmpty()) {
            return;
         }

         int height = 0;
         this.hud.widest = 0;

         for (ClientWidgets.Row row : this.hud.rows) {
            height += row.height;
            this.hud.widest = Math.max(this.hud.widest, row.width);
         }

         this.place(g, this.hud, 0, 5, this.hud.widest, height, edit, mx, my);
         this.transform(g, this.hud);
         int top = 0;

         for (ClientWidgets.Row row : this.hud.rows) {
            this.panel(g, this.hud, this.hud.widest - row.width, top, row);
            top += row.height;
         }

         dev.sober.compat.Matriz2D.of(g).popMatrix();
      }
   }

   public static enum ClickSound {
      Off(""),
      Honey("honey"),
      Original("creamy"),
      Creamy("soft"),
      V3("v3"),
      Typing("typing"),
      Spacebar("spacebar"),
      Mouse("mouse");

      private final SoundEvent sound;

      private ClickSound(String id) {
         this.sound = id.isEmpty() ? null : SoundEvent.of(Identifier.of("sobercord", id));
      }

      void play(int volume) {
         if (this.sound != null && volume > 0) {
            MinecraftClient.getInstance().getSoundManager().method_4873(PositionedSoundInstance.master(this.sound, 1.0F, volume / 100.0F));
         }
      }
   }

   private final class Clicks extends ClientWidgets.Widget {
      Clicks() {
         super("CPS", "Left and right clicks in the last second.");
      }
   }

   private final class Creamy extends ClientWidgets.Widget {
      final Setting<Integer> volume;
      final Setting<Integer> mouseVolume;
      final Setting<ClientWidgets.ClickSound> keys;
      final Setting<ClientWidgets.ClickSound> buttons;

      Creamy() {
         super("Input Sounds", "Honey keys and mouse clicks. Creamy Keys takes priority for keyboard sounds.");
         this.group("Keyboard");
         this.keys = this.add(new EnumSetting<>("Key sound", "Choose a key sound or Off", ClientWidgets.ClickSound.Honey));
         this.volume = this.add(new IntSetting("Key volume", "Keyboard volume", 35, 0, 100));
         this.group("Mouse");
         this.buttons = this.add(new EnumSetting<>("Mouse sound", "Left, right and middle clicks or Off", ClientWidgets.ClickSound.Mouse));
         this.mouseVolume = this.add(new IntSetting("Mouse volume", "Mouse volume", 35, 0, 100));
         this.volume.onChanged(v -> ClientWidgets.this.save());
         this.mouseVolume.onChanged(v -> ClientWidgets.this.save());
         this.keys.onChanged(v -> {
            if (ClientWidgets.this.ready) {
               ClientWidgets.this.save();
               v.play(this.volume.get());
            }
         });
         this.buttons.onChanged(v -> {
            if (ClientWidgets.this.ready) {
               ClientWidgets.this.save();
               v.play(this.mouseVolume.get());
            }
         });
      }
   }

   private final class Frames extends ClientWidgets.Widget {
      Frames() {
         super("FPS", "Show frames per second.");
      }
   }

   private final class Hud extends ClientWidgets.Widget {
      final Setting<ClientWidgets.Style> style;
      final Setting<Boolean> refract;
      final Setting<Integer> glass;
      final List<ClientWidgets.Row> rows = new ArrayList<>();
      int widest;
      final Map<String, ClientWidgets.Widget> tiles = new LinkedHashMap<>();
      final Map<String, Setting<Boolean>> flags = new LinkedHashMap<>();
      boolean changing;
      Setting<Integer> range;
      Setting<Integer> linger;
      Setting<Integer> staffLimit;
      Setting<Integer> duration;
      Setting<Integer> level;
      Setting<String> names;
      Setting<ClientWidgets.Preset> preset;
      Setting<ClientWidgets.Tone> tone;

      @Override
      boolean contains(int mx, int my) {
         if (!super.contains(mx, my)) {
            return false;
         } else {
            int top = 0;

            for (ClientWidgets.Row row : this.rows) {
               if (my - this.y < Math.round((top + row.height) * this.scale)) {
                  return mx - this.x >= Math.round((this.widest - row.width) * this.scale);
               }

               top += row.height;
            }

            return false;
         }
      }

      <T> Setting<T> opt(Setting<T> s) {
         this.add(s);
         s.onChanged(v -> {
            if (!this.changing) {
               ClientWidgets.this.save();
            }
         });
         return s;
      }

      Setting<Boolean> flag(String key, boolean def) {
         Setting<Boolean> s = this.opt(new BoolSetting(key, "HUD / " + key, def));
         this.flags.put(key, s);
         return s;
      }

      boolean yes(String key) {
         return this.flags.get(key).get();
      }

      void tile(String name) {
         final Setting<Boolean> show = this.flag(name, false);
         this.tiles.put(name, new ClientWidgets.Widget(name, name) {
            @Override
            public boolean isActive() {
               return ClientWidgets.this.hud.isActive() && show.get();
            }
         });
      }

      void setup() {
         this.group("Quick setup");
         this.preset = this.opt(new EnumSetting<>("Layout", "Choose a starting layout. Open chat to drag and scroll.", ClientWidgets.Preset.Custom));
         this.preset.onChanged(v -> {
            if (ClientWidgets.this.ready && !this.changing && v != ClientWidgets.Preset.Custom) {
               this.changing = true;

               Set<String> visible = switch (v) {
                  case Clean -> Set.of("Info line", "FPS");
                  case Combat -> Set.of("FPS", "CPS", "Armor", "Target", "Speed", "Hotkeys");
                  case Explore -> Set.of("Coordinates", "Radar", "Info line", "Speed", "Armor", "Region");
                  default -> Set.of();
               };

               for (String key : this.tiles.keySet()) {
                  this.flags.get(key).set(visible.contains(key));
               }

               for (ClientWidgets.Widget w : List.of(ClientWidgets.this.fps, ClientWidgets.this.coords, ClientWidgets.this.cps, ClientWidgets.this.keyboard)) {
                  w.setEnabledSilently(visible.contains(w.name));
               }

               this.flags.get("Module list").set(v == ClientWidgets.Preset.Combat);
               this.flags.get("Watermark").set(false);
               this.resetPositions();
               this.setEnabledSilently(true);
               this.changing = false;
               ClientWidgets.this.save();
            }
         });
         this.flag("Reset layout", false).onChanged(v -> {
            if (ClientWidgets.this.ready && v && !this.changing) {
               this.changing = true;
               this.resetPositions();
               this.flags.get("Reset layout").set(false);
               this.changing = false;
               ClientWidgets.this.save();
            }
         });
         this.flag("Chat editing", true);
         this.flag("Snap edges", true);
         this.group("Overview");
         this.flag("Module list", true);
         this.flag("Watermark", true);
         this.tile("Info line");
         this.flag("Ping", true);
         this.flag("Server", false);
         this.flag("Clock", true);
         this.tile("Speed");
         this.tile("TPS");
         this.tile("Region");
         this.tile("Hotkeys");
         this.group("Equipment");
         this.tile("Armor");
         this.tile("Inventory");
         this.flag("Empty slots", true);
         this.tile("Target");
         this.flag("Include mobs", true);
         this.linger = this.opt(new IntSetting("Target linger", "Seconds after looking away", 3, 0, 10));
         this.tile("Keystrokes");
         this.flag("Key background", true);
         this.group("Radar");
         this.tile("Radar");
         this.range = this.opt(new IntSetting("Range", "Radius in blocks", 64, 16, 192));
         this.flag("Rotate", true);
         this.flag("Players", true);
         this.flag("Mobs", false);
         this.flag("Chunk grid", true);
         this.flag("Radar glass", true);
         this.group("Player list");
         this.tile("Staff list");
         this.names = this.opt(new StringSetting("Staff names", "Comma separated names in the player list", ""));
         this.staffLimit = this.opt(new IntSetting("Rows", "Maximum names", 4, 1, 10));
         this.flag("Staff alerts", false);
         this.tile("Staff live");
         this.group("Notifications");
         this.tile("Toggle island");
         this.duration = this.opt(new IntSetting("Seconds", "Notice duration", 3, 1, 10));
         this.flag("Sound", false);
         this.tone = this.opt(new EnumSetting<>("Chime", "Notification sound", ClientWidgets.Tone.Soft));
         this.level = this.opt(new IntSetting("Volume", "Chime volume", 30, 0, 100));
      }

      void resetPositions() {
         for (ClientWidgets.Widget w : ClientWidgets.this.all()) {
            w.rx = w.ry = -1.0;
            w.percent = w == ClientWidgets.this.keyboard ? 65 : 85;
         }
      }

      Hud() {
         super("HUD", "Choose Clean, Combat or Explore. Open chat to drag or scroll over widgets to resize.");
         this.refract = this.add(new BoolSetting("Liquid Glass", "Refract the world through all widget backgrounds", true));
         this.refract.onChanged(v -> ClientWidgets.this.save());
         this.style = this.add(new EnumSetting<>("Glass", "Style for all widgets", ClientWidgets.Style.Night));
         this.glass = this.add(new IntSetting("All glass", "Background opacity for all widgets", 55, 0, 100));
         this.glass.onChanged(v -> ClientWidgets.this.save());
         this.style.onChanged(v -> ClientWidgets.this.save());
      }
   }

   private final class Keyboard extends ClientWidgets.Widget {
      Keyboard() {
         super("Keyboard", "Movement binds and keys held in gameplay only.");
      }
   }

   private final class Position extends ClientWidgets.Widget {
      Position() {
         super("Coordinates", "Show your current block X Y Z.");
      }
   }

   static enum Preset {
      Custom,
      Clean,
      Combat,
      Explore;
   }

   private record Row(String label, String value, int offset, int width, int height) {
   }

   public static enum Style {
      Night,
      Pearl;
   }

   static enum Tone {
      Soft,
      Click,
      Honey;
   }

   private abstract class Widget extends Module {
      double rx = -1.0;
      double ry = -1.0;
      int percent = 100;
      float scale = 1.0F;
      final Setting<Integer> opacity;
      int x;
      int y;
      int width;
      int height;

      int alpha() {
         return Math.round(ClientWidgets.this.hud.glass.get() * this.opacity.get() * 0.0255F);
      }

      boolean contains(int mx, int my) {
         return mx >= this.x && mx < this.x + this.width && my >= this.y && my < this.y + this.height;
      }

      Widget(String label, String help) {
         super(label, help, Category.CLIENT);
         this.opacity = label.equals("Input Sounds")
            ? null
            : this.add(new IntSetting("Opacity", "Glass background only, as a percentage of HUD glass", 100, 0, 100));
         if (this.opacity != null) {
            this.opacity.onChanged(v -> ClientWidgets.this.save());
         }
      }

      @Override
      public void onEnable() {
         ClientWidgets.this.save();
      }

      @Override
      public void onDisable() {
         ClientWidgets.this.clear();
         ClientWidgets.this.save();
      }
   }
}
