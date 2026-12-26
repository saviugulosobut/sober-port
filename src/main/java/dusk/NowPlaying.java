package dusk;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

final class NowPlaying {
   private static final int ART_SIZE = 128;
   private static HttpClient http;
   volatile NowPlaying.Track current;
   volatile NowPlaying.Words words;
   volatile NowPlaying.Art art;
   volatile String status = "Connecting to Spotify";
   volatile List<String> history = List.of();
   volatile boolean lyrics;
   volatile int generation;
   volatile Process process;
   String pending = "";
   long retry;
   private int coverHash;

   static String clean(String var0) {
      return var0.replaceAll("[\\p{Cntrl}§]", " ").strip();
   }

   static String enc(String var0) {
      return URLEncoder.encode(var0, StandardCharsets.UTF_8);
   }

   static NavigableMap<Long, String> parse(String var0) {
      TreeMap var1 = new TreeMap();
      Pattern var2 = Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?\\]");

      for (String var6 : var0.split("\\R")) {
         Matcher var7 = var2.matcher(var6);
         String var8 = clean(var7.replaceAll(""));
         var7.reset();

         while (var7.find()) {
            String var9 = var7.group(3);
            long var10 = Long.parseLong(var7.group(1)) * 60000L
               + Long.parseLong(var7.group(2)) * 1000L
               + Integer.parseInt(((var9 == null ? "" : var9) + "000").substring(0, 3));
            var1.put(var10, var8);
         }
      }

