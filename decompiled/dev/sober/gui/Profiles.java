package dev.sober.gui;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

final class Profiles {
   static final String PREFIX = "SOBER-1-";
   final Path file;
   final String[] labels = new String[]{"", "", "", "", ""};
   final Profiles.Slot[] slots = new Profiles.Slot[5];
   Profiles.Slot before;
   int active = -1;

   static boolean valid(String var0) {
      return var0.matches("[a-zA-Z0-9 _.-]{1,26}") && !var0.isBlank();
   }

   static Profiles.Slot parse(String var0) {
      if (var0.startsWith("SOBER-1-") && var0.length() <= 32000) {
         String var1 = new String(Base64.getUrlDecoder().decode(var0.substring("SOBER-1-".length())), StandardCharsets.UTF_8);
         String[] var2 = var1.split("\n", -1);
         if (var2.length >= 2 && var2.length <= 513 && valid(var2[0])) {
            TreeSet var3 = new TreeSet();

            for (int var4 = 1; var4 < var2.length; var4++) {
               String var5 = var2[var4];
               if ((!var5.isEmpty() || var2.length != 2)
                  && (var5.isBlank() || var5.length() > 160 || var5.chars().anyMatch(Character::isISOControl) || !var3.add(var5))) {
                  throw new IllegalArgumentException();
               }
            }

            return new Profiles.Slot(var2[0], var3);
         } else {
            throw new IllegalArgumentException();
         }
      } else {
         throw new IllegalArgumentException();
      }
   }

   Profiles(Path var1) throws IOException {
      this.file = var1;
      if (Files.exists(var1)) {
         Properties var2 = new Properties();

         try (InputStream var3 = Files.newInputStream(var1)) {
            var2.load(var3);
         }

         for (int var8 = 0; var8 < 5; var8++) {
            if (var2.containsKey(var8 + "")) {
               this.slots[var8] = parse(var2.getProperty(var8 + ""));
            }
         }

         for (int var9 = 0; var9 < 5; var9++) {
            this.labels[var9] = var2.getProperty("label" + var9, "");
         }

         this.active = Integer.parseInt(var2.getProperty("active", "-1"));
         if (this.active >= 0) {
            this.before = parse(var2.getProperty("before"));
            if (this.active >= 5 || this.slots[this.active] == null) {
               throw new IOException();
            }
         }
      }
   }

   void write() throws IOException {
      Properties var1 = new Properties();

      for (int var2 = 0; var2 < 5; var2++) {
         if (this.slots[var2] != null) {
            var1.setProperty(var2 + "", this.slots[var2].code());
         }
      }

      for (int var15 = 0; var15 < 5; var15++) {
         var1.setProperty("label" + var15, this.labels[var15]);
      }

      if (this.active >= 0) {
         var1.setProperty("active", this.active + "");
         var1.setProperty("before", this.before.code());
      }

      Files.createDirectories(this.file.getParent());
      Path var16 = Files.createTempFile(this.file.getParent(), "sober-slots", ".tmp");

      try {
         try (OutputStream var3 = Files.newOutputStream(var16)) {
            var1.store(var3, "Sober module profiles");
         }

         try {
            Files.move(var16, this.file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException var12) {
            Files.move(var16, this.file, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(var16);
      }
   }

   void store(int var1, Profiles.Slot var2) throws IOException {
      Profiles.Slot var3 = this.slots[var1];
      this.slots[var1] = var2;

      try {
         this.write();
      } catch (IOException var5) {
         this.slots[var1] = var3;
         throw var5;
      }
   }

   Set<String> toggle(int var1, Set<String> var2) throws IOException {
      Profiles.Slot var3 = Objects.requireNonNull(this.slots[var1]);
      int var4 = this.active;
      Profiles.Slot var5 = this.before;
      Profiles.Slot var6 = var4 < 0 ? null : this.slots[var4];
      if (var4 < 0) {
         this.before = new Profiles.Slot("Previous", var2);
      } else {
         this.slots[var4] = new Profiles.Slot(this.slots[var4].name, var2);
      }

      this.active = var4 == var1 ? -1 : var1;
      if (this.active < 0) {
         var3 = this.before;
         this.before = null;
      }

      try {
         this.write();
      } catch (IOException var8) {
         this.before = var5;
         this.active = var4;
         if (var4 >= 0) {
            this.slots[var4] = var6;
         }

         throw var8;
      }

      return var3.on;
   }

   record Slot(String name, Set<String> on) {
      Slot(String name, Set<String> on) {
         on = Set.copyOf(on);
         this.name = name;
         this.on = on;
      }

      String code() {
         String var1 = this.name + "\n" + String.join("\n", new TreeSet<>(this.on));
         return "SOBER-1-" + Base64.getUrlEncoder().withoutPadding().encodeToString(var1.getBytes(StandardCharsets.UTF_8));
      }
   }
}
