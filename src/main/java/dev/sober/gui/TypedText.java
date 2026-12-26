package dev.sober.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;

final class TypedText {
   private static final float IN = 0.16F;
   private static final float OUT = 0.14F;
   private static final float RISE = 3.0F;
   private final List<TypedText.Glyph> glyphs = new ArrayList<>();
   private final List<TypedText.Ghost> ghosts = new ArrayList<>();
   private String value = "";
   private float caretX = Float.NaN;
   private float placeholder = 1.0F;
   private long lastFrame = System.nanoTime();
   private long typedAt;

   void sync(String var1, TypedText.Measure var2) {
      if (!var1.equals(this.value)) {
         int var3 = 0;

         while (var3 < this.value.length() && var3 < var1.length() && this.value.charAt(var3) == var1.charAt(var3)) {
            var3++;
         }

         int var4 = 0;

         while (
            var4 < this.value.length() - var3
               && var4 < var1.length() - var3
               && this.value.charAt(this.value.length() - 1 - var4) == var1.charAt(var1.length() - 1 - var4)
         ) {
            var4++;
         }

         long var5 = System.nanoTime();

         for (int var7 = var3; var7 < this.value.length() - var4; var7++) {
            this.ghosts.add(new TypedText.Ghost(String.valueOf(this.value.charAt(var7)), var2.width(this.value.substring(0, var7)), var5));
         }

         ArrayList var9 = new ArrayList<>(this.glyphs.subList(0, var3));

         for (int var8 = var3; var8 < var1.length() - var4; var8++) {
            var9.add(new TypedText.Glyph(String.valueOf(var1.charAt(var8)), var5));
         }

         var9.addAll(this.glyphs.subList(this.value.length() - var4, this.value.length()));
         this.glyphs.clear();
         this.glyphs.addAll(var9);
         this.value = var1;
         this.typedAt = var5;
      }
   }

   private static int fade(int var0, float var1) {
      return MenuKit.alpha(var0, Math.max(0.0F, Math.min(1.0F, var1)));
   }

   private static float out(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return 1.0F - (1.0F - var0) * (1.0F - var0) * (1.0F - var0);
   }

   void draw(
      DrawContext var1,
      float var2,
      float var3,
      float var4,
      float var5,
      boolean var6,
      String var7,
      int var8,
      int var9,
      int var10,
      float var11,
      TypedText.Measure var12,
      TypedText.Draw var13
   ) {
      long var14 = System.nanoTime();
      float var16 = Math.min(0.06F, (float)(var14 - this.lastFrame) / 1.0E9F);
      this.lastFrame = var14;
      float var17 = var12.width(this.value);
      float var18 = Math.max(0.0F, var17 - var4);
      this.placeholder = MenuKit.approach(this.placeholder, this.value.isEmpty() ? 1.0F : 0.0F, 18.0F, var16);
      if (this.placeholder > 0.01F && var7 != null && !var7.isEmpty()) {
         var13.text(var1, var7, var2 + (1.0F - this.placeholder) * 6.0F, var3, fade(var9, this.placeholder));
      }

      for (int var19 = 0; var19 < this.glyphs.size(); var19++) {
         TypedText.Glyph var20 = this.glyphs.get(var19);
         float var21 = var12.width(this.value.substring(0, var19)) - var18;
         if (!(var21 < -0.5F)) {
            float var22 = out((float)(var14 - var20.born()) / 1.0E9F / 0.16F);
            var13.text(var1, var20.value(), var2 + var21, var3 + (1.0F - var22) * 3.0F, fade(var8, var22));
         }
      }

      for (int var23 = this.ghosts.size() - 1; var23 >= 0; var23--) {
         TypedText.Ghost var25 = this.ghosts.get(var23);
         float var27 = (float)(var14 - var25.died()) / 1.0E9F / 0.14F;
         if (var27 >= 1.0F) {
            this.ghosts.remove(var23);
         } else {
            float var29 = var25.x() - var18;
            if (!(var29 < -0.5F)) {
               var13.text(var1, var25.value(), var2 + var29, var3 + var27 * 2.0F, fade(var8, 1.0F - out(var27)));
            }
         }
      }

      float var24 = var2 + var17 - var18;
      this.caretX = Float.isNaN(this.caretX) ? var24 : this.caretX + (var24 - this.caretX) * (1.0F - (float)Math.exp(-var16 * 30.0F));
      if (var6) {
         float var26 = (float)(var14 - this.typedAt) / 1.0E9F;
         float var28 = var26 < 0.5F ? 1.0F : 0.5F + 0.5F * (float)Math.cos((var26 - 0.5F) * Math.PI / 0.55F);
         int var30 = Math.round(this.caretX + 0.5F);
         var1.fill(var30, Math.round(var3 - 1.0F), var30 + 1, Math.round(var3 + var5), MenuKit.alpha(fade(var10, var28), var11));
      }
   }

   static final class Arrivals {
      private final Map<Object, Long> since = new HashMap<>();
      private Set<Object> seen = new HashSet<>();
      private int fresh;

      void begin() {
         this.seen = new HashSet<>();
         this.fresh = 0;
      }

      float alpha(Object var1) {
         this.seen.add(var1);
         long var2 = System.nanoTime();
         Long var4 = this.since.get(var1);
         if (var4 == null) {
            var4 = var2 + this.fresh++ * 25000000L;
            this.since.put(var1, var4);
         }

         return MenuKit.quint(Math.max(0.0F, (float)(var2 - var4) / 1.0E9F / 0.28F));
      }

      void end() {
         this.since.keySet().retainAll(this.seen);
      }

      void reset() {
         this.since.clear();
      }
   }

   interface Draw {
      void text(DrawContext var1, String var2, float var3, float var4, int var5);
   }

   private record Ghost(String value, float x, long died) {
   }

   private record Glyph(String value, long born) {
   }

   interface Measure {
      float width(String var1);
   }
}
