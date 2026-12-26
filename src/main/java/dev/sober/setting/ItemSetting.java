package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.function.Predicate;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public class ItemSetting extends Setting<Item> {
   private final Predicate<Item> filter;

   public ItemSetting(String var1, String var2, Item var3) {
      this(var1, var2, var3, var0 -> true);
   }

   public ItemSetting(String var1, String var2, Item var3, Predicate<Item> var4) {
      super(var1, var2, var3);
      this.filter = var4;
   }

   public boolean accepts(Item var1) {
      return this.filter.test(var1);
   }

   public boolean setFromId(String var1) {
      String var2 = var1.trim().toLowerCase().replace(' ', '_');
      if (var2.isEmpty()) {
         return false;
      } else {
         Identifier var3 = Identifier.tryParse(var2.contains(":") ? var2 : "minecraft:" + var2);
         if (var3 != null && Registries.ITEM.containsId(var3)) {
            Item var4 = (Item)Registries.ITEM.method_63535(var3);
            if (var4 == Items.AIR && !var2.endsWith("air")) {
               return false;
            } else if (!this.filter.test(var4)) {
               return false;
            } else {
               this.set(var4);
               return true;
            }
         } else {
            return false;
         }
      }
   }

   protected Item validate(Item var1) {
      return this.filter.test(var1) ? var1 : null;
   }

   public String id() {
      return Registries.ITEM.getId(this.value).getPath();
   }

   @Override
   public String display() {
      return this.value.method_63680().getString();
   }

   @Override
   public JsonElement save() {
      return new JsonPrimitive(Registries.ITEM.getId(this.value).toString());
   }

   @Override
   public void load(JsonElement var1) {
      if (var1.isJsonPrimitive()) {
         Identifier var2 = Identifier.tryParse(var1.getAsString());
         if (var2 != null && Registries.ITEM.containsId(var2)) {
            Item var3 = (Item)Registries.ITEM.method_63535(var2);
            if (this.filter.test(var3)) {
               this.value = var3;
            }
         }
      }
   }
}
