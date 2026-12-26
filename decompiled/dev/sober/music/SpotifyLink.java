package dev.sober.music;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.ProcessBuilder.Redirect;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;

public final class SpotifyLink {
   public static volatile boolean connected;
   public static volatile String status = "Open Spotify";
   public static volatile String title = "";
   public static volatile String artist = "";
   public static volatile String album = "";
   public static volatile long durationMs;
   public static volatile boolean playing;
   public static volatile Boolean shuffle;
   public static volatile int repeat = -1;
   public static volatile boolean canShuffle = true;
   public static volatile boolean canRepeat = true;
   public static volatile float volume = -1.0F;
   public static volatile byte[] cover;
   public static volatile int coverVersion;
   private static volatile long positionMs;
   private static volatile long stamp;
   private static volatile long localUntil;
   private static volatile Writer commands;
   private static volatile boolean started;

   private SpotifyLink() {
   }

   public static boolean supported() {
      return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
   }

   public static synchronized void start() {
      if (!started) {
         started = true;
         if (!supported()) {
            status = "Spotify linking needs Windows";
         } else {
            Thread var0 = new Thread(SpotifyLink::loop, "Sober Spotify link");
            var0.setDaemon(true);
            var0.start();
         }
      }
   }

   private static void loop() {
      while (true) {
         Process var0 = null;

         try {
            Path var1 = writeScript();
            String var2 = System.getenv().getOrDefault("SystemRoot", "C:\\Windows") + "\\System32\\WindowsPowerShell\\v1.0\\powershell.exe";
            var0 = new ProcessBuilder(var2, "-NoLogo", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-File", var1.toString())
               .redirectError(Redirect.DISCARD)
               .start();
            commands = new OutputStreamWriter(var0.getOutputStream(), StandardCharsets.UTF_8);
            status = "Connecting to Spotify";

            String var4;
            try (BufferedReader var3 = var0.inputReader(StandardCharsets.UTF_8)) {
               while ((var4 = var3.readLine()) != null) {
                  accept(var4);
               }
            }
         } catch (Exception var15) {
            status = "Spotify link unavailable";
         } finally {
            commands = null;
            connected = false;
            if (var0 != null) {
               var0.destroy();
            }
         }

         try {
            Thread.sleep(4000L);
         } catch (InterruptedException var12) {
            return;
         }
      }
   }

   private static Path writeScript() throws Exception {
      String var0;
      try (InputStream var1 = SpotifyLink.class.getResourceAsStream("/dusk/SoberSpotify.ps1")) {
         if (var1 == null) {
            throw new IllegalStateException("missing helper");
         }

         var0 = new String(var1.readAllBytes(), StandardCharsets.UTF_8);
      }

      var0 = var0.replace("PARENTID", Long.toString(ProcessHandle.current().pid()));
      Path var7 = Path.of(System.getProperty("java.io.tmpdir"), "sober-spotify.ps1");
      byte[] var2 = var0.getBytes(StandardCharsets.UTF_8);
      byte[] var3 = new byte[var2.length + 3];
      var3[0] = -17;
      var3[1] = -69;
      var3[2] = -65;
      System.arraycopy(var2, 0, var3, 3, var2.length);
      Files.write(var7, var3);
      return var7;
   }

   private static void accept(String var0) {
      JsonObject var1;
      try {
         JsonElement var2 = JsonParser.parseString(var0);
         if (!var2.isJsonObject()) {
            return;
         }

         var1 = var2.getAsJsonObject();
      } catch (RuntimeException var9) {
         return;
      }

      if (!var1.has("error")) {
         if (var1.has("none")) {
            connected = false;
            playing = false;
            status = "Play a song in Spotify";
         } else {
            connected = true;
            status = "";
            durationMs = var1.has("duration") ? var1.get("duration").getAsLong() : 0L;
            String var10 = str(var1, "title");
            String var3 = str(var1, "artist");
            if (!var10.equals(title) || !var3.equals(artist)) {
               title = var10;
               artist = var3;
               album = str(var1, "album");
            }

            boolean var4 = var1.has("playing") && var1.get("playing").getAsBoolean();
            long var5 = System.nanoTime();
            if (var5 > localUntil) {
               playing = var4;
               positionMs = var1.has("pos") ? var1.get("pos").getAsLong() : 0L;
               stamp = var5;
            }

            shuffle = var1.has("shuffle") ? var1.get("shuffle").getAsBoolean() : null;
            repeat = var1.has("repeat") ? var1.get("repeat").getAsInt() : -1;
            canShuffle = !var1.has("canShuffle") || var1.get("canShuffle").getAsBoolean();
            canRepeat = !var1.has("canRepeat") || var1.get("canRepeat").getAsBoolean();
            if (var1.has("volume") && var5 > localUntil) {
               volume = (float)var1.get("volume").getAsDouble();
            }

            if (var1.has("cover")) {
               try {
                  byte[] var7 = Base64.getDecoder().decode(var1.get("cover").getAsString());
                  if (var7.length > 0) {
                     cover = var7;
                     coverVersion++;
                  }
               } catch (RuntimeException var8) {
               }
            }
         }
      }
   }

   private static String str(JsonObject var0, String var1) {
      return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : "";
   }

   public static long position() {
      long var0 = positionMs;
      if (playing) {
         var0 += (System.nanoTime() - stamp) / 1000000L;
      }

      return durationMs > 0L ? Math.max(0L, Math.min(durationMs, var0)) : Math.max(0L, var0);
   }

   private static void send(String var0) {
      Writer var1 = commands;
      if (var1 != null) {
         try {
            var1.write(var0 + "\n");
            var1.flush();
         } catch (Exception var3) {
         }
      }
   }

   public static void togglePlay() {
      positionMs = position();
      stamp = System.nanoTime();
      playing = !playing;
      localUntil = System.nanoTime() + 1200000000L;
      send("toggle");
   }

   public static void next() {
      send("next");
   }

   public static void previous() {
      send("prev");
   }

   public static void toggleShuffle() {
      boolean var0 = shuffle == null || !shuffle;
      shuffle = var0;
      send("shuffle " + var0);
   }

   public static void cycleRepeat() {
      byte var0 = switch (repeat) {
         case 1 -> 0;
         case 2 -> 1;
         default -> 2;
      };
      repeat = var0;
      send("repeat " + var0);
   }

   public static void seek(long var0) {
      positionMs = Math.max(0L, var0);
      stamp = System.nanoTime();
      localUntil = System.nanoTime() + 1200000000L;
      send("seek " + positionMs);
   }

   public static void setVolume(float var0) {
      volume = Math.max(0.0F, Math.min(1.0F, var0));
      localUntil = System.nanoTime() + 800000000L;
      send(String.format(Locale.ROOT, "volume %.3f", volume));
   }
}
