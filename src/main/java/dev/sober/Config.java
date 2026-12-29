package dev.sober;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.sober.module.BusModule;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.setting.Setting;
import dusk.bridge.Addons;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

public final class Config {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final Path file = FabricLoader.getInstance().getConfigDir().resolve("soberclient.json");
   private final ModuleManager modules;
   /** Modulos a ligar quando o jogador entrar num mundo. */
   private final Set<Module> pending = new HashSet<>();
   private JsonObject stored = new JsonObject();
   private boolean loaded;
   private boolean readable = true;

   public Config(ModuleManager modules) {
      this.modules = modules;
   }

   public void load() {
      if (Files.exists(this.file)) {
         try {
            this.stored = JsonParser.parseString(Files.readString(this.file)).getAsJsonObject();
            this.apply(this.stored, m -> true, m -> true);
         } catch (IOException | RuntimeException e) {
            // Arquivo ruim: nao sobrescrever
            this.readable = false;
            SoberClient.LOG.error("Sober: nao consegui ler {}", this.file, e);
         }
      }

      this.loaded = true;
   }

   public void tick(MinecraftClient mc) {
      if (mc.player != null && mc.world != null && !this.pending.isEmpty()) {
         for (Module m : Set.copyOf(this.pending)) {
            this.pending.remove(m);
            enable(m, true);
         }
      }
   }

   private static void enable(Module m, boolean on) {
      try {
         m.setEnabled(on);
      } catch (RuntimeException e) {
         SoberClient.LOG.error("Sober: falha ao alternar {}", m.name, e);
      }
   }

   private static boolean persists(Module m) {
      // Modulos que mexem com dinheiro nunca ligam sozinhos
      return Addons.share(m) && !(m instanceof BusModule bus && (!bus.persistEnabled() || bus.isAction()));
   }

   private static String key(Setting<?> s) {
      return s.getGroup() + "/" + s.name;
   }

   public JsonObject toJson() {
      JsonObject out = this.stored.deepCopy();

      for (Module m : this.modules.all()) {
         JsonObject o = new JsonObject();
         o.addProperty("enabled", persists(m) && (m.isActive() || this.pending.contains(m)));
         o.addProperty("key", m.getKey());
         JsonObject settings = new JsonObject();

         for (Setting<?> s : m.getSettings()) {
            try {
               JsonElement v = s.save();
               if (v != null) {
                  settings.add(key(s), v);
               }
            } catch (RuntimeException e) {
               SoberClient.LOG.error("Sober: falha ao salvar {} {}", m.name, s.name, e);
            }
         }

         o.add("settings", settings);
         out.add(m.name, o);
      }

      return out;
   }

   public void apply(JsonObject json, Predicate<Module> include, Predicate<Module> mayEnable) {
      MinecraftClient mc = MinecraftClient.getInstance();

      for (Module m : this.modules.all()) {
         if (!json.has(m.name) || !include.test(m)) {
            continue;
         }

         try {
            JsonObject o = json.getAsJsonObject(m.name);
            if (o.has("key")) {
               m.setKey(o.get("key").getAsInt());
            }

            if (o.has("settings")) {
               JsonObject settings = o.getAsJsonObject("settings");

               for (Setting<?> s : m.getSettings()) {
                  if (settings.has(key(s))) {
                     try {
                        s.apply(settings.get(key(s)));
                     } catch (RuntimeException e) {
                        SoberClient.LOG.warn("Sober: opcao ignorada {} {}", m.name, s.name, e);
                     }
                  }
               }
            }

            if (o.has("enabled") && persists(m) && mayEnable.test(m)) {
               boolean on = o.get("enabled").getAsBoolean();
               this.pending.remove(m);
               if (!on) {
                  if (m.isActive()) {
                     enable(m, false);
                  }
               } else if (mc.player == null) {
                  this.pending.add(m);
               } else {
                  enable(m, true);
               }
            }
         } catch (RuntimeException e) {
            SoberClient.LOG.warn("Sober: entrada ignorada {}", m.name, e);
         }
      }
   }

   public void resetTo(JsonObject defaults) {
      this.pending.clear();
      this.stored = new JsonObject();
      this.apply(defaults, m -> true, m -> true);
   }

   public void save() {
      if (this.loaded && this.readable) {
         try {
            Path tmp = this.file.resolveSibling("soberclient.json.tmp");
            Files.writeString(tmp, GSON.toJson(this.toJson()));
            Files.move(tmp, this.file, StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException | RuntimeException e) {
            SoberClient.LOG.error("Sober: nao consegui salvar", e);
         }
      }
   }
}
