package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class EnumSetting<E extends Enum<E>> extends Setting<E> {
   private final E[] values;

   public EnumSetting(String var1, String var2, E var3) {
      super(var1, var2, (E)var3);
      this.values = (E[])var3.getDeclaringClass().getEnumConstants();
   }

   public void cycle(boolean var1) {
      int var2 = this.value.ordinal() + (var1 ? 1 : -1);
      if (var2 < 0) {
         var2 = this.values.length - 1;
      }

      if (var2 >= this.values.length) {
         var2 = 0;
      }

      this.set(this.values[var2]);
   }

   @Override
   public String display() {
      return this.value.toString();
   }

   @Override
   public JsonElement save() {
      return new JsonPrimitive(this.value.name());
   }

   @Override
   public void load(JsonElement var1) {
      if (var1.isJsonPrimitive()) {
         String var2 = var1.getAsString();

         for (Enum var6 : this.values) {
            if (var6.name().equals(var2)) {
               this.value = (E)var6;
            }
         }
      }
   }
}
