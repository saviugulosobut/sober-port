package dev.sober.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public class BlockListSetting extends Setting<Set<Block>> {
   private final Map<Block, Integer> colors = new ConcurrentHashMap<>();

   public BlockListSetting(String var1, String var2, Block... var3) {
      super(var1, var2, Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(var3))));
   }

   public boolean contains(Block var1) {
      return this.value.contains(var1);
   }

   public void toggle(Block var1) {
      LinkedHashSet var2 = new LinkedHashSet<>(this.value);
      if (!var2.remove(var1)) {
         var2.add(var1);
      }

      this.set(Collections.unmodifiableSet(var2));
   }

   public void clear() {
      this.set(Collections.unmodifiableSet(new LinkedHashSet<>()));
   }

   public Integer color(Block var1) {
      return this.colors.get(var1);
   }

   public void setColor(Block var1, Integer var2) {
      if (var2 == null) {
         this.colors.remove(var1);
      } else {
         this.colors.put(var1, var2 & 16777215);
      }
   }

   @Override
   public String display() {
      return this.value.size() == 1 ? "1 block" : this.value.size() + " blocks";
   }

   @Override
   public JsonElement save() {
      JsonObject var1 = new JsonObject();
      JsonArray var2 = new JsonArray();

      for (Block var4 : this.value) {
         var2.add(Registries.BLOCK.getId(var4).toString());
      }

      var1.add("blocks", var2);
      JsonObject var6 = new JsonObject();

      for (Entry var5 : this.colors.entrySet()) {
         var6.addProperty(Registries.BLOCK.getId((Block)var5.getKey()).toString(), String.format("%06X", var5.getValue()));
      }

      var1.add("colors", var6);
      return var1;
   }

   @Override
   public void load(JsonElement var1) {
      JsonArray var2 = null;
      this.colors.clear();
      if (var1.isJsonArray()) {
         var2 = var1.getAsJsonArray();
      } else if (var1.isJsonObject()) {
         JsonObject var3 = var1.getAsJsonObject();
         if (var3.has("blocks") && var3.get("blocks").isJsonArray()) {
            var2 = var3.getAsJsonArray("blocks");
         }

         if (var3.has("colors") && var3.get("colors").isJsonObject()) {
            for (Entry var5 : var3.getAsJsonObject("colors").entrySet()) {
               Identifier var6 = Identifier.tryParse((String)var5.getKey());
               if (var6 != null && Registries.BLOCK.containsId(var6)) {
                  try {
                     this.colors.put((Block)Registries.BLOCK.method_63535(var6), Integer.parseInt(((JsonElement)var5.getValue()).getAsString(), 16) & 16777215);
                  } catch (NumberFormatException var8) {
                  }
               }
            }
         }
      }

      if (var2 != null) {
         LinkedHashSet var9 = new LinkedHashSet();

         for (JsonElement var11 : var2) {
            Identifier var12 = Identifier.tryParse(var11.getAsString());
            if (var12 != null && Registries.BLOCK.containsId(var12)) {
               var9.add((Block)Registries.BLOCK.method_63535(var12));
            }
         }

         this.value = Collections.unmodifiableSet(var9);
      }
   }
}
