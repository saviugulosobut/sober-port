package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dusk.bridge.Addons;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;

public final class ConfigPanel extends Module {
   public static final ConfigPanel INSTANCE = new ConfigPanel();
   static Profiles db;
   static int selected;
   static boolean editing;
   static boolean replaceName;
   static String buffer = "";
   static String msg = "";
   static int confirm = -1;
   static long until;
   static final String FONT = "xuong-regular.ttf";
   static final List<ConfigPanel.Button> buttons = new ArrayList<>();
   static boolean codeField;

   private ConfigPanel() {
      super("Configs", "Saved module switches", Category.CONFIG);
   }

   static boolean ready() {
      if (db == null) {
         try {
            db = new Profiles(FabricLoader.getInstance().getConfigDir().resolve("sober-module-slots.properties"));
            selected = Math.max(0, db.active);
         } catch (Exception var1) {
            msg = "Could not open saved profiles.";
            return false;
         }
      }

      return true;
   }

   public static int active() {
      return ready() ? db.active : -1;
   }

   public static String title(int var0) {
      return ready() && var0 >= 0 && var0 < 5 && db.slots[var0] != null ? db.slots[var0].name() : "";
   }

   static boolean include(Module var0) {
      return Addons.share(var0)
         && !(var0 instanceof MenuOptions)
         && var0.category != Category.CONFIG
         && !Set.of("Auto Sell", "Auction Sniper", "Panic Order").contains(var0.name);
   }

   static Set<String> snapshot() {
      TreeSet var0 = new TreeSet();

      for (Module var2 : SoberClient.MODULES.all()) {
         if (include(var2) && var2.isActive()) {
            var0.add(var2.name);
         }
      }

      return var0;
   }

   static String apply(Set<String> var0) {
      for (boolean var4 : new boolean[]{false, true}) {
         for (Module var6 : SoberClient.MODULES.all()) {
            if (include(var6) && var0.contains(var6.name) == var4 && var6.isActive() != var4) {
               var6.setEnabled(var4);
            }
         }
      }

      SoberClient.CONFIG.save();
      return snapshot().equals(var0)
         ? (db.active < 0 ? "Previous modules restored." : "Config on. Switch off to restore.")
         : "Some modules unavailable. Check switches.";
   }

   public static void reset() {
      editing = false;
      msg = "";
      confirm = -1;
      buttons.clear();
   }

   public static boolean typing() {
      return editing;
   }

   static void label(DrawContext var0, String var1, int var2, int var3, int var4, float var5, int var6) {
      MonoKit.mid(var0, MonoKit.fit(var1, "xuong-regular.ttf", var5, var4), "xuong-regular.ttf", var2, var3, var5, var6);
   }

   static void button(DrawContext var0, int var1, String var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9, boolean var10) {
      ConfigPanel.Button var11 = new ConfigPanel.Button(var1, var3, var4, var5, var6);
      if (var10) {
         buttons.add(var11);
      }

      int var12 = var9 ? Theme.accent() : -1;
      int var13 = (var9 ? 76 : 20) + (var10 && var11.over(var7, var8) ? 36 : 0);
      MonoKit.rect(var0, var3, var4, var5, var6, Math.min(7, var6 / 3), MenuKit.withAlpha(var12, var13));
      if (var9) {
         Smooth.outline(var0, var3, var4, var5, var6, Math.min(7, var6 / 3), MenuKit.withAlpha(var12, 186));
      }

      float var14 = Math.min(12.0F, var6 * 0.58F);
      MonoKit.midCenter(
         var0,
         MonoKit.fit(var2, "xuong-regular.ttf", var14, var5 - 8),
         "xuong-regular.ttf",
         var3 + var5 * 0.5F,
         var4 + var6 * 0.5F,
         var14,
         var10 ? -1 : Integer.MAX_VALUE
      );
   }

