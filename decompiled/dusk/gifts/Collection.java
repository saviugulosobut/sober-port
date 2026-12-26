package dusk.gifts;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Random;

public final class Collection {
   public static final String[] NAMES = new String[]{"Polar Silk", "Rose Circuit", "Honeycomb", "Purple Nova", "Mint Current", "Solar Flare"};
   public static final int[] COLORS = new int[]{-8790017, -28743, -9855, -3562497, -9306156, -28317};
   public int owned;
   public int active = -1;
   public int last = -1;
   private final Path file;
   private final int limit;

   public Collection(Path path) {
      this.file = path;
      this.limit = path.getFileName().toString().equals("sober-packs.properties") ? 1048575 : 63;
      if (Files.isRegularFile(this.file)) {
         try (InputStream in = Files.newInputStream(this.file)) {
            Properties p = new Properties();
            p.load(in);
            this.owned = Integer.parseInt(p.getProperty("owned")) & this.limit;
            int a = Integer.parseInt(p.getProperty("active"));
            if (this.has(a)) {
               this.active = a;
            }

            int l = Integer.parseInt(p.getProperty("last"));
            if (this.has(l)) {
               this.last = l;
            }
         } catch (Exception var8) {
            System.err.println("Sober gifts: " + var8);
         }
      }
   }

   public boolean has(int i) {
      return i >= 0 && i < 20 && (this.owned & 1 << i) != 0;
   }

   public int open() {
      int choices = this.owned == this.limit ? this.limit : this.limit ^ this.owned;
      int n = new Random().nextInt(Integer.bitCount(choices));

      while (n-- > 0) {
         choices &= choices - 1;
      }

      this.last = Integer.numberOfTrailingZeros(choices);
      this.owned = this.owned | 1 << this.last;
      this.save();
      return this.last;
   }

   public void equip(int i) {
      if (i == -1 || this.has(i)) {
         this.active = i;
         this.save();
      }
   }

   public void save() {
      Properties p = new Properties();
      p.setProperty("owned", this.owned + "");
      p.setProperty("active", this.active + "");
      p.setProperty("last", this.last + "");

      try (OutputStream out = Files.newOutputStream(this.file)) {
         p.store(out, "Sober glints");
      } catch (Exception var7) {
         System.err.println("Sober gifts: " + var7);
      }
   }
}
