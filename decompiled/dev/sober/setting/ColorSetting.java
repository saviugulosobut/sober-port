package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.sober.render.Color;

public class ColorSetting extends Setting<Color> {
   private float hue = -1.0F;
   private float saturation;

   public ColorSetting(String var1, String var2, Color var3) {
      super(var1, var2, var3);
   }

   public void setChannel(int var1, int var2) {
      Color var3 = this.value;
      int var4 = Math.max(0, Math.min(255, var2));

      this.set(switch (var1) {
         case 0 -> new Color(var4, var3.g(), var3.b(), var3.a());
         case 1 -> new Color(var3.r(), var4, var3.b(), var3.a());
         case 2 -> new Color(var3.r(), var3.g(), var4, var3.a());
         default -> new Color(var3.r(), var3.g(), var3.b(), var4);
      });
   }

   public float[] hsv() {
      float[] var1 = this.value.toHsv();
      if (this.hue < 0.0F) {
         this.hue = var1[0];
         this.saturation = var1[1];
      }

      if (var1[2] > 0.001F && var1[1] > 0.001F) {
         this.hue = var1[0];
         this.saturation = var1[1];
      } else if (var1[2] > 0.001F) {
         this.saturation = var1[1];
      }

      return new float[]{this.hue, this.saturation, var1[2]};
   }

   public void setHsv(float var1, float var2, float var3) {
      this.hue = var1;
      this.saturation = var2;
      this.set(Color.fromHsv(var1, var2, var3, this.value.a()));
   }

   public void setAlpha(int var1) {
      this.set(this.value.withAlpha(var1));
   }

   public boolean setHex(String var1) {
      String var2 = var1.trim();
      if (var2.startsWith("#")) {
         var2 = var2.substring(1);
      } else if (var2.regionMatches(true, 0, "0x", 0, 2)) {
         var2 = var2.substring(2);
      }

      if (!var2.matches("[0-9a-fA-F]{3}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8}")) {
         return false;
      } else {
         if (var2.length() == 3) {
            var2 = "" + var2.charAt(0) + var2.charAt(0) + var2.charAt(1) + var2.charAt(1) + var2.charAt(2) + var2.charAt(2);
         }

         int var3 = Integer.parseInt(var2.substring(0, 6), 16);
         int var4 = var2.length() == 8 ? Integer.parseInt(var2.substring(6), 16) : this.value.a();
         this.hue = -1.0F;
         this.set(new Color(var3 >> 16 & 0xFF, var3 >> 8 & 0xFF, var3 & 0xFF, var4));
         return true;
      }
   }

   public int channel(int var1) {
      return switch (var1) {
         case 0 -> this.value.r();
         case 1 -> this.value.g();
         case 2 -> this.value.b();
         default -> this.value.a();
      };
   }

   @Override
   public String display() {
      return String.format("#%02X%02X%02X", this.value.r(), this.value.g(), this.value.b());
   }

   @Override
   public JsonElement save() {
      return new JsonPrimitive(this.value.packed());
   }

   @Override
   public void load(JsonElement var1) {
      if (var1.isJsonPrimitive()) {
         this.value = Color.fromPacked(var1.getAsInt());
      }
   }
}