   public static void draw(DrawContext var0, int var1, int var2, int var3, int var4, int var5, int var6, float var7, float var8) {
      buttons.clear();
      if (!ready()) {
         label(var0, msg, var1, var2 + 12, var3, 11.0F, -1);
      } else {
         byte var9 = 4;
         int var10 = var3 * 34 / 100;
         int var11 = var1 + var10 + 8;
         int var12 = var3 - var10 - 8;
         int var13 = Math.min(42, var4 / 5);
         int var14 = var13 - var9;
         int var15 = var2 + (var4 - var13 * 5) / 2;
         int var16 = Theme.accent();

         for (int var17 = 0; var17 < 5; var17++) {
            int var18 = var15 + var17 * var13;
            boolean var19 = var17 == selected;
            ConfigPanel.Button var20 = new ConfigPanel.Button(var17, var1, var18, var10, var14);
            buttons.add(var20);
            int var21 = var19 ? var16 : -1;
            MonoKit.rect(var0, var1, var18, var10, var14, 7, MenuKit.withAlpha(var21, (var19 ? 62 : 16) + (var20.over(var5, var6) ? 23 : 0)));
            Smooth.outline(var0, var1, var18, var10, var14, 7, MenuKit.withAlpha(var21, var19 ? 185 : 42));
            int var22 = Math.min(23, var14 - 4);
            int var23 = var18 + var14 / 2;
            MonoKit.rect(
               var0,
               var1 + 4,
               var23 - var22 / 2,
               var22,
               var22,
               Math.min(6, var22 / 2),
               MenuKit.withAlpha(var17 == db.active ? -11279954 : -1, var17 == db.active ? 135 : 24)
            );
            MonoKit.midCenter(
               var0, var17 == db.active ? "ON" : "0" + (var17 + 1), "xuong-regular.ttf", var1 + 4 + var22 * 0.5F, var23, Math.min(10.0F, var22 * 0.56F), -1
            );
            boolean var24 = db.slots[var17] == null;
            label(
               var0, var24 ? "Empty slot" : title(var17), var1 + var22 + 9, var23, var10 - var22 - 14, Math.min(12.0F, var14 * 0.53F), var24 ? -1711276033 : -1
            );
         }

         Profiles.Slot var31 = db.slots[selected];
         boolean var32 = var31 != null;
         boolean var33 = db.active == selected;
         MonoKit.rect(var0, var11, var15, var12, 5 * var13 - var9, 9, 940578082);
         Smooth.outline(var0, var11, var15, var12, 5 * var13 - var9, 9, 1124073471);
         var11 += 6;
         var12 -= 12;
         int var34 = (5 * var13 - var9 - 8) / 6;
         int var35 = var15 + 5;
         int var36 = var34 - 3;

         for (int var37 = 0; var37 < 2; var37++) {
            int var39 = var35 + var37 * var34;
            int var25 = var12 / 5;
            label(var0, var37 == 0 ? "Name" : "Prefix", var11 + 2, var39 + var36 / 2, var25 - 4, Math.min(11.0F, var36 * 0.6F), -822083585);
            boolean var26 = editing && codeField == (var37 == 1);
            String var27 = var26
               ? buffer + "|"
               : (var37 == 0 ? (var32 ? var31.name() : "Name your config") : (alias().isEmpty() ? "Optional, e.g. sober-67" : alias()));
            button(var0, var37 == 0 ? 5 : 10, var27, var11 + var25, var39, var12 - var25, var36, var5, var6, var26, true);
         }

         int var38 = (var12 - var9) / 2;
         int[] var40 = new int[]{6, 7, 11, 9, 8, 12};
         String[] var41 = new String[]{
            editing ? "Done" : (var32 ? "Save changes" : "Save current"),
            var33 ? "Turn off" : "Turn on",
            "Copy short",
            "Paste code",
            "Copy full",
            "Clear prefix"
         };

         for (int var42 = 0; var42 < 6; var42++) {
            int var44 = var40[var42];

            boolean var28 = switch (var44) {
               case 7, 8 -> var32;
               case 9 -> !var33;
               default -> true;
               case 11 -> var32;
               case 12 -> !alias().isEmpty();
            };
            button(
               var0,
               var44,
               confirm == var44 && System.nanoTime() < until ? (var44 == 11 ? "Make public?" : "Replace?") : var41[var42],
               var11 + var42 % 2 * (var38 + var9),
               var35 + (2 + var42 / 2) * var34,
               var38,
               var36,
               var5,
               var6,
               var42 == (var32 ? 1 : 0),
               var28
            );
         }

         String var43 = editing
            ? (codeField ? "3-26 letters, digits, - or _" : "Enter to save name")
            : (var32 ? (var33 ? snapshot() : var31.on()).size() + " enabled   /   Module switches only" : "Save a setup or import a code");
         label(var0, msg.isEmpty() ? var43 : msg, var11 + 3, var35 + 5 * var34 + var36 / 2, var12 - 6, Math.min(11.0F, var36 * 0.6F), -1118465);
      }
   }

   static String alias() {
      return db.labels[selected];
   }

   static List<String> catalog() {
      TreeSet var0 = new TreeSet();

      for (Module var2 : SoberClient.MODULES.all()) {
         if (include(var2)) {
            var0.add(var2.name);
         }
      }

      return List.copyOf(var0);
   }

   static void storeImport(String var0, String var1) throws IOException {
      Profiles.Slot var2 = var0.startsWith("~")
         ? new Profiles.Slot(var1.isEmpty() ? "Imported" : var1, PublicCodes.decode(catalog(), var0))
         : Profiles.parse(var0);
      String var3 = alias();
      db.labels[selected] = var1;

      try {
         db.store(selected, var2);
      } catch (IOException var5) {
         db.labels[selected] = var3;
         throw var5;
      }

      confirm = -1;
      msg = "Imported. Turn on to apply.";
   }

   static boolean replace(int var0) {
      if (confirm == var0 && System.nanoTime() < until) {
         return true;
      } else {
         confirm = var0;
         until = System.nanoTime() + 3500000000L;
         msg = "Click again to replace this slot.";
         return false;
      }
   }

