package dev.sober.module;

public enum Category {
   BASE_FINDING("Base Finding"),
   DONUT("Donut"),
   COMBAT("Combat"),
   VISUALS("Visuals"),
   MOVEMENT("AC OFF"),
   CLIENT("Client"),
   CONFIG("Config"),
   EMODES("Emotes"),
   PLAYER("Player"),
   PACKS("Packs");
   public final String title;
   // $VF: synthetic field
   private static final Category[] $VALUES = $values();

   private Category(String nullxx) {
      this.title = nullxx;
   }
}
