package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.InputUtil.Type;

public class KeySetting extends Setting<Integer> {
   private final Supplier<KeyBinding> fallback;

   public KeySetting(String var1, String var2, Supplier<KeyBinding> var3) {
      super(var1, var2, -1);
      this.fallback = var3;
   }

   public KeySetting(String var1, String var2, int var3) {
      super(var1, var2, var3);
      this.fallback = null;
   }

   public boolean isPressed() {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (var1.currentScreen != null) {
         return false;
      } else if (this.value >= 0) {
         return InputUtil.isKeyPressed(var1.getWindow().getHandle(), this.value);
      } else {
         KeyBinding var2 = this.fallback == null ? null : this.fallback.get();
         return var2 != null && var2.isPressed();
      }
   }

   public void bind(int var1) {
      this.set(var1 < 0 ? -1 : var1);
   }

   @Override
   public String display() {
      if (this.value >= 0) {
         return Type.KEYSYM.createFromCode(this.value).getLocalizedText().getString();
      } else {
         KeyBinding var1 = this.fallback == null ? null : this.fallback.get();
         return var1 == null ? "None" : "Game (" + var1.getBoundKeyLocalizedText().getString() + ")";
      }
   }

   @Override
   public JsonElement save() {
      return new JsonPrimitive(this.value);
   }

   @Override
   public void load(JsonElement var1) {
      if (var1.isJsonPrimitive()) {
         this.value = var1.getAsInt() < 0 ? -1 : var1.getAsInt();
      }
   }
}
