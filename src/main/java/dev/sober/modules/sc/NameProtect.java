package dev.sober.modules.sc;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;

public final class NameProtect extends Module {
   private static NameProtect instance;
   private static String real;
   public final Setting<String> fakeName;

   public NameProtect() {
      super("Name Protect", "Hides your Minecraft username and shows the name you type below everywhere instead. Only changes what you see.", Category.CLIENT);
      this.group("Customize Your Name");
      this.fakeName = this.add(new StringSetting("Fake Name", "The name shown instead of your username.", "Player"));
      instance = this;
   }

   private static String realName() {
      if (real == null) {
         try {
            String var0 = MinecraftClient.getInstance().getSession().getUsername();
            if (var0 != null && !var0.isBlank()) {
               real = var0;
            }
         } catch (LinkageError | RuntimeException var1) {
         }
      }

      return real;
   }

   public static String replace(String var0) {
      NameProtect var1 = instance;
      if (var1 != null && var0 != null && !var0.isEmpty() && var1.isActive()) {
         String var2 = realName();
         if (var2 != null && var0.length() >= var2.length()) {
            String var3 = var1.fakeName.get();
            if (var3 == null || var3.isEmpty()) {
               var3 = "Player";
            }

            String var4 = var2.toLowerCase(Locale.ROOT);
            if (var3.toLowerCase(Locale.ROOT).contains(var4)) {
               return var0;
            } else {
               int var5 = indexOfIgnoreCase(var0, var2, 0);
               if (var5 < 0) {
                  return var0;
               } else {
                  StringBuilder var6 = new StringBuilder(var0.length() + 8);

                  int var7;
                  for (var7 = 0; var5 >= 0; var5 = indexOfIgnoreCase(var0, var2, var7)) {
                     var6.append(var0, var7, var5).append(var3);
                     var7 = var5 + var2.length();
                  }

                  return var6.append(var0, var7, var0.length()).toString();
               }
            }
         } else {
            return var0;
         }
      } else {
         return var0;
      }
   }

   private static int indexOfIgnoreCase(String var0, String var1, int var2) {
      int var3 = var0.length() - var1.length();

      for (int var4 = var2; var4 <= var3; var4++) {
         if (var0.regionMatches(true, var4, var1, 0, var1.length())) {
            return var4;
         }
      }

      return -1;
   }
}
