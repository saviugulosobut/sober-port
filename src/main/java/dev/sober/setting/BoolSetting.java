package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class BoolSetting extends Setting<Boolean> {
   public BoolSetting(String var1, String var2, boolean var3) {
      super(var1, var2, var3);
   }

   public void toggle() {
      this.set(!this.value);
   }

   @Override
   public String display() {
      return this.value ? "On" : "Off";
   }

   @Override
   public JsonElement save() {
      return new JsonPrimitive(this.value);
   }

   @Override
   public void load(JsonElement var1) {
      if (var1.isJsonPrimitive()) {
         this.value = var1.getAsBoolean();
      }
   }
}
