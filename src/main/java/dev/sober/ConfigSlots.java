package dev.sober;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dusk.bridge.Addons;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import net.fabricmc.loader.api.FabricLoader;

/** 5 configuracoes salvas, com codigo SC- para compartilhar. */
public final class ConfigSlots {
   public static final int COUNT = 5;
   public static final String FORMAT = "soberclient-config";
   public static final String PREFIX = "SC-";
   private static final int LIMIT = 1 << 20;
   private static JsonObject data;

   private ConfigSlots() {
   }

   private static Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("sober").resolve("slots.json");
   }

   private static JsonObject data() {
      if (data == null) {
         try {
            data = Files.exists(file()) ? JsonParser.parseString(Files.readString(file())).getAsJsonObject() : new JsonObject();
         } catch (IOException | RuntimeException e) {
            SoberClient.LOG.error("Sober: slots ilegiveis", e);
            data = new JsonObject();
         }
      }

      return data;
   }

   public static void reset() {
      data = null;
   }

   private static void write() {
      try {
         Files.createDirectories(file().getParent());
         Files.writeString(file(), data().toString());
      } catch (IOException e) {
         SoberClient.LOG.error("Sober: nao salvei os slots", e);
      }
   }

   private static JsonObject slot(int i) {
      return data().has("" + i) ? data().getAsJsonObject("" + i) : null;
   }

   public static boolean empty(int i) {
      return slot(i) == null;
   }

   public static String name(int i) {
      return empty(i) ? "Config " + (i + 1) : slot(i).get("name").getAsString();
   }

   public static int active() {
      return data().has("active") ? data().get("active").getAsInt() : -1;
   }

   public static long savedAt(int i) {
      return empty(i) ? 0L : slot(i).get("savedAt").getAsLong();
   }

   public static int firstEmpty() {
      for (int i = 0; i < COUNT; i++) {
         if (empty(i)) {
            return i;
         }
      }

      return -1;
   }

   public static int enabledCount(int i) {
      int n = 0;
      if (!empty(i)) {
         for (var e : slot(i).getAsJsonObject("modules").entrySet()) {
            if (e.getValue().isJsonObject() && e.getValue().getAsJsonObject().has("enabled")
                  && e.getValue().getAsJsonObject().get("enabled").getAsBoolean()) {
               n++;
            }
         }
      }

      return n;
   }

   /** Tira modulos de dinheiro e chaves secretas. */
   private static JsonObject clean(JsonObject modules) {
      JsonObject out = modules.deepCopy();

      for (var m : SoberClient.MODULES.all()) {
         if (!Addons.share(m)) {
            out.remove(m.name);
         }
      }

      for (var e : out.entrySet()) {
         if (e.getValue().isJsonObject() && e.getValue().getAsJsonObject().has("settings")) {
            e.getValue().getAsJsonObject().getAsJsonObject("settings").keySet().removeIf(k -> {
               String s = k.toLowerCase(Locale.ROOT);
               return s.contains("api key") || s.contains("webhook") || s.contains("token") || s.contains("password");
            });
         }
      }

      return out;
   }

   private static void store(int i, String name, JsonObject modules) {
      JsonObject o = new JsonObject();
      o.addProperty("name", name.length() > 32 ? name.substring(0, 32) : name);
      o.addProperty("savedAt", System.currentTimeMillis());
      o.add("modules", modules);
      data().add("" + i, o);
   }

   public static void save(int i) {
      if (i >= 0 && i < COUNT) {
         store(i, name(i), clean(SoberClient.CONFIG.toJson()));
         data().addProperty("active", i);
         write();
      }
   }

   public static boolean activate(int i) {
      if (empty(i)) {
         return false;
      }

      SoberClient.CONFIG.apply(clean(slot(i).getAsJsonObject("modules")), Addons::share, Addons::share);
      data().addProperty("active", i);
      write();
      SoberClient.CONFIG.save();
      return true;
   }

   public static void delete(int i) {
      data().remove("" + i);
      if (active() == i) {
         data().remove("active");
      }

      write();
   }

   public static void rename(int i, String name) {
      if (!empty(i) && name != null && !name.isBlank()) {
         slot(i).addProperty("name", name.strip());
         write();
      }
   }

   public static String export(int i) {
      if (empty(i)) {
         return "";
      }

      JsonObject o = new JsonObject();
      o.addProperty("format", FORMAT);
      o.addProperty("name", name(i));
      o.add("modules", clean(slot(i).getAsJsonObject("modules")));
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();

      try (DeflaterOutputStream z = new DeflaterOutputStream(bytes)) {
         z.write(o.toString().getBytes(StandardCharsets.UTF_8));
      } catch (IOException e) {
         return "";
      }

      return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray());
   }

   /** Guarda o codigo no slot sem ligar nada; falso se o codigo for invalido. */
   public static boolean importJson(int i, String code) {
      if (i < 0 || i >= COUNT || code == null || !code.strip().startsWith(PREFIX)) {
         return false;
      }

      try (InputStream z = new InflaterInputStream(new java.io.ByteArrayInputStream(
            Base64.getUrlDecoder().decode(code.strip().substring(PREFIX.length()))))) {
         byte[] raw = z.readNBytes(LIMIT);
         JsonObject o = JsonParser.parseString(new String(raw, StandardCharsets.UTF_8)).getAsJsonObject();
         if (!FORMAT.equals(o.get("format").getAsString())) {
            return false;
         }

         store(i, o.get("name").getAsString(), clean(o.getAsJsonObject("modules")));
         write();
         return true;
      } catch (IOException | RuntimeException e) {
         return false;
      }
   }
}