      return var1;
   }

   private static synchronized HttpClient http() {
      if (http == null) {
         http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6L)).followRedirects(Redirect.NORMAL).build();
      }

      return http;
   }

   private static JsonElement get(String var0) throws Exception {
      HttpRequest var1 = HttpRequest.newBuilder(URI.create(var0))
         .timeout(Duration.ofSeconds(10L))
         .header("User-Agent", "SoberClient/1.0 (Minecraft mod; synced lyrics)")
         .header("Accept", "application/json")
         .GET()
         .build();
      HttpResponse var2 = http().send(var1, BodyHandlers.ofString(StandardCharsets.UTF_8));
      return var2.statusCode() != 200 ? null : JsonParser.parseString((String)var2.body());
   }

   private static String synced(JsonElement var0) {
      if (var0 != null && var0.isJsonObject()) {
         JsonElement var1 = var0.getAsJsonObject().get("syncedLyrics");
         if (var1 != null && !var1.isJsonNull()) {
            String var2 = var1.getAsString();
            return var2.isBlank() ? null : var2;
         }
      }

      return null;
   }

   static NavigableMap<Long, String> lookup(NowPlaying.Track var0) throws Exception {
      String var1 = "track_name=" + enc(var0.title) + "&artist_name=" + enc(var0.artist);
      String var2 = "https://lrclib.net/api/get?" + var1;
      if (var0.duration > 0L) {
         var2 = var2 + "&duration=" + Math.round(var0.duration / 1000.0);
      }

      String var3 = synced(get(var2));
      if (var3 == null) {
         JsonElement var4 = get("https://lrclib.net/api/search?" + var1);
         if (var4 != null && var4.isJsonArray()) {
            long var5 = Long.MAX_VALUE;

            for (JsonElement var9 : var4.getAsJsonArray()) {
               String var10 = synced(var9);
               if (var10 != null) {
                  long var11 = 0L;
                  JsonElement var13 = var9.getAsJsonObject().get("duration");
                  if (var0.duration > 0L && var13 != null && !var13.isJsonNull()) {
                     var11 = Math.abs(Math.round(Double.parseDouble(var13.getAsString()) * 1000.0) - var0.duration);
                  }

                  if (var11 < var5) {
                     var5 = var11;
                     var3 = var10;
                  }
               }
            }

            if (var5 > 8000L && var0.duration > 0L) {
               var3 = null;
            }
         }
      }

      return (NavigableMap<Long, String>)(var3 == null ? new TreeMap<>() : parse(var3));
   }

   static NowPlaying.Art decodeArt(String var0, byte[] var1) {
      try {
         BufferedImage var2 = ImageIO.read(new ByteArrayInputStream(var1));
         if (var2 == null) {
            return null;
         } else {
            int var3 = Math.min(var2.getWidth(), var2.getHeight());
            int var4 = Math.max(1, Math.min(128, var3));
            BufferedImage var5 = new BufferedImage(var4, var4, 2);
            Graphics2D var6 = var5.createGraphics();

            try {
               var6.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
               var6.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
               int var7 = (var2.getWidth() - var3) / 2;
               int var8 = (var2.getHeight() - var3) / 2;
               var6.drawImage(var2, 0, 0, var4, var4, var7, var8, var7 + var3, var8 + var3, null);
            } finally {
               var6.dispose();
            }

            byte[] var31 = new byte[var4 * var4 * 4];
            double var32 = 0.0;
            double var10 = 0.0;
            double var12 = 0.0;
            double var14 = 0.0;

            for (int var16 = 0; var16 < var4; var16++) {
               for (int var17 = 0; var17 < var4; var17++) {
                  int var18 = var5.getRGB(var17, var16);
                  int var19 = (var16 * var4 + var17) * 4;
                  int var20 = var18 >> 16 & 0xFF;
                  int var21 = var18 >> 8 & 0xFF;
                  int var22 = var18 & 0xFF;
                  var31[var19] = (byte)var20;
                  var31[var19 + 1] = (byte)var21;
                  var31[var19 + 2] = (byte)var22;
                  var31[var19 + 3] = -1;
                  int var23 = Math.max(var20, Math.max(var21, var22));
                  int var24 = Math.min(var20, Math.min(var21, var22));
                  double var25 = 0.05 + (var23 == 0 ? 0.0 : (double)(var23 - var24) / var23) * (var23 / 255.0);
                  var32 += var25;
                  var10 += var20 * var25;
                  var12 += var21 * var25;
                  var14 += var22 * var25;
               }
            }

            float[] var33 = Color.RGBtoHSB((int)(var10 / var32), (int)(var12 / var32), (int)(var14 / var32), null);
            int var34 = Color.HSBtoRGB(var33[0], Math.min(0.78F, Math.max(var33[1], 0.35F)), Math.max(0.82F, var33[2])) & 16777215;
            return new NowPlaying.Art(var0, var4, var31, var34, Arrays.hashCode(var1));
         }
      } catch (Throwable var30) {
         return null;
      }
   }

   synchronized void stop() {
      this.generation++;
      this.pending = "";
      if (this.process != null) {
         this.process.destroy();
      }

      this.process = null;
      this.current = null;
      this.words = null;
      this.art = null;
      this.coverHash = 0;
      this.history = List.of();
   }

   void start() {
      this.stop();
      int var1 = this.generation;
      this.status = "Connecting to Spotify";
      Thread.ofPlatform()
         .daemon()
         .name("Sober media")
         .start(
            () -> {
               while (this.generation == var1) {
                  try (InputStream var2 = NowPlaying.class.getResourceAsStream("/dusk/Media.ps1")) {
                     String var3 = new String(var2.readAllBytes(), StandardCharsets.UTF_8).replace("PARENTID", ProcessHandle.current().pid() + "");
                     String var4 = System.getenv("SystemRoot") + "\\System32\\WindowsPowerShell\\v1.0\\powershell.exe";
                     Process var5 = new ProcessBuilder(var4, "-NoLogo", "-NoProfile", "-NonInteractive", "-Command", var3)
                        .redirectError(java.lang.ProcessBuilder.Redirect.DISCARD)
                        .start();
                     synchronized (this) {
                        if (var1 != this.generation) {
                           var5.destroy();
                           return;
                        }

                        this.process = var5;
                     }

                     try {
                        String var6;
                        try (BufferedReader var7 = var5.inputReader(StandardCharsets.UTF_8)) {
                           while (var1 == this.generation && (var6 = var7.readLine()) != null) {
                              try {
                                 this.accept(var1, var6);
                              } catch (RuntimeException var23) {
                              }
                           }
                        }
                     } finally {
                        var5.destroy();
                     }
                  } catch (Exception var28) {
                  }

                  if (var1 != this.generation) {
                     return;
                  }

                  this.current = null;
                  this.status = "Media session unavailable";

                  try {
                     Thread.sleep(15000L);
                  } catch (InterruptedException var20) {
                     return;
                  }
               }
            }
         );
   }

   void accept(int var1, String var2) {
      JsonElement var3 = JsonParser.parseString(var2);
      String var4 = null;
      synchronized (this) {
         if (var1 != this.generation) {
            return;
         }

         if (!var3.isJsonNull() && var3.getAsJsonObject().has("title")) {
            JsonObject var6 = var3.getAsJsonObject();
            String var7 = var6.get("title").isJsonNull() ? "" : clean(var6.get("title").getAsString());
            if (var7.isBlank()) {
               this.current = null;
               this.status = "Play a song in Spotify";
            } else {
               NowPlaying.Track var8 = new NowPlaying.Track(
                  var7,
                  var6.get("artist").isJsonNull() ? "" : clean(var6.get("artist").getAsString()),
                  var6.get("pos").getAsLong(),
                  var6.get("duration").getAsLong(),
                  var6.get("playing").getAsBoolean(),
                  System.nanoTime()
               );
               if (this.current != null && !this.current.key().equals(var8.key())) {
                  ArrayList var9 = new ArrayList<>(this.history);
                  var9.remove(this.current.key());
                  var9.remove(var8.key());
                  var9.add(0, this.current.key());
                  this.history = List.copyOf(var9.subList(0, Math.min(3, var9.size())));
               }

               if (this.art != null && !this.art.key().equals(var8.key()) && !var6.has("cover")) {
                  this.art = null;
                  this.coverHash = 0;
               }

               this.current = var8;
               if (var6.has("cover") && !var6.get("cover").isJsonNull()) {
                  var4 = var6.get("cover").getAsString();
               }

               if (this.lyrics
                  && !var8.artist.isBlank()
                  && (this.words == null || !this.words.key.equals(var8.key()))
                  && (!this.pending.equals(var8.key()) || System.nanoTime() >= this.retry)) {
                  this.pending = var8.key();
                  this.retry = System.nanoTime() + 60000000000L;
                  Thread.ofPlatform().daemon().name("Sober lyrics").start(() -> {
                     try {
                        if (var1 != this.generation || !this.lyrics) {
                           return;
                        }

                        NavigableMap var3x = lookup(var8);
                        if (var1 == this.generation && this.lyrics && this.current != null && this.current.key().equals(var8.key())) {
                           this.words = new NowPlaying.Words(var8.key(), var3x);
                        }
                     } catch (Exception var4x) {
                     }
                  });
               }
            }
         } else {
            this.status = var3.isJsonNull() ? "Waiting for playback" : "Open Spotify for Windows";
            this.current = null;
         }
      }

      if (var4 != null && !var4.isEmpty()) {
         byte[] var5;
         try {
            var5 = Base64.getDecoder().decode(var4);
         } catch (IllegalArgumentException var13) {
            return;
         }

         NowPlaying.Track var15 = this.current;
         int var16 = Arrays.hashCode(var5);
         if (var15 != null && (var16 != this.coverHash || this.art == null || !this.art.key().equals(var15.key()))) {
            NowPlaying.Art var17 = decodeArt(var15.key(), var5);
            synchronized (this) {
               if (var1 == this.generation && var17 != null && this.current != null && this.current.key().equals(var17.key())) {
                  this.art = var17;
                  this.coverHash = var16;
               }
            }
         }
      }
   }

   record Art(String key, int size, byte[] rgba, int accent, int hash) {
   }

   record Track(String title, String artist, long pos, long duration, boolean playing, long at) {
      String key() {
         return this.artist + "\n" + this.title;
      }

      long time() {
         long var1 = this.pos + (this.playing ? (System.nanoTime() - this.at) / 1000000L : 0L);
         return Math.max(0L, this.duration > 0L ? Math.min(this.duration, var1) : var1);
      }
   }

   record Words(String key, NavigableMap<Long, String> lines) {
   }
}
