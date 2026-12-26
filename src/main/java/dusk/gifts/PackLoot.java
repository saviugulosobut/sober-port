package dusk.gifts;

import dev.sober.module.Category;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public final class PackLoot {
   static final Reel reel = new Reel(FabricLoader.getInstance().getConfigDir());
   static final String[] names = new String[]{
      "Pearl Arc",
      "Wild Berry",
      "Lime Spark",
      "Peach Moon",
      "Ice Curtain",
      "Iris Eclipse",
      "Ruby Lattice",
      "North Star",
      "Blue Pulse",
      "Gilt Scales",
      "Orchid",
      "Emberfall",
      "Sea Glass",
      "Solar Reef",
      "Star River",
      "Velvet Dawn",
      "Jade Storm",
      "Copper Sun",
      "Blue Orbit",
      "Pink Frost"
   };

   static int slot(int i) {
      return i < 3 ? i : (i < 13 ? i - 3 : i - 10);
   }

   public static int mode(int original) {
      return reel.sky >= 3 ? 1 : original;
   }

   public static String panorama(String name) {
      return reel.sky >= 3 ? "packsky" + slot(reel.sky) : name;
   }

   static Identifier tex(int i) {
      return Reel.foil(i)
         ? Identifier.of("sobercord", "textures/packs/foil" + slot(i) + ".png")
         : Identifier.of("dusk", "textures/world/packsky" + slot(i) + ".png");
   }

   public static int sidebarCount(int original, Category cat) {
      return cat.name().equals("PACKS") ? Integer.bitCount(reel.book.owned) : original;
   }

   public static void disabled(int type) {
      if (type == 0 && reel.book.active >= 0) {
         reel.book.equip(-1);
      }

      if (type == 1 && reel.sky >= 0) {
         reel.sky(-1);
      }
   }

   public static Category choose(Category next, Screen owner, Category old) {
      return next;
   }

   public static int count(int base, int type) {
      if (type == 0 || type == 1) {
         for (int i = 0; i < 20; i++) {
            if (reel.book.has(i) && Reel.foil(i) == (type == 0)) {
               base++;
            }
         }
      }

      return base;
   }

   public static int entry(int type, int base, int index) {
      if (index >= base && (type == 0 || type == 1)) {
         for (int i = 0; i < 20; i++) {
            if (reel.book.has(i) && Reel.foil(i) == (type == 0) && base++ == index) {
               return i;
            }
         }
      }

      return -1;
   }

   public static String label(int id) {
      return names[id];
   }

   public static boolean active(int type, int id, boolean original) {
      int current = type == 0 ? reel.book.active : (type == 1 ? reel.sky : -1);
      return current < 0 ? original : current == id;
   }

   public static boolean select(int type, int id) {
      if (id >= 0) {
         reel.equip(id);
         return true;
      } else {
         if (type == 0) {
            if (reel.book.active >= 0) {
               reel.book.equip(-1);
            }

            if (Prizes.items.active >= 0) {
               Prizes.items.equip(-1);
            }
         }

         if (type == 1 && reel.sky >= 0) {
            reel.sky(-1);
         }

         return false;
      }
   }

   private static double time() {
      return System.nanoTime() * 1.0E-9;
   }

   public static String veil() {
      return "packveil" + slot(reel.sky);
   }

   public static Matrix4f drift(Matrix4f m) {
      double t = time();
      int n = slot(reel.sky);
      return m.rotateY((float)(t * (0.022 + n * 0.004) * (n % 2 == 0 ? 1 : -1) % (Math.PI * 2))).rotateX((float)(0.055 * Math.sin(t * 0.45 + n)));
   }

   public static float shimmer() {
      return reel.sky < 0 ? 0.0F : (float)(0.61 + 0.26 * Math.sin(time() * 0.87 + reel.sky));
   }
}
