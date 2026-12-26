package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class IntSetting extends Setting<Integer> {
   public final int min;
   public final int max;

   public IntSetting(String var1, String var2, int var3, int var4, int var5) {
      super(var1, var2, var3);
      this.min = var4;
      this.max = var5;
   }

   protected Integer validate(Integer var1) {
      return Math.max(this.min, Math.min(this.max, var1));
   }

   @Override
   public String display() {
      return Integer.toString(this.value);
   }

   @Override
   public JsonElement save() {
      return new JsonPrimitive(this.value);
   }

   @Override
   public void load(JsonElement var1) {
      if (var1.isJsonPrimitive()) {
         this.value = this.validate(var1.getAsInt());
      }
   }
}
