package dev.sober.render;

import java.util.List;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;

public final class SpearModels {
   private static final List<String> MATERIALS = List.of("wooden", "stone", "copper", "iron", "golden", "diamond", "netherite");

   private SpearModels() {
   }

   private static Identifier id(String material) {
      return Identifier.of("soberclient", "item/" + material + "_spear");
   }

   public static void register() {
      ModelLoadingPlugin.register(context -> MATERIALS.forEach(m -> context.addModels(id(m))));
   }

   /** Modelo de lanca para a espada disfarcada, ou null para os outros itens. */
   public static BakedModel find(ItemStack stack) {
      if (!stack.isIn(ItemTags.SWORDS)) {
         return null;
      }

      String name = stack.getName().getString();
      if (!name.startsWith("1.21") || !name.endsWith(" Spear")) {
         return null;
      }

      for (String m : MATERIALS) {
         if (name.toLowerCase(java.util.Locale.ROOT).contains(" " + m + " ")) {
            return MinecraftClient.getInstance().getBakedModelManager().getModel(id(m));
         }
      }

      return null;
   }
}
