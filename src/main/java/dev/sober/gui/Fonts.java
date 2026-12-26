package dev.sober.gui;

import net.minecraft.class_11719.class_11721;
import net.minecraft.util.Identifier;

public final class Fonts {
   public static final class_11721 VANILLA = new class_11721(Identifier.of("sober", "vanilla"));
   public static final class_11721 UNIFONT = new class_11721(Identifier.ofVanilla("uniform"));

   private Fonts() {
   }

   public static enum Family {
      Geist("Geist", 0.98F, "geist", "medium", "medium", "semibold", "semibold"),
      Ubuntu("Ubuntu", 1.0F, "ubuntu", "regular", "medium", "bold", "bold"),
      Xuong("Xuong", 1.0F, "xuong", "regular", "regular", "regular", "regular"),
      Inter("Inter", 0.96F, "inter", "regular", "regular", "bold", "bold"),
      Roboto("Roboto", 0.985F, "roboto", "regular", "medium", "bold", "black"),
      Montserrat("Montserrat", 0.98F, "montserrat", "regular", "medium", "bold", "black"),
      SourceSans("Source Sans", 1.06F, "sourcesans", "regular", "semibold", "bold", "bold"),
      Nunito("Nunito", 1.015F, "nunito", "regular", "regular", "regular", "regular"),
      Isometra("Isometra", 0.87F, "isometra", "regular", "regular", "regular", "regular"),
      RobotoMono("Roboto Mono", 0.985F, "robotomono", "regular", "medium", "bold", "bold"),
      Consolas("Consolas", 1.075F, "consolas", "regular", "regular", "bold", "bold"),
      EduQLDHand("Edu QLD Hand", 1.02F, "eduqldhand", "regular", "regular", "bold", "bold"),
      BlackOpsOne("Black Ops One", 1.03F, "blackopsone", "regular", "regular", "regular", "regular"),
      Caveat("Caveat", 1.25F, "caveat", "regular", "regular", "bold", "bold"),
      Minecraft("Minecraft", 1.0F, null),
      Unifont("Unifont", 1.0F, null);

      private final String title;
      private final float scale;
      private final String key;
      private final String[] files;
      private final class_11721[] weights = new class_11721[Fonts.Weight.values().length];
      private final class_11721[] large = new class_11721[Fonts.Weight.values().length];

      private Family(String var3, float var4, String var5, String... var6) {
         this.title = var3;
         this.scale = var4;
         this.key = var5;
         this.files = var6;
         if (var5 != null) {
            for (int var7 = 0; var7 < this.weights.length; var7++) {
               this.weights[var7] = new class_11721(Identifier.of("sober", var5 + "_" + var6[var7]));
               this.large[var7] = new class_11721(Identifier.of("sober", var5 + "_" + var6[var7] + "_hd"));
            }
         }
      }

      public float scale() {
         return this.scale;
      }

      public class_11721 large(Fonts.Weight var1) {
         return this.large[var1.ordinal()];
      }

      public boolean custom() {
         return this.weights[0] != null;
      }

      public boolean hasWeights() {
         return this.custom() && !this.weights[0].equals(this.weights[this.weights.length - 1]);
      }

      public class_11721 font(Fonts.Weight var1) {
         return this.weights[var1.ordinal()];
      }

      public String file(Fonts.Weight var1) {
         return this.key == null ? null : this.key + "-" + this.files[var1.ordinal()] + ".ttf";
      }

      @Override
      public String toString() {
         return this.title;
      }
   }

   public static enum Weight {
      Regular,
      Medium,
      Bold,
      Black;

      public Fonts.Weight heavier() {
         return switch (this) {
            case Regular, Medium -> Bold;
            case Bold, Black -> Black;
         };
      }
   }
}