   static void commit() throws IOException {
      if (codeField) {
         String var4 = alias();

         try {
            db.labels[selected] = buffer.isBlank() ? "" : PublicCodes.clean(buffer);
         } catch (IllegalArgumentException var3) {
            msg = "Use 3-26 letters, digits, - or _";
            return;
         }

         try {
            db.write();
         } catch (IOException var2) {
            db.labels[selected] = var4;
            throw var2;
         }

         editing = false;
         msg = "Code saved locally.";
      } else {
         String var0 = buffer.strip();
         if (!Profiles.valid(var0)) {
            msg = "Enter a name first.";
         } else {
            Profiles.Slot var1 = db.slots[selected];
            db.store(selected, new Profiles.Slot(var0, var1 == null ? snapshot() : var1.on()));
            editing = false;
            msg = var1 == null ? "Current modules saved." : "Name updated.";
         }
      }
   }

   public static boolean click(double var0, double var2, int var4, boolean var5) {
      if (var4 == 0 && db != null) {
         for (ConfigPanel.Button var7 : buttons) {
            if (var7.over(var0, var2)) {
               int var8 = var7.id;
               msg = "";

               try {
                  if (editing) {
                     if (var8 == (codeField ? 10 : 5)) {
                        return true;
                     }

                     commit();
                     if (editing || var8 == 6) {
                        return true;
                     }
                  }

                  if (var8 != confirm) {
                     confirm = -1;
                  }

                  if (var8 < 5) {
                     selected = var8;
                     return true;
                  }

                  Profiles.Slot var9 = db.slots[selected];
                  switch (var8) {
                     case 5:
                        codeField = false;
                        buffer = title(selected);
                        editing = true;
                        replaceName = true;
                        break;
                     case 6:
                        if (var9 == null) {
                           codeField = false;
                           buffer = "";
                           editing = true;
                           replaceName = false;
                           msg = "Type a name and press Enter.";
                        } else if (selected == db.active || replace(var8)) {
                           db.store(selected, new Profiles.Slot(var9.name(), snapshot()));
                           msg = "Current modules saved.";
                           confirm = -1;
                        }
                        break;
                     case 7:
                        if (var9 != null) {
                           msg = apply(db.toggle(selected, snapshot()));
                        }
                        break;
                     case 8:
                        if (var9 != null) {
                           if (db.active == selected) {
                              var9 = new Profiles.Slot(var9.name(), snapshot());
                              db.store(selected, var9);
                           }

                           MinecraftClient.getInstance().keyboard.setClipboard(alias().isEmpty() ? var9.code() : PublicCodes.envelope(alias(), var9));
                           msg = "Code copied to clipboard.";
                        }
                        break;
                     case 9:
                        if (selected != db.active) {
                           String var15 = MinecraftClient.getInstance().keyboard.getClipboard().strip();
                           int var16 = var15.indexOf(58);
                           String var12 = var16 < 0 ? "" : PublicCodes.clean(var15.substring(0, var16));
                           if (var9 == null || replace(var8)) {
                              storeImport(var15.substring(var16 + 1), var12);
                           }
                        }
                        break;
                     case 10:
                        codeField = true;
                        buffer = alias();
                        editing = true;
                        replaceName = true;
                        break;
                     case 11:
                        if (var9 != null) {
                           String var10 = PublicCodes.compact(catalog(), selected == db.active ? snapshot() : var9.on());
                           String var11 = alias().isEmpty() ? var10 : alias() + ":" + var10;
                           MinecraftClient.getInstance().keyboard.setClipboard(var11);
                           msg = "Copied " + var11.length() + " characters. Same build only.";
                        }
                        break;
                     case 12:
                        buffer = "";
                        codeField = true;
                        commit();
                        msg = "Prefix cleared.";
                  }
               } catch (IllegalArgumentException var13) {
                  msg = "Invalid code or different build.";
               } catch (Exception var14) {
                  msg = "Could not complete action.";
               }

               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean key(KeyInput var0) {
      if (!editing) {
         return false;
      } else {
         switch (var0.key()) {
            case 65:
               if ((var0.modifiers() & 2) != 0) {
                  buffer = "";
               }
               break;
            case 256:
               editing = false;
               break;
            case 257:
            case 335:
               try {
                  commit();
               } catch (IOException var2) {
                  msg = "Could not save.";
               }
               break;
            case 259:
               replaceName = false;
               if (!buffer.isEmpty()) {
                  buffer = buffer.substring(0, buffer.length() - 1);
               }
         }

         return true;
      }
   }

   public static boolean typed(CharInput var0) {
      if (!editing) {
         return false;
      } else {
         String var1 = var0.asString();
         if (var1.matches("[a-zA-Z0-9 _.-]")) {
            if (replaceName) {
               buffer = "";
            }

            replaceName = false;
            if (buffer.length() < 26) {
               buffer = buffer + var1;
            }
         }

         return true;
      }
   }

   record Button(int id, int x, int y, int w, int h) {
      boolean over(double var1, double var3) {
         return var1 >= this.x && var1 < this.x + this.w && var3 >= this.y && var3 < this.y + this.h;
      }
   }
}
