package dev.sober.module;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class Exclusions {
   static final Set<String> names = Set.of(
      "UnshadedBlocks RealisticWater RenderDistanceToggle McLaren MainMenu ActivityInspector AmethystBypass BedrockVoidESP BlockEntityESP SkeletonESP SuspiciousESP JetSki AntiTrap"
         .split(" ")
   );
   static final Map<Class<?>, Module> retired = new HashMap<>();

   static boolean blocked(Module var0) {
      String var1 = var0.getClass().getName();
      return var1.startsWith("dev.sober.modules.") && names.contains(var1.substring("dev.sober.modules.".length()));
   }

   static boolean add(List<Module> var0, Module var1) {
      if (!blocked(var1)) {
         return var0.add(var1);
      } else {
         retired.put(var1.getClass(), var1);
         return false;
      }
   }

   static Module lookup(Class<?> var0) {
      return retired.get(var0);
   }

   static boolean allow(boolean var0, Module var1) {
      return var0 && !blocked(var1);
   }
}
