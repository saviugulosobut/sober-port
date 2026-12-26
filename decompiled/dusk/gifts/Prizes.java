package dusk.gifts;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;

public final class Prizes {
   public static final Collection items = new Collection(FabricLoader.getInstance().getConfigDir().resolve("sober-gifts.properties"));

   public static Identifier tex(int i) {
      return Identifier.of("sobercord", "textures/gifts/" + i + ".png");
   }

   public static Identifier apply(Identifier previous, Identifier input) {
      int pack = PackLoot.reel.book.active;
      if ((items.active >= 0 || pack >= 0) && input != null && input.getNamespace().equals("minecraft")) {
         String s = input.getPath();
         return !s.equals("textures/misc/enchanted_glint_item.png") && !s.equals("textures/misc/enchanted_glint_armor.png")
            ? previous
            : (pack >= 0 ? PackLoot.tex(pack) : tex(items.active));
      } else {
         return previous;
      }
   }
}
