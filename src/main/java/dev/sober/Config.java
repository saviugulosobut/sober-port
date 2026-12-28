package dev.sober;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
   private static final Gson GSON = null;
   private static final Map<String, String> LEGACY = null;
   private static final int BACKUPS = 5;
   private final Path file = FabricLoader.getInstance().getConfigDir().resolve("soberclient.json");
   private final Path backups = FabricLoader.getInstance().getConfigDir().resolve("sober").resolve("backups");
   private final ModuleManager modules;
   private final Map<String, JsonObject> unread = new HashMap<>();
   private boolean readable = true;

   public Config(ModuleManager var1) {
      this.modules = var1;
   }

   public void load() {
   }

   public boolean loadedCleanly(Module var1) {
      return false;
   }

   private void backup() {
   }

   public JsonObject toJson() {
      return null;
   }

   public void apply(JsonObject var1, Predicate<Module> var2, Predicate<Module> var3) {
   }

   public void resetTo(JsonObject var1) {
   }

   public void save() {
   }
}
