package dusk;

import com.google.gson.JsonParser;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Map.Entry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class StreamHud implements ClientModInitializer {
   static final NowPlaying media = new NowPlaying();
   static final StreamGlass glass = new StreamGlass();
   static Path file;
   static boolean ready;
   static final StreamHud.Player player = new StreamHud.Player();
   static final StreamHud.Songs songs = new StreamHud.Songs();
   static final List<Module> mods = List.of(player);
   static PositionedSoundInstance sound;
   static Dance last;
   static int volume;

   static void save() {
      if (ready) {
         media.lyrics = player.sky.get();
         Properties var0 = new Properties();

         for (Module var2 : mods) {
            var0.setProperty(var2.name, var2.isActive() + "");

            for (Setting var4 : var2.getSettings()) {
               var0.setProperty(var4.name, var4.save().toString());
            }
         }

         try (OutputStream var8 = Files.newOutputStream(file)) {
            var0.store(var8, "Sober music");
         } catch (Exception var7) {
            SoberClient.LOG.warn("Music settings could not be saved", var7);
         }
      }
   }

   public void onInitializeClient() {
      file = FabricLoader.getInstance().getConfigDir().resolve("sober-music.properties");
      Properties var1 = new Properties();
      if (Files.isRegularFile(file)) {
         try (InputStream var2 = Files.newInputStream(file)) {
            var1.load(var2);
         } catch (Exception var10) {
         }
      }

      for (Module var3 : mods) {
         SoberClient.MODULES.add(var3);

         for (Setting var5 : var3.getSettings()) {
            if (var1.containsKey(var5.name)) {
               try {
                  var5.load(JsonParser.parseString(var1.getProperty(var5.name)));
               } catch (Exception var7) {
               }
            }

            var5.onChanged(var0 -> save());
         }

         var3.setEnabled(Boolean.parseBoolean(var1.getProperty(var3.name, var3 == songs ? "true" : "false")));
      }

      ready = true;
      WorldRenderEvents.END_MAIN.register((EndMain)var0 -> glass.capture(player.isActive()));
      HudElementRegistry.addLast(Identifier.of("soberbeats", "player"), StreamHud::draw);
      ClientTickEvents.END_CLIENT_TICK.register(StreamHud::tick);
   }

   static String song(Dance var0) {
      return Choreo.song(var0);
   }

   static void tick(MinecraftClient var0) {
      Choreo.tick(var0);
   }

   static String clock(long var0) {
      long var2 = var0 / 1000L;
      return var2 / 60L + ":" + (var2 % 60L < 10L ? "0" : "") + var2 % 60L;
   }

   static String fit(TextRenderer var0, String var1, int var2) {
      return var0.getWidth(var1) <= var2 ? var1 : var0.trimToWidth(var1, Math.max(1, var2 - 9)) + "...";
   }

   static void draw(DrawContext var0, RenderTickCounter var1) {
      MinecraftClient var2 = MinecraftClient.getInstance();
      if (player.isActive() && var2.player != null && !var2.options.hudHidden && !BeatsCard.draw(var0, var2)) {
         drawPlain(var0, var2);
      }
   }

   static void drawPlain(DrawContext var0, MinecraftClient var1) {
      TextRenderer var2 = var1.textRenderer;
      NowPlaying.Track var3 = media.current;
      List var4 = media.history;
      int var5 = var0.getScaledWindowWidth();
      int var6 = var0.getScaledWindowHeight();
      int var7 = Math.min(var5 - 10, 222);
      byte var8 = 46;
      if (var7 >= 135) {
         int var9 = player.recent.get() && var3 != null ? var4.size() : 0;
         int var10 = 5 + (var5 - var7 - 10) * player.x.get() / 100;
         int var11 = 4 + Math.max(0, var6 - var8 - 8 - var9 * 12) * player.y.get() / 100;
         dev.sober.compat.Matriz2D var12 = dev.sober.compat.Matriz2D.of(var0);
         var12.pushMatrix();

         try {
            var12.translate(var10, var11);
            if (glass.draw(var0, 0, var7, var8, 255) == 255) {
               Wheel.box(var0, var7 / 2, var8 / 2, var7, var8, -987287230);
            }
         } finally {
            var12.popMatrix();
         }

         boolean var13 = var3 != null && var3.playing();
         long var14 = var3 == null ? 0L : var3.time();
         long var16 = var3 == null ? 0L : var3.duration();

         for (int var18 = 0; var18 < 5; var18++) {
            int var19 = var13 ? 3 + (int)(7.0 * (0.5 + 0.5 * Math.sin(var14 * 0.009 + var18 * 1.55))) : 2 + (2 - Math.abs(2 - var18)) * 2;
            int var20 = var10 + 13 + var18 * 5;
            var0.fill(var20, var11 + 23 - var19, var20 + 3, var11 + 23 + var19, -9830485);
         }

         int var37 = var10 + 49;
         var0.method_51433(var2, fit(var2, var3 == null ? "Spotify" : var3.title(), var7 - 63), var37, var11 + 8, -1, true);
         var0.method_51433(var2, fit(var2, var3 == null ? media.status : var3.artist(), var7 - 63), var37, var11 + 20, -2037260, true);
         int var38 = var7 - 99;
         var0.fill(var37, var11 + 34, var37 + var38, var11 + 36, -1996488705);
         if (var16 > 0L) {
            var0.fill(var37, var11 + 34, var37 + (int)(var38 * var14 / var16), var11 + 36, -10289242);
         }

         var0.method_51433(var2, clock(var14), var10 + var7 - 42, var11 + 30, -1376266, true);

         for (int var39 = 0; var39 < var9; var39++) {
            String[] var21 = ((String)var4.get(var39)).split("\n", 2);
            var0.drawCenteredTextWithShadow(
               var2, fit(var2, var21[1] + "  -  " + var21[0], var7 - 12), var10 + var7 / 2, var11 + var8 + 3 + var39 * 12, -2431500
            );
         }

         NowPlaying.Words var40 = media.words;
         if (player.sky.get() && var3 != null && var40 != null && var40.key().equals(var3.key())) {
            Entry var41 = var40.lines().floorEntry(var14 + player.sync.get().intValue());
            if (var41 != null && !((String)var41.getValue()).isBlank()) {
               Camera var22 = var1.gameRenderer.getCamera();
               double var23 = Math.toRadians(var22.getYaw());
               Vec3d var25 = var22.method_71156()
                  .add(-80.0 * Math.sin(var23), 80.0 * Math.tan(Math.toRadians(player.elevation.get().intValue())), 80.0 * Math.cos(var23));
               Vec3d var26 = var1.gameRenderer.method_70778(var25);
               if (var26.getZ() >= -1.0 && var26.getZ() < 1.0 && Math.abs(var26.getY()) < 1.0) {
                  int var27 = (int)((1.0 - var26.getY()) * var6 / 2.0);
                  if (var27 > var11 - 13 && var27 < var11 + var8 + var9 * 12 + 10) {
                     var27 = var11 + var8 + var9 * 12 + 11;
                  }

                  float var28 = Math.min(1.45F, (var5 - 22.0F) / Math.max(1, var2.getWidth((String)var41.getValue())));
                  var28 = Math.max(0.85F, var28);
                  dev.sober.compat.Matriz2D var29 = dev.sober.compat.Matriz2D.of(var0);
                  var29.pushMatrix();

                  try {
                     var29.translate(var5 * 0.5F, var27);
                     var29.scale(var28, var28);
                     var0.drawCenteredTextWithShadow(var2, fit(var2, (String)var41.getValue(), (int)((var5 - 18) / var28)), 0, -4, -590849);
                  } finally {
                     var29.popMatrix();
                  }
               }
            }
         }
      }
   }

   static final class Player extends Module {
      final BoolSetting sky = new BoolSetting("Sky Lyrics", "Send track title and artist to LRCLIB for synced lyrics in the sky.", false);
      final BoolSetting recent = new BoolSetting("Recent tracks", "Show up to three previous tracks from this session.", true);
      final IntSetting x = new IntSetting("Horizontal (%)", "Position across the screen.", 50, 0, 100);
      final IntSetting y = new IntSetting("Vertical (%)", "Position down the screen.", 2, 0, 100);
      final IntSetting elevation = new IntSetting("Sky angle", "Height of the lyric line above the horizon.", 20, 5, 65);
      final IntSetting sync = new IntSetting("Lyrics offset (ms)", "Positive values show lines earlier.", 0, -3000, 3000);

      Player() {
         super("Spotify", "Now playing from the Spotify desktop app on Windows.", Category.VISUALS);
         this.add(this.recent);
         this.add(this.x);
         this.add(this.y);
         this.add(this.sky);
         this.add(this.elevation.visible(this.sky::get));
         this.add(this.sync.visible(this.sky::get));
      }

      @Override
      public boolean bindable() {
         return false;
      }

      @Override
      public void onEnable() {
         StreamHud.media.lyrics = this.sky.get();
         StreamHud.media.start();
         StreamHud.save();
      }

      @Override
      public void onDisable() {
         StreamHud.media.stop();
         StreamHud.save();
      }
   }

   static final class Songs extends Module {
      final IntSetting level = new IntSetting("Volume (%)", "Also follows the Jukebox volume.", 45, 0, 100);

      Songs() {
         super("Emote Music", "Loop a local track while dancing.", Category.EMODES);
         this.add(this.level);
      }

      @Override
      public boolean bindable() {
         return false;
      }

      @Override
      public void onEnable() {
         StreamHud.save();
      }

      @Override
      public void onDisable() {
         StreamHud.save();
      }
   }
}
