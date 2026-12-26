package dev.sober.gui;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.CRC32;

final class PublicCodes {
   static final String DIGITS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_";

   static String clean(String var0) {
      String var1 = var0.strip().toLowerCase(Locale.ROOT);
      if (var1.matches("[a-z0-9][a-z0-9_-]{2,25}") && !var1.startsWith("sober-1-")) {
         return var1;
      } else {
         throw new IllegalArgumentException();
      }
   }

   static String envelope(String var0, Profiles.Slot var1) {
      return clean(var0) + ":" + var1.code();
   }

   static BigInteger choose(int var0, int var1) {
      if (var1 >= 0 && var1 <= var0) {
         BigInteger var2 = BigInteger.ONE;

         for (int var3 = 1; var3 <= Math.min(var1, var0 - var1); var3++) {
            var2 = var2.multiply(BigInteger.valueOf(var0 - var3 + 1)).divide(BigInteger.valueOf(var3));
         }

         return var2;
      } else {
         return BigInteger.ZERO;
      }
   }

   static int check(List<String> var0, BigInteger var1) {
      CRC32 var2 = new CRC32();
      var2.update(("S2\n" + String.join("\n", var0) + "\n" + var1.toString(16)).getBytes(StandardCharsets.UTF_8));
      return (int)var2.getValue() & 65535;
   }

   static String compact(List<String> var0, Set<String> var1) {
      BigInteger var2 = BigInteger.ZERO;
      int var3 = 0;

      for (int var4 = 0; var4 < var0.size(); var4++) {
         if (var1.contains(var0.get(var4))) {
            var2 = var2.add(choose(var4, ++var3));
         }
      }

      if (var3 != var1.size()) {
         throw new IllegalArgumentException();
      } else {
         for (int var6 = 0; var6 < var3; var6++) {
            var2 = var2.add(choose(var0.size(), var6));
         }

         BigInteger var7 = var2.shiftLeft(16).add(BigInteger.valueOf(check(var0, var2)));

         StringBuilder var5;
         for (var5 = new StringBuilder(); var7.signum() != 0 || var5.length() < 3; var7 = var7.shiftRight(6)) {
            var5.append("0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_".charAt(var7.intValue() & 63));
         }

         return "~" + var5.reverse();
      }
   }

   static Set<String> decode(List<String> var0, String var1) {
      if (var1.startsWith("~") && var1.length() >= 4 && var1.length() <= 1 + (var0.size() + 21) / 6) {
         BigInteger var2 = BigInteger.ZERO;

         for (int var3 = 1; var3 < var1.length(); var3++) {
            int var4 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_".indexOf(var1.charAt(var3));
            if (var4 < 0) {
               throw new IllegalArgumentException();
            }

            var2 = var2.shiftLeft(6).add(BigInteger.valueOf(var4));
         }

         BigInteger var9 = var2.shiftRight(16);
         int var10 = var0.size();
         int var5 = 0;
         if (var9.bitLength() <= var10 && check(var0, var9) == (var2.intValue() & 65535)) {
            while (var5 < var10) {
               BigInteger var6 = choose(var10, var5);
               if (var9.compareTo(var6) < 0) {
                  break;
               }

               var9 = var9.subtract(var6);
               var5++;
            }

            TreeSet var11 = new TreeSet();

            for (int var7 = var10 - 1; var7 >= 0 && var5 > 0; var7--) {
               BigInteger var8 = choose(var7, var5);
               if (var9.compareTo(var8) >= 0) {
                  var11.add((String)var0.get(var7));
                  var9 = var9.subtract(var8);
                  var5--;
               }
            }

            if (!compact(var0, var11).equals(var1)) {
               throw new IllegalArgumentException();
            } else {
               return var11;
            }
         } else {
            throw new IllegalArgumentException();
         }
      } else {
         throw new IllegalArgumentException();
      }
   }
}
