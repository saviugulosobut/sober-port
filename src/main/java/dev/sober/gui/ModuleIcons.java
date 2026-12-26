package dev.sober.gui;

import dev.sober.module.Module;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

final class ModuleIcons {
   private static final Map<String, Identifier> CACHE = new HashMap<>();
   private static final Identifier NONE = Identifier.of("sober", "none");

   private ModuleIcons() {
   }

   static Identifier of(Module var0) {
      Identifier var1 = CACHE.computeIfAbsent(var0.name, var0x -> {
         String var1x = var0x.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
         Identifier var2 = Identifier.of("sober", "textures/modicons/" + var1x + ".png");

         try {
            return MinecraftClient.getInstance().getResourceManager().getResource(var2).isPresent() ? var2 : NONE;
         } catch (Exception var4) {
            return NONE;
         }
      });
      return var1 == NONE ? null : var1;
   }
}
