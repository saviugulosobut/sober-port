package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class StringSetting extends Setting<String> {
   private final boolean hidden;

   public StringSetting(String var1, String var2, String var3) {
      this(var1, var2, var3, false);
   }

   public StringSetting(String var1, String var2, String var3, boolean var4) {
      super(var1, var2, var3);
      this.hidden = var4;
   }

   public boolean isHidden() {
      return this.hidden;
   }

   @Override
   public String display() {
      return this.hidden && !this.value.isEmpty() ? "*".repeat(Math.min(12, this.value.length())) : this.value;
   }

   @Override
   public JsonElement save() {
      return new JsonPrimitive(this.value);
   }

   @Override
   public void load(JsonElement var1) {
      if (var1.isJsonPrimitive()) {
         this.value = var1.getAsString();
      }
   }
}
