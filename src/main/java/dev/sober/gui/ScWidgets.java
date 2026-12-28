package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.module.Module;
import dev.sober.modules.sc.ScClock;
import dev.sober.modules.sc.ScCoords;
import dev.sober.modules.sc.ScEffects;
import dev.sober.modules.sc.ScFps;
import dev.sober.modules.sc.ScModuleList;
import dev.sober.modules.sc.ScPing;
import dev.sober.modules.sc.ScSpeed;
import dev.sober.modules.sc.ScSpotify;
import dev.sober.modules.sc.ScTps;
import dev.sober.modules.sc.ScWatermark;
import dev.sober.modules.sc.ScWidget;
import dev.sober.music.SpotifyLink;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class ScWidgets {
   private static final String SANS = "geist-semibold.ttf";
   private static final String SANS_LIGHT = "geist-medium.ttf";
   private static final String MONO = "robotomono-medium.ttf";
   private static final String[] DIRS = new String[]{"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
   private static final int WHITE = -1;
   private static final int SOFT = -1775634;
   private static final int MUTED = -5656643;
   private static final int TINT = 724241;
   private static final float MIN_SCALE = 0.5F;
   private static final float MAX_SCALE = 3.0F;
   private static final List<ScWidget> WIDGETS = new ArrayList<>();
   private static final List<Module> EXTRA = new ArrayList<>();
   private static final Map<Module, Boolean> EXTRA_ON = new HashMap<>();
   private static final Map<Module, Float> SLIDE = new HashMap<>();
   private static final Map<ScWidget, Boolean> SAVED_ON = new HashMap<>();
   private static ScWidget dragging;
   private static ScSpotify volumeDrag;
   private static long lastVolumeSend;
   private static float grabDX;
   private static float grabDY;
   private static int lastSW = 1;
   private static int lastSH = 1;
   private static long lastFrame;
   private static boolean nameBroken;
   private static boolean effectsBroken;
   private static boolean pingBroken;
   private static final int CHIP_H = 15;
   private static final int PAD = 7;
   static final String MC_FONT = "minecraft";

   public static void remember(Module var0) {
      EXTRA.add(var0);
   }

   private ScWidgets() {
   }

   public static List<ScWidget> create() {
      if (WIDGETS.isEmpty()) {
         WIDGETS.add(new ScWatermark());
         WIDGETS.add(new ScFps());
         WIDGETS.add(new ScPing());
         WIDGETS.add(new ScTps());
         WIDGETS.add(new ScSpeed());
         WIDGETS.add(new ScCoords());
         WIDGETS.add(new ScClock());
         WIDGETS.add(new ScModuleList());
         WIDGETS.add(new ScEffects());
         WIDGETS.add(new ScSpotify());

         for (ScWidget var1 : WIDGETS) {
            var1.resetLayout();
         }
      }

      return List.copyOf(WIDGETS);
   }

   public static void render(DrawContext var0) {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (var1.player != null) {
         boolean var2 = var1.currentScreen instanceof ChatScreen;
         if (var2 || var1.options == null || !var1.options.hudHidden) {
            if (!var2 && dragging != null) {
               endDrag();
            }

            long var3 = System.nanoTime();
            float var5 = lastFrame == 0L ? 1.0F : Math.min(4.0F, (float)(var3 - lastFrame) / 1.6666667E7F);
            lastFrame = var3;
            int var6 = var0.getScaledWindowWidth();
            int var7 = var0.getScaledWindowHeight();
            lastSW = var6;
            lastSH = var7;
            boolean var8 = false;

            for (ScWidget var10 : WIDGETS) {
               boolean var11 = var10.isActive();
               Boolean var12 = SAVED_ON.get(var10);
               if (var12 != null && var12 != var11) {
                  var8 = true;
               }

               SAVED_ON.put(var10, var11);
               if (var11 && measure(var10, var1, var2, var5)) {
                  float[] var13 = box(var10, var6, var7);
                  dev.sober.compat.Matriz2D var14 = dev.sober.compat.Matriz2D.of(var0);
                  var14.pushMatrix();
                  var14.translate(var13[0], var13[1]);
                  var14.scale(var10.scale, var10.scale);

                  try {
                     draw(var10, var0, var1, var2);
                  } finally {
                     var14.popMatrix();
                  }
               }
            }

            for (Module var19 : EXTRA) {
               boolean var20 = var19.isActive();
               Boolean var21 = EXTRA_ON.put(var19, var20);
               if (var21 != null && var21 != var20) {
                  var8 = true;
               }
            }

            if (var8) {
               save();
            }
         }
      }
   }

   public static void editor(DrawContext var0, int var1, int var2) {
      MinecraftClient var3 = MinecraftClient.getInstance();
      if (volumeDrag != null) {
         boolean var4 = false;

         try {
            var4 = GLFW.glfwGetMouseButton(var3.getWindow().getHandle(), 0) == 1;
         } catch (RuntimeException | LinkageError var17) {
         }

         if (var4) {
            float[] var5 = box(volumeDrag, lastSW, lastSH);
            long var6 = System.currentTimeMillis();
            if (var6 - lastVolumeSend > 90L) {
               ScSpotifyCard.volumeAt((var1 - var5[0]) / volumeDrag.scale);
               lastVolumeSend = var6;
            }
         } else {
            volumeDrag = null;
         }
      }

      if (dragging != null) {
         boolean var18 = true;

         try {
            var18 = GLFW.glfwGetMouseButton(var3.getWindow().getHandle(), 0) == 1;
         } catch (RuntimeException | LinkageError var16) {
         }

         if (var18) {
            float var20 = dragging.w * dragging.scale;
            float var22 = dragging.h * dragging.scale;
            float var7 = clamp(var1 - grabDX, 0.0F, Math.max(0.0F, lastSW - var20));
            float var8 = clamp(var2 - grabDY, 0.0F, Math.max(0.0F, lastSH - var22));
            place(dragging, var7, var8, lastSW, lastSH);
         } else {
            endDrag();
         }
      }

      ScWidget var19 = hit(var1, var2);

      for (ScWidget var23 : WIDGETS) {
         if (var23.isActive()) {
            float[] var24 = box(var23, lastSW, lastSH);
            int var25 = Math.round(var24[0]) - 2;
            int var9 = Math.round(var24[1]) - 2;
            int var10 = Math.round(var23.w * var23.scale) + 4;
            int var11 = Math.round(var23.h * var23.scale) + 4;
            int var12 = var23 == dragging ? -520093697 : (var23 == var19 ? -1593835521 : 1358954495);
            Smooth.outline(var0, var25, var9, var10, var11, Math.round(9.0F * var23.scale) + 2, var12);
            if (var23 == var19 || var23 == dragging) {
               String var13 = var23.name + "  " + Math.round(var23.scale * 100.0F) + "%";
               float var14 = width(var13, "geist-medium.ttf", 6.0F, 0.0F);
               int var15 = var9 - 11 < 0 ? var9 + var11 + 2 : var9 - 11;
               Smooth.rect(var0, var25, var15, Math.round(var14 + 8.0F), 10, 4, -1342177280);
               text(var0, var13, "geist-medium.ttf", var25 + 4, var15 + 7.0F, 6.0F, 0.0F, -1);
            }
         }
      }
   }

   public static boolean grab(int var0, int var1) {
      ScWidget var2 = hit(var0, var1);
      if (var2 == null) {
         return false;
      } else {
         float[] var3 = box(var2, lastSW, lastSH);
         if (var2 instanceof ScSpotify var4) {
            float var5 = (var0 - var3[0]) / var2.scale;
            float var6 = (var1 - var3[1]) / var2.scale;
            if (ScSpotifyCard.click(var4, var5, var6)) {
               if (ScSpotifyCard.overVolume(var5, var6)) {
                  volumeDrag = var4;
               }

               return true;
            }
         }

         dragging = var2;
         grabDX = var0 - var3[0];
         grabDY = var1 - var3[1];
         return true;
      }
   }

   public static boolean scroll(int var0, int var1, double var2) {
      ScWidget var4 = hit(var0, var1);
      if (var4 == null) {
         return false;
      } else {
         float[] var5 = box(var4, lastSW, lastSH);
         if (var4 instanceof ScSpotify var6) {
            float var7 = (var0 - var5[0]) / var4.scale;
            float var8 = (var1 - var5[1]) / var4.scale;
            if (ScSpotifyCard.overVolume(var7, var8)) {
               ScSpotifyCard.scrollVolume(var6, var2);
               return true;
            }
         }

         float var10 = var5[0] + var4.w * var4.scale / 2.0F;
         float var11 = var5[1] + var4.h * var4.scale / 2.0F;
         var4.scale = clamp(Math.round((var4.scale + (float)var2 * 0.1F) * 10.0F) / 10.0F, 0.5F, 3.0F);
         float var12 = var4.w * var4.scale;
         float var9 = var4.h * var4.scale;
         place(
            var4,
            clamp(var10 - var12 / 2.0F, 0.0F, Math.max(0.0F, lastSW - var12)),
            clamp(var11 - var9 / 2.0F, 0.0F, Math.max(0.0F, lastSH - var9)),
            lastSW,
            lastSH
         );
         save();
         return true;
      }
   }

   private static ScWidget hit(int var0, int var1) {
      for (int var2 = WIDGETS.size() - 1; var2 >= 0; var2--) {
         ScWidget var3 = WIDGETS.get(var2);
         if (var3.isActive() && !(var3.w <= 0.0F)) {
            float[] var4 = box(var3, lastSW, lastSH);
            if (var0 >= var4[0] && var1 >= var4[1] && var0 <= var4[0] + var3.w * var3.scale && var1 <= var4[1] + var3.h * var3.scale) {
               return var3;
            }
         }
      }

      return null;
   }

   private static void endDrag() {
      dragging = null;
      save();
   }

   private static float[] box(ScWidget var0, int var1, int var2) {
      float var3 = var0.w * var0.scale;
      float var4 = var0.h * var0.scale;
      float var5 = var0.right ? var1 - var0.edgeX - var3 : var0.edgeX;
      float var6 = var0.bottom ? var2 - var0.edgeY - var4 : var0.edgeY;
      return new float[]{clamp(var5, 0.0F, Math.max(0.0F, var1 - var3)), clamp(var6, 0.0F, Math.max(0.0F, var2 - var4))};
   }

   private static void place(ScWidget var0, float var1, float var2, int var3, int var4) {
      float var5 = var0.w * var0.scale;
      float var6 = var0.h * var0.scale;
      var0.right = var1 + var5 / 2.0F > var3 / 2.0F;
      var0.bottom = var2 + var6 / 2.0F > var4 / 2.0F;
      var0.edgeX = var0.right ? var3 - var1 - var5 : var1;
      var0.edgeY = var0.bottom ? var4 - var2 - var6 : var2;
   }

   private static boolean measure(ScWidget var0, MinecraftClient var1, boolean var2, float var3) {
      if (var0 instanceof ScSpotify var14) {
         SpotifyLink.start();
         if (!SpotifyLink.connected && !var2) {
            return false;
         } else {
            var0.w = 172.0F;
            var0.h = ScSpotifyCard.height(var14);
            return true;
         }
      } else if (var0 instanceof ScWatermark var13) {
         float var16 = logoWidth(14.0F);
         String var18 = var13.showName.get() ? playerName(var1.player) : null;
         float var20 = Math.max(
            width("SoberClient", "geist-semibold.ttf", 8.0F, 0.2F), var18 == null ? 0.0F : width(var18, "robotomono-medium.ttf", 6.4F, 0.0F)
         );
         var0.w = 9.0F + var16 + 8.0F + var20 + 11.0F;
         var0.h = var18 == null ? 24.0F : 31.0F;
         return true;
      } else if (var0 instanceof ScModuleList var12) {
         List var15 = shownModules(var12, var3);
         if (var15.isEmpty()) {
            if (!var2) {
               return false;
            } else {
               var0.w = width("Module List", "geist-medium.ttf", 6.8F, 0.0F) + 12.0F;
               var0.h = 22.0F;
               return true;
            }
         } else {
            float var17 = 0.0F;
            float var19 = 0.0F;

            for (Module var9 : (Iterable<Module>)(Iterable)var15) {
               float var10 = ease(SLIDE.get(var9));
               var17 = Math.max(var17, rowWidth(var9, var12.info.get()) * var10);
               var19 += 11.0F * var10;
            }

            var0.w = var17 + 12.0F;
            var0.h = var19 + 10.0F;
            return true;
         }
      } else if (!(var0 instanceof ScEffects)) {
         String[] var11 = chip(var0, var1);
         if (var11 == null) {
            return false;
         } else {
            var0.w = 7.0F + width(var11[0], "geist-medium.ttf", 6.5F, 0.0F) + 6.0F + width(var11[1], "robotomono-medium.ttf", 6.6F, 0.0F) + 7.0F;
            var0.h = 15.0F;
            return true;
         }
      } else {
         List var4 = effectRows(var1);
         if (var4.isEmpty()) {
            if (!var2) {
               return false;
            } else {
               var0.w = width("Effects", "geist-medium.ttf", 6.6F, 0.0F) + 12.0F;
               var0.h = 22.0F;
               return true;
            }
         } else {
            float var5 = 0.0F;
            float var6 = 0.0F;

            for (String[] var8 : (Iterable<String[]>)(Iterable)var4) {
               var5 = Math.max(var5, width(var8[0], "geist-medium.ttf", 6.6F, 0.0F));
               var6 = Math.max(var6, width(var8[1], "robotomono-medium.ttf", 6.3F, 0.0F));
            }

            var0.w = 6.0F + var5 + 12.0F + var6 + 6.0F;
            var0.h = var4.size() * 11 + 10;
            return true;
         }
      }
   }

   private static void draw(ScWidget var0, DrawContext var1, MinecraftClient var2, boolean var3) {
      int var4 = Math.round(var0.w);
      int var5 = Math.round(var0.h);
      float var6 = var0.glassStrength();
      if (var0 instanceof ScSpotify var21) {
         glass(var1, 0, 0, var4, var5, 10, var6);
         ScSpotifyCard.draw(var1, var21, var4, var5, var0.scale);
      } else if (var0 instanceof ScWatermark var20) {
         glass(var1, 0, 0, var4, var5, 9, var6);
         float var24 = 14.0F;
         float var26 = logoWidth(var24);
         BrandTextures.Sprite var28 = BrandTextures.fit("sc_logo", var24 * Smooth.pixelsPerUnit(var1) * 2.0F * var0.scale);
         if (var28 != null) {
            SoberScreen.image(var1, var28, 9.0F, (var5 - var24) / 2.0F, var26, var24, -1);
         }

         int var30 = Math.round(9.0F + var26 + 8.0F);
         Smooth.rect(var1, var30 - 5, 7, 1, var5 - 14, 0, 654311423);
         String var32 = var20.showName.get() ? playerName(var2.player) : null;
         shadowed(var1, "SoberClient", "geist-semibold.ttf", var30, var32 == null ? 15.0F : 13.0F, 8.0F, 0.2F, -1);
         if (var32 != null) {
            shadowed(var1, var32, "robotomono-medium.ttf", var30, 23.5F, 6.4F, 0.0F, -5656643);
         }
      } else if (var0 instanceof ScModuleList var19) {
         glass(var1, 0, 0, var4, var5, 8, var6);
         List var23 = shownModules(var19, 0.0F);
         if (var23.isEmpty()) {
            shadowed(var1, "Module List", "geist-medium.ttf", 6.0F, 14.0F, 6.8F, 0.0F, -5656643);
         } else {
            boolean var25 = var19.info.get();
            float var27 = 5.0F;

            for (Module var31 : (Iterable<Module>)(Iterable)var23) {
               float var13 = ease(SLIDE.get(var31));
               int var14 = Math.round(255.0F * var13);
               float var15 = rowWidth(var31, var25);
               float var16 = var0.right ? var4 - 6 - var15 + (1.0F - var13) * 14.0F : 6.0F - (1.0F - var13) * 14.0F;
               shadowed(var1, var31.name, "geist-medium.ttf", var16, var27 + 6.6F, 6.8F, 0.0F, alpha(-1, var14));
               String var17 = var25 ? info(var31) : null;
               if (var17 != null) {
                  shadowed(
                     var1,
                     var17,
                     "robotomono-medium.ttf",
                     var16 + width(var31.name, "geist-medium.ttf", 6.8F, 0.0F) + 4.0F,
                     var27 + 6.6F,
                     6.1F,
                     0.0F,
                     alpha(-5656643, var14)
                  );
               }

               var27 += 11.0F * var13;
            }
         }
      } else if (!(var0 instanceof ScEffects)) {
         String[] var18 = chip(var0, var2);
         if (var18 != null) {
            glass(var1, 0, 0, var4, var5, 7, var6);
            shadowed(var1, var18[0], "geist-medium.ttf", 7.0F, 10.0F, 6.5F, 0.0F, -5656643);
            float var22 = width(var18[1], "robotomono-medium.ttf", 6.6F, 0.0F);
            shadowed(var1, var18[1], "robotomono-medium.ttf", var4 - 7 - var22, 10.1F, 6.6F, 0.0F, -1775634);
         }
      } else {
         glass(var1, 0, 0, var4, var5, 8, var6);
         List var7 = effectRows(var2);
         if (var7.isEmpty()) {
            shadowed(var1, "Effects", "geist-medium.ttf", 6.0F, 14.0F, 6.6F, 0.0F, -5656643);
         } else {
            boolean var8 = System.currentTimeMillis() / 400L % 2L == 0L;
            float var9 = 5.0F;

            for (String[] var11 : (Iterable<String[]>)(Iterable)var7) {
               shadowed(var1, var11[0], "geist-medium.ttf", 6.0F, var9 + 6.6F, 6.6F, 0.0F, -1);
               float var12 = width(var11[1], "robotomono-medium.ttf", 6.3F, 0.0F);
               shadowed(var1, var11[1], "robotomono-medium.ttf", var4 - 6 - var12, var9 + 6.6F, 6.3F, 0.0F, var11[2].equals("1") && var8 ? -5656643 : -1775634);
               var9 += 11.0F;
            }
         }
      }
   }

   private static String[] chip(ScWidget var0, MinecraftClient var1) {
      ClientPlayerEntity var2 = var1.player;
      if (var0 instanceof ScFps) {
         return new String[]{"FPS", Integer.toString(var1.getCurrentFps())};
      } else if (var0 instanceof ScPing) {
         int var7 = ping(var1, var2);
         return new String[]{"Ping", var7 < 0 ? "--" : var7 + " ms"};
      } else if (var0 instanceof ScTps) {
         double var6 = ScWidgets.Metrics.tps();
         return new String[]{"TPS", var6 <= 0.0 ? "--" : String.format(Locale.ROOT, "%.1f", var6)};
      } else if (var0 instanceof ScSpeed) {
         return new String[]{"Speed", String.format(Locale.ROOT, "%.1f b/s", ScWidgets.Metrics.bps(var2))};
      } else if (var0 instanceof ScCoords var5) {
         String var8 = String.format(Locale.ROOT, "%d  %d  %d", (int)Math.floor(var2.getX()), (int)Math.floor(var2.getY()), (int)Math.floor(var2.getZ()));
         if (var5.facing.get()) {
            var8 = var8 + "  " + facing(var2);
         }

         return new String[]{"XYZ", var8};
      } else if (var0 instanceof ScClock var3) {
         DateTimeFormatter var4 = var3.twelveHour.get() ? DateTimeFormatter.ofPattern("h:mm a", Locale.ROOT) : DateTimeFormatter.ofPattern("HH:mm");
         return new String[]{"Time", LocalTime.now().format(var4)};
      } else {
         return null;
      }
   }

   private static List<Module> shownModules(ScModuleList var0, float var1) {
      ArrayList var2 = new ArrayList();

      for (Module var4 : SoberClient.MODULES.all()) {
         boolean var5 = var4.isActive() && var4.showInHud() && !(var4 instanceof ScWidget);
         float var6 = SLIDE.getOrDefault(var4, 0.0F);
         if (var1 > 0.0F) {
            var6 += ((var5 ? 1.0F : 0.0F) - var6) * Math.min(1.0F, 0.22F * var1);
            if (Math.abs(var6 - (var5 ? 1.0F : 0.0F)) < 0.01F) {
               var6 = var5 ? 1.0F : 0.0F;
            }

            SLIDE.put(var4, var6);
         }

         if (var6 > 0.01F) {
            var2.add(var4);
         }
      }

      boolean var7 = var0.info.get();
      if (var0.sort.get() == ScModuleList.Sort.Alphabetical) {
         var2.sort(Comparator.comparing(var0x -> ((dev.sober.module.Module)var0x).name.toLowerCase(Locale.ROOT)));
      } else {
         var2.sort(Comparator.comparingDouble(var1x -> -rowWidth((dev.sober.module.Module)var1x, var7)));
      }

      return var2;
   }

   private static float rowWidth(Module var0, boolean var1) {
      float var2 = width(var0.name, "geist-medium.ttf", 6.8F, 0.0F);
      String var3 = var1 ? info(var0) : null;
      if (var3 != null) {
         var2 += width(var3, "robotomono-medium.ttf", 6.1F, 0.0F) + 4.0F;
      }

      return var2;
   }

   private static String info(Module var0) {
      try {
         String var1 = var0.getInfoString();
         return var1 != null && !var1.isBlank() ? var1 : null;
      } catch (RuntimeException var2) {
         return null;
      }
   }

   private static List<String[]> effectRows(MinecraftClient var0) {
      ArrayList var1 = new ArrayList();
      if (effectsBroken) {
         return var1;
      } else {
         Collection var2;
         try {
            var2 = var0.player.getStatusEffects();
         } catch (LinkageError var9) {
            effectsBroken = true;
            return var1;
         }

         if (var2 == null) {
            return var1;
         } else {
            for (StatusEffectInstance var4 : (Iterable<StatusEffectInstance>)(Iterable)var2) {
               String var5 = effectName(var4);
               int var6 = var4.getAmplifier();
               if (var6 > 0) {
                  var5 = var5 + " " + roman(var6 + 1);
               }

               int var7 = var4.getDuration();
               String var8 = var7 < 0 ? "--:--" : String.format(Locale.ROOT, "%d:%02d", var7 / 1200, var7 / 20 % 60);
               var1.add(new String[]{var5, var8, var7 >= 0 && var7 < 200 ? "1" : "0"});
            }

            return var1;
         }
      }
   }

   private static String effectName(StatusEffectInstance var0) {
      try {
         StatusEffect var1 = var0.getEffectType().value();
         String var2 = var1.getName().getString();
         if (var2 != null && !var2.isBlank()) {
            return var2;
         }
      } catch (RuntimeException | LinkageError var3) {
      }

      return "Effect";
   }

   private static String playerName(ClientPlayerEntity var0) {
      if (nameBroken) {
         return null;
      } else {
         try {
            return var0.getName().getString();
         } catch (RuntimeException | LinkageError var2) {
            nameBroken = true;
            return null;
         }
      }
   }

   private static int ping(MinecraftClient var0, ClientPlayerEntity var1) {
      if (pingBroken) {
         return -1;
      } else {
         try {
            ClientPlayNetworkHandler var2 = var0.getNetworkHandler();
            if (var2 == null) {
               return -1;
            } else {
               PlayerListEntry var3 = var2.getPlayerListEntry(var1.getUuid());
               return var3 == null ? -1 : var3.getLatency();
            }
         } catch (RuntimeException | LinkageError var4) {
            pingBroken = true;
            return -1;
         }
      }
   }

   private static String facing(ClientPlayerEntity var0) {
      float var1 = (var0.getYaw(1.0F) % 360.0F + 360.0F) % 360.0F;
      return DIRS[Math.round(var1 / 45.0F) & 7];
   }

   private static String roman(int var0) {
      return switch (var0) {
         case 2 -> "II";
         case 3 -> "III";
         case 4 -> "IV";
         case 5 -> "V";
         case 6 -> "VI";
         case 7 -> "VII";
         case 8 -> "VIII";
         case 9 -> "IX";
         case 10 -> "X";
         default -> Integer.toString(var0);
      };
   }

   private static Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("sober-sc-hud.properties");
   }

   public static void load() {
      Properties var0 = new Properties();

      try {
         Path var1 = file();
         if (Files.exists(var1)) {
            try (InputStream var2 = Files.newInputStream(var1)) {
               var0.load(var2);
            }
         }
      } catch (Exception var8) {
         System.err.println("[Sober] SC HUD layout could not be read: " + var8);
      }

      for (ScWidget var11 : WIDGETS) {
         String var3 = var11.getClass().getSimpleName() + ".";

         try {
            if (var0.containsKey(var3 + "x")) {
               var11.edgeX = Float.parseFloat(var0.getProperty(var3 + "x"));
               var11.edgeY = Float.parseFloat(var0.getProperty(var3 + "y"));
               var11.right = Boolean.parseBoolean(var0.getProperty(var3 + "right"));
               var11.bottom = Boolean.parseBoolean(var0.getProperty(var3 + "bottom"));
               var11.scale = clamp(Float.parseFloat(var0.getProperty(var3 + "scale", "1")), 0.5F, 3.0F);
            }
         } catch (RuntimeException var5) {
            var11.resetLayout();
         }

         boolean var4 = Boolean.parseBoolean(var0.getProperty(var3 + "on", "true"));
         if (var4 != var11.isActive()) {
            var11.setEnabledSilently(var4);
         }

         SAVED_ON.put(var11, var4);
      }

      for (Module var12 : EXTRA) {
         boolean var13 = Boolean.parseBoolean(var0.getProperty(var12.getClass().getSimpleName() + ".on", "false"));
         if (var13 != var12.isActive()) {
            var12.setEnabledSilently(var13);
         }

         EXTRA_ON.put(var12, var13);
      }
   }

   public static void save() {
      Properties var0 = new Properties();

      for (ScWidget var2 : WIDGETS) {
         String var3 = var2.getClass().getSimpleName() + ".";
         var0.setProperty(var3 + "x", Float.toString(var2.edgeX));
         var0.setProperty(var3 + "y", Float.toString(var2.edgeY));
         var0.setProperty(var3 + "right", Boolean.toString(var2.right));
         var0.setProperty(var3 + "bottom", Boolean.toString(var2.bottom));
         var0.setProperty(var3 + "scale", Float.toString(var2.scale));
         var0.setProperty(var3 + "on", Boolean.toString(var2.isActive()));
      }

      for (Module var10 : EXTRA) {
         var0.setProperty(var10.getClass().getSimpleName() + ".on", Boolean.toString(var10.isActive()));
      }

      try {
         Path var9 = file();
         Files.createDirectories(var9.getParent());

         try (OutputStream var11 = Files.newOutputStream(var9)) {
            var0.store(var11, "SC HUD layout");
         }
      } catch (Exception var7) {
         System.err.println("[Sober] SC HUD layout could not be saved: " + var7);
      }
   }

   private static float logoWidth(float var0) {
      BrandTextures.Sprite var1 = BrandTextures.get("sc_logo");
      return var1 == null ? var0 * 1.84F : var0 * var1.width() / var1.height();
   }

   private static void glass(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6) {
      float var7 = Math.max(2.0F, Math.min(13.0F, Math.min(var3, var4) * 0.13F));

      boolean var8;
      try {
         var8 = Backdrop.glass(var0, var1, var2, var3, var4, var5, var6, var7, 724241);
      } catch (RuntimeException var10) {
         var8 = false;
      }

      if (!var8) {
         Smooth.rect(var0, var1, var2, var3, var4, var5, alpha(1382173, Math.round(150.0F * var6)));
      }

      Smooth.rect(var0, var1 + var5, var2 + 1, Math.max(0, var3 - var5 * 2), 1, 0, alpha(-1, Math.round(44.0F * var6)));
      Smooth.outline(var0, var1, var2, var3, var4, var5, alpha(-1, Math.round(58.0F * var6)));
   }

   static float width(String var0, String var1, float var2, float var3) {
      if ("minecraft".equals(var1)) {
         MinecraftClient var5 = MinecraftClient.getInstance();
         return var5.textRenderer.getWidth(Text.literal(var0)) * var2 / 8.0F;
      } else if (CrispText.canDisplay(var0, var1)) {
         return CrispText.width(var0, var1, var2, var3);
      } else {
         MinecraftClient var4 = MinecraftClient.getInstance();
         return var4.textRenderer.getWidth(Text.literal(var0)) * var2 / 8.6F;
      }
   }

   static void shadowed(DrawContext var0, String var1, String var2, float var3, float var4, float var5, float var6, int var7) {
      if ("minecraft".equals(var2)) {
         mcText(var0, var1, var3, var4, var5, var7, true);
      } else {
         text(var0, var1, var2, var3 + 0.5F, var4 + 0.6F, var5, var6, alpha(-16777216, (var7 >>> 24) * 110 / 255));
         text(var0, var1, var2, var3, var4, var5, var6, var7);
      }
   }

   static void text(DrawContext var0, String var1, String var2, float var3, float var4, float var5, float var6, int var7) {
      if ("minecraft".equals(var2)) {
         mcText(var0, var1, var3, var4, var5, var7, false);
      } else {
         if (CrispText.canDisplay(var1, var2)) {
            CrispText.draw(var0, var1, var2, var3, var4, var5, var6, var7);
         } else {
            MinecraftClient var8 = MinecraftClient.getInstance();
            var0.drawText(var8.textRenderer, Text.literal(var1), Math.round(var3), Math.round(var4 - 7.0F), var7, false);
         }
      }
   }

   private static void mcText(DrawContext var0, String var1, float var2, float var3, float var4, int var5, boolean var6) {
      MinecraftClient var7 = MinecraftClient.getInstance();
      float var8 = var4 / 8.0F;
      dev.sober.compat.Matriz2D var9 = dev.sober.compat.Matriz2D.of(var0);
      var9.pushMatrix();
      var9.translate(var2, var3 - 7.0F * var8);
      var9.scale(var8, var8);

      try {
         var0.drawText(var7.textRenderer, Text.literal(var1), 0, 0, var5, var6);
      } finally {
         var9.popMatrix();
      }
   }

   private static float ease(Float var0) {
      float var1 = var0 == null ? 0.0F : var0;
      return 1.0F - (1.0F - var1) * (1.0F - var1);
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static int alpha(int var0, int var1) {
      return Math.max(0, Math.min(255, var1)) << 24 | var0 & 16777215;
   }

   private static final class Metrics {
      private static double lastX = Double.NaN;
      private static double lastZ;
      private static double speed;
      private static long lastNanos;
      private static final Map<String, Field> FIELDS = new HashMap<>();

      static double bps(ClientPlayerEntity var0) {
         long var1 = System.nanoTime();
         double var3 = var0.getX();
         double var5 = var0.getZ();
         if (Double.isNaN(lastX)) {
            lastX = var3;
            lastZ = var5;
            lastNanos = var1;
            return speed;
         } else {
            double var7 = (var1 - lastNanos) / 1.0E9;
            if (var7 >= 0.05) {
               double var9 = var3 - lastX;
               double var11 = var5 - lastZ;
               double var13 = Math.sqrt(var9 * var9 + var11 * var11) / var7;
               if (var13 < 200.0) {
                  speed = speed + (var13 - speed) * 0.5;
               }

               lastX = var3;
               lastZ = var5;
               lastNanos = var1;
            }

            return speed;
         }
      }

      static double tps() {
         double var0 = readStatic("dev.sober.gui.HudMetrics", "tps");
         return var0 > 0.0 ? var0 : readStatic("dusk.cord.ClientWidgets", "tps");
      }

      private static double readStatic(String var0, String var1) {
         String var2 = var0 + "#" + var1;

         try {
            Field var3 = FIELDS.get(var2);
            if (var3 == null) {
               if (FIELDS.containsKey(var2)) {
                  return -1.0;
               }

               var3 = Class.forName(var0).getDeclaredField(var1);
               var3.setAccessible(true);
               FIELDS.put(var2, var3);
            }

            double var4 = var3.getDouble(null);
            return var4 > 0.0 && var4 <= 25.0 ? var4 : -1.0;
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var6) {
            FIELDS.put(var2, null);
            return -1.0;
         }
      }
   }
}
