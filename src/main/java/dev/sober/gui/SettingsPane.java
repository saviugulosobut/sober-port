package dev.sober.gui;

import dev.sober.ConfigSlots;
import dev.sober.SoberClient;
import dev.sober.module.Module;
import dev.sober.module.Status;
import dev.sober.render.Color;
import dev.sober.setting.BlockListSetting;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.ItemSetting;
import dev.sober.setting.KeySetting;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import dusk.SkinLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

final class SettingsPane {
   private static final float NAME = 0.8F;
   private static final float VALUE = 0.74F;
   private static final float SMALL = 0.62F;
   private static final int PICKER_H = 76;
   private static final Set<ColorSetting> OPEN_COLORS = new HashSet<>();
   private final Screen host;
   private final MinecraftClient client = MinecraftClient.getInstance();
   private final List<SettingsPane.Hit> hits = new ArrayList<>();
   private final Map<SettingsPane.Key, Float> animations = new HashMap<>();
   private final Map<Object, Long> pressedAt = new HashMap<>();
   private Module module;
   private boolean preview = true;
   private float scroll;
   private float scrollTarget;
   private float content;
   private float view;
   private int boxX;
   private int boxY;
   private int boxW;
   private int boxH;
   private float opacity = 1.0F;
   private float delta;
   private SettingsPane.Hit dragging;
   private Setting<?> editing;
   private String editBuffer = "";
   private Setting<?> invalidSetting;
   private float hexX;
   private float hexW;
   private long invalidUntil;
   private boolean binding;
   private KeySetting keyBinding;
   private long swallowUntil;
   private boolean renaming;
   private String renameBuffer = "";
   private boolean typingCode;
   private String codeText = "";
   private Setting<?> focused;
   private long focusedAt;
   private float focusOffset = -1.0F;
   private String tooltip;
   private Object hoverKey;
   static final SettingsPane.Palette DARK = new SettingsPane.Palette(
      true, -855051, -4012338, -6906969, 385875967, 687865855, 620756991, 1023410175, 654311423, 251658239, -855051, 1023410175, 0, true, 0
   );
   private SettingsPane.Palette pal = DARK;
   private static final float TILE = 30.0F;
   private static final float TILE_GAP = 4.0F;
   private static final String CONFIG_NOTE = "Imported configs never change Auction Sniper, Auto Sell or Panic Order, because they send commands.";
   private static final String CONFIG_NOTE_TEXT = "Imported configs never change Auction Sniper, Auto Sell or Panic Order, because they send commands.";

   private int accent() {
      return Theme.accent();
   }

   void palette(SettingsPane.Palette var1) {
      this.pal = var1;
   }

   private void well(DrawContext var1, int var2, int var3, int var4, int var5, int var6, float var7, float var8) {
      Smooth.rect(var1, var2, var3, var4, var5, var6, MenuKit.alpha(MenuKit.lerp(this.pal.soft(), this.pal.softHover(), var7), var8));
      Smooth.outline(var1, var2, var3, var4, var5, var6, MenuKit.alpha(MenuKit.lerp(this.pal.line(), this.pal.lineHover(), var7), var8));
   }

   private void toggle(DrawContext var1, float var2, float var3, float var4, float var5, float var6) {
      int var7 = Math.round(var2);
      int var8 = Math.round(var3);
      int var9 = Math.round(var4);
      int var10 = Math.round(var5);
      int var11 = this.pal.toggleOn() != 0 ? this.pal.toggleOn() : this.accent();
      if (this.pal.glow() && var6 > 0.01F) {
         Smooth.glow(var1, var7 + var9 / 2, var8 + var10 / 2, Math.round(var9 * 0.75F), this.c(MenuKit.withAlpha(var11, Math.round(85.0F * var6))));
      }

      Smooth.rect(var1, var7, var8, var9, var10, var10 / 2, this.c(MenuKit.lerp(this.pal.toggleOff(), var11, var6)));
      if (this.pal.dark() && var6 < 0.99F) {
         Smooth.outline(var1, var7, var8, var9, var10, var10 / 2, this.c(MenuKit.alpha(587202559, 1.0F - var6)));
      }

      int var12 = var10 - 4;
      int var13 = Math.round(var7 + 2 + (var9 - var12 - 4) * var6);
      int var14 = ((var11 >> 16 & 0xFF) * 3 + (var11 >> 8 & 0xFF) * 6 + (var11 & 0xFF)) / 10;
      Smooth.rect(var1, var13, var8 + 3, var12, var12, var12 / 2, this.c(939524096));
      Smooth.rect(var1, var13, var8 + 2, var12, var12, var12 / 2, this.c(MenuKit.lerp(-1, var14 > 205 ? -15395042 : -1, var6)));
   }

   SettingsPane(Screen var1) {
      this.host = var1;
   }

   Module module() {
      return this.module;
   }

   void show(Module var1) {
      if (var1 != this.module) {
         this.commit();
         this.module = var1;
         this.scroll = 0.0F;
         this.scrollTarget = 0.0F;
         this.focused = null;
         this.focusOffset = -1.0F;
         this.binding = false;
         this.keyBinding = null;
      }
   }

   void preview(boolean var1) {
      this.preview = var1;
   }

   void bindNow() {
      if (this.module != null && MenuFace.binding(this.module)) {
         this.binding = true;
      }
   }

   boolean binding() {
      return this.binding;
   }

   void focus(Setting<?> var1) {
      this.focused = var1;
      this.focusedAt = System.currentTimeMillis();
      this.focusOffset = -1.0F;
   }

   String tooltip() {
      return this.tooltip;
   }

   Object hoverKey() {
      return this.hoverKey;
   }

   boolean typing() {
      return this.module instanceof ConfigPanel
         ? ConfigPanel.typing()
         : this.editing != null || this.renaming || this.typingCode || this.binding || this.keyBinding != null;
   }

   boolean contains(double var1, double var3) {
      return var1 >= this.boxX && var3 >= this.boxY && var1 < this.boxX + this.boxW && var3 < this.boxY + this.boxH;
   }

   float contentHeight() {
      return this.content;
   }

   private float anim(String var1, Object var2, boolean var3, float var4) {
      SettingsPane.Key var5 = new SettingsPane.Key(var1, var2);
      float var6 = MenuKit.approach(this.animations.getOrDefault(var5, var3 ? 1.0F : 0.0F), var3 ? 1.0F : 0.0F, var4, this.delta);
      this.animations.put(var5, var6);
      return var6;
   }

   private float press(Object var1) {
      Long var2 = this.pressedAt.get(var1);
      return var2 == null ? 0.0F : Math.max(0.0F, 1.0F - (float)(System.nanoTime() - var2) / 2.1E8F);
   }

   private int c(int var1) {
      return MenuKit.alpha(var1, this.opacity);
   }

   private void text(DrawContext var1, String var2, float var3, float var4, float var5, int var6, boolean var7) {
      MenuKit.text(var1, var2, var3, var4, var5, this.c(var6), var7);
   }

   private void rect(DrawContext var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      Smooth.rect(var1, Math.round(var2), Math.round(var3), Math.round(var4), Math.round(var5), var6, this.c(var7));
   }

   private void outline(DrawContext var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      Smooth.outline(var1, Math.round(var2), Math.round(var3), Math.round(var4), Math.round(var5), var6, this.c(var7));
   }

   private void hit(SettingsPane.Kind var1, float var2, float var3, float var4, float var5, Object var6, int var7) {
      float var8 = this.boxY;
      float var9 = this.boxY + this.boxH;
      float var10 = Math.max(var3, var8);
      float var11 = Math.min(var3 + var5, var9);
      if (var11 > var10) {
         this.hits.add(new SettingsPane.Hit(var1, var2, var10, var4, var11 - var10, var6, var7));
      }
   }

   private SettingsPane.Hit hitAt(double var1, double var3) {
      for (int var5 = this.hits.size() - 1; var5 >= 0; var5--) {
         if (this.hits.get(var5).contains(var1, var3)) {
            return this.hits.get(var5);
         }
      }

      return null;
   }

   private void hover(Object var1, String var2) {
      this.hoverKey = var1;
      this.tooltip = var2;
   }

   private List<Setting<?>> visibleSettings() {
      ArrayList var1 = new ArrayList();
      if (this.module == null) {
         return var1;
      } else {
         for (Setting var3 : (Iterable<Setting>)(Iterable<?>)MenuFace.rows(this.module)) {
            if (var3.isVisible()) {
               var1.add(var3);
            }
         }

         return var1;
      }
   }

   private float rowHeight(Setting<?> var1) {
      float var2 = var1 instanceof IntSetting ? 30.0F : 22.0F;
      if (var1 instanceof ColorSetting var3) {
         var2 += 76.0F * this.animations.getOrDefault(new SettingsPane.Key("picker", var3), 0.0F);
      }

      return var2;
   }

   private boolean grouped(List<Setting<?>> var1) {
      String var2 = null;

      for (Setting var4 : var1) {
         if (var2 == null) {
            var2 = var4.getGroup();
         } else if (!var2.equals(var4.getGroup())) {
            return true;
         }
      }

      return false;
   }

   void render(DrawContext var1, int var2, int var3, int var4, int var5, int var6, int var7, float var8, float var9) {
      if (this.module instanceof ConfigPanel) {
         ConfigPanel.draw(var1, var2, var3, var4, var5, var6, var7, var8, var9);
      } else {
         this.opacity = var8;
         this.delta = var9;
         this.boxX = var2;
         this.boxY = var3;
         this.boxW = var4;
         this.boxH = var5;
         this.hits.clear();
         this.tooltip = null;
         this.hoverKey = null;
         if (this.module != null && !(var8 <= 0.01F)) {
            this.view = var5;
            boolean var10 = this.contains(var6, var7);
            int var11 = var10 ? var6 : -10000;
            int var12 = var10 ? var7 : -10000;
            List var13 = this.visibleSettings();
            boolean var14 = this.grouped(var13);
            boolean var15 = false;
            List var16 = this.module instanceof Status var17 ? var17.statusRows() : List.of();
            int var33 = var15 ? 0 : MenuKit.presetCount(this.module);
            boolean var34 = this.preview && ModulePreview.supports(this.module);
            float var19 = var34 ? Math.round(var4 * ModulePreview.ratio(this.module)) : 0.0F;
            float var20 = 0.0F;
            if (var34) {
               var20 += var19 + 5.0F;
            }

            if (var15) {
               var20 += this.configHeight(var4);
            }

            if (!var16.isEmpty()) {
               var20 += 16.0F + var16.size() * 32.0F + 6.0F;
            }

            if (var33 > 0) {
               var20 += 16.0F + this.presetRowsHeight(var4, var33) + 4.0F;
            }

            String var21 = null;
            float var22 = -1.0F;

            for (Setting var24 : (Iterable<Setting>)(Iterable)var13) {
               if (var14 && !var24.getGroup().equals(var21)) {
                  var21 = var24.getGroup();
                  var20 += 18.0F;
               }

               if (var24 == this.focused) {
                  var22 = var20;
               }

               var20 += this.rowHeight(var24);
            }

            if (MenuFace.binding(this.module)) {
               var20 += 30.0F;
            }

            float var32 = SkinLayout.trim(this.module.name, var19, var20, var5);
            var19 -= var32;
            this.content = var20 - var32;
            if (this.focused != null && var22 >= 0.0F && this.focusOffset < 0.0F) {
               this.focusOffset = var22;
               this.scrollTarget = Math.max(0.0F, var22 - var5 * 0.3F);
            }

            this.scrollTarget = Math.max(0.0F, Math.min(this.scrollTarget, Math.max(0.0F, this.content - this.view)));
            this.scroll = MenuKit.approach(this.scroll, this.scrollTarget, 16.0F, var9);
            var1.enableScissor(var2 - 6, var3, var2 + var4 + 6, var3 + var5);
            float var37 = var3 - this.scroll;
            if (var34) {
               if (var37 + var19 >= var3 && var37 <= var3 + var5) {
                  ScrollPreview.draw(var1, this.module, var2, var37, var4, var19, var8);
                  String var41 = ModulePreview.subtitle(this.module);
                  String var25 = var41.isEmpty() ? "PREVIEW" : "PREVIEW  ·  " + var41;
                  MenuKit.chip(var1, MenuKit.fit(var25, var4 - 24, 0.62F, true), var2 + 6, var37 + var19 - 17.0F, 0.62F, var8);
               }

               var37 += var19 + 5.0F;
            }

            if (var15) {
               var37 = this.drawConfigs(var1, var2, var37, var4, var11, var12);
            }

            if (!var16.isEmpty() && this.module instanceof Status var42) {
               this.text(var1, MenuKit.label(var42.statusTitle()), var2 + 2, var37 + 3.0F, 0.62F, this.pal.faint(), true);
               var37 += 16.0F;

               for (int var46 = 0; var46 < var16.size(); var46++) {
                  Status.Row var26 = (Status.Row)var16.get(var46);
                  float var27 = var37 + var46 * 32.0F;
                  if (!(var27 + 28.0F < var3) && !(var27 > var3 + var5)) {
                     boolean var28 = var11 >= var2 && var11 < var2 + var4 && var12 >= var27 && var12 < var27 + 28.0F;
                     float var29 = this.anim("status", this.module.name + var46, var28, 12.0F);
                     this.well(var1, var2, Math.round(var27), var4, 28, 7, var29, var8);
                     float var30 = this.press("status" + var46);
                     if (var30 > 0.0F) {
                        this.rect(var1, var2, var27, var4, 28.0F, 7, MenuKit.withAlpha(this.accent(), Math.round(60.0F * var30)));
                     }

                     float var31 = MenuKit.width(var26.badge(), 0.62F, true) + 10.0F;
                     this.rect(var1, var2 + var4 - 6 - var31, var27 + 8.0F, var31, 12.0F, 6, var26.badgeColor());
                     this.text(var1, var26.badge(), var2 + var4 - 1 - var31, var27 + 10.0F, 0.62F, -1, true);
                     this.text(var1, MenuKit.fit(var26.title(), var4 - var31 - 22.0F, 0.74F, true), var2 + 7, var27 + 4.0F, 0.74F, this.pal.text(), true);
                     this.text(
                        var1,
                        MenuKit.fit(var26.detail(), var4 - var31 - 22.0F, 0.62F, false),
                        var2 + 7,
                        var27 + 16.0F,
                        0.62F,
                        MenuKit.lerp(this.pal.muted(), this.accent(), var29),
                        false
                     );
                     this.hit(SettingsPane.Kind.STATUS, var2, var27, var4, 28.0F, var26.link(), var46);
                     if (var28) {
                        this.hover("status" + var46, var42.statusDescription());
                     }
                  }
               }

               var37 += var16.size() * 32.0F + 6.0F;
            }

            if (var33 > 0) {
               this.text(var1, MenuFace.header(this.module), var2 + 2, var37 + 3.0F, 0.62F, this.pal.faint(), true);
               var37 += 16.0F;
               var37 = this.drawPresets(var1, var2, var37, var4, var33, var11, var12) + 4.0F;
            }

            var21 = null;

            for (Setting var47 : (Iterable<Setting>)(Iterable)var13) {
               if (var14 && !var47.getGroup().equals(var21)) {
                  var21 = var47.getGroup();
                  if (var37 + 18.0F >= var3 && var37 <= var3 + var5) {
                     this.text(var1, MenuKit.label(var21), var2 + 2, var37 + 6.0F, 0.62F, this.pal.faint(), true);
                  }

                  var37 += 18.0F;
               }

               float var49 = this.rowHeight(var47);
               if (var37 + var49 >= var3 && var37 <= var3 + var5) {
                  this.drawSetting(var1, var47, var2, var37, var4, var11, var12);
               }

               var37 += var49;
            }

            if (MenuFace.binding(this.module)) {
               if (var37 + 30.0F >= var3 && var37 <= var3 + var5) {
                  this.drawBind(var1, var2, var37 + 6.0F, var4, var11, var12);
               }

               var37 += 30.0F;
            }

            if (var13.isEmpty() && var33 == 0 && !var15 && var16.isEmpty() && !var34 && !MenuFace.binding(this.module)) {
               this.text(var1, "No settings", var2 + 2, var3 + 6, 0.74F, this.pal.muted(), false);
            }

            var1.disableScissor();
            if (this.content > this.view + 1.0F) {
               float var44 = var5 - 4.0F;
               float var48 = Math.max(18.0F, var44 * this.view / this.content);
               float var50 = var3 + 2.0F + (var44 - var48) * (this.scroll / Math.max(1.0F, this.content - this.view));
               this.rect(var1, var2 + var4 + 3, var50, 2.0F, var48, 1, this.pal.lineHover());
            }
         }
      }
   }

   private int tileColumns(int var1) {
      return Math.max(1, (int)((var1 + 4.0F) / 34.0F));
   }

   private float presetRowsHeight(int var1, int var2) {
      if (MenuKit.presetIcons(this.module)) {
         return (var2 + this.tileColumns(var1) - 1) / this.tileColumns(var1) * 34.0F;
      } else {
         float var3 = 0.0F;
         float var4 = 1.0F;

         for (int var5 = 0; var5 < var2; var5++) {
            float var6 = Math.min((float)var1, NamedPresets.width(MenuKit.presetName(this.module, var5), 0.74F, true) + 16.0F);
            if (var3 > 0.0F && var3 + var6 > var1) {
               var4++;
               var3 = 0.0F;
            }

            var3 += var6 + 2.0F;
         }

         return var4 * 19.0F;
      }
   }

   private float drawTiles(DrawContext var1, int var2, float var3, int var4, int var5, int var6, int var7) {
      int var8 = this.tileColumns(var4);
      float var9 = var2 + (var4 - (var8 * 34.0F - 4.0F)) / 2.0F;
      int var10 = this.accent();

      for (int var11 = 0; var11 < var5; var11++) {
         float var12 = var9 + var11 % var8 * 34.0F;
         float var13 = var3 + var11 / var8 * 34.0F;
         if (!(var13 + 30.0F < this.boxY) && !(var13 > this.boxY + this.boxH)) {
            boolean var14 = MenuKit.presetActive(this.module, var11);
            boolean var15 = var6 >= var12 && var6 < var12 + 30.0F && var7 >= var13 && var7 < var13 + 30.0F;
            float var16 = this.anim("preset", this.module.name + var11, var15, 14.0F);
            float var17 = this.anim("presetOn", this.module.name + var11, var14, 14.0F);
            this.rect(var1, var12, var13, 30.0F, 30.0F, 7, MenuKit.lerp(this.pal.soft(), this.pal.softHover(), var16));
            if (var17 > 0.01F) {
               if (this.pal.glow()) {
                  Smooth.glow(
                     var1, Math.round(var12 + 15.0F), Math.round(var13 + 15.0F), Math.round(21.0F), this.c(MenuKit.withAlpha(var10, Math.round(48.0F * var17)))
                  );
               }

               this.outline(var1, var12, var13, 30.0F, 30.0F, 7, MenuKit.alpha(var10, var17));
            } else {
               this.outline(var1, var12, var13, 30.0F, 30.0F, 7, MenuKit.alpha(this.pal.line(), 0.6F));
            }

            MenuKit.presetItem(var1, MenuKit.presetIcon(this.module, var11), var12 + 15.0F, var13 + 15.0F - var16, 22.0F + 2.0F * var16);
            this.hit(SettingsPane.Kind.PRESET, var12, var13, 30.0F, 30.0F, this.module, var11);
            if (var15) {
               this.hover("preset" + var11, MenuKit.presetName(this.module, var11));
            }
         }
      }

      return var3 + (var5 + var8 - 1) / var8 * 34.0F;
   }

   private float drawPresets(DrawContext var1, int var2, float var3, int var4, int var5, int var6, int var7) {
      if (MenuKit.presetIcons(this.module)) {
         return this.drawTiles(var1, var2, var3, var4, var5, var6, var7);
      } else {
         float var8 = 0.0F;
         float var9 = 0.0F;
         int var10 = this.accent();

         for (int var11 = 0; var11 < var5; var11++) {
            String var12 = MenuKit.presetName(this.module, var11);
            float var13 = Math.min((float)var4, NamedPresets.width(var12, 0.74F, true) + 16.0F);
            if (var8 > 0.0F && var8 + var13 > var4) {
               var8 = 0.0F;
               var9 += 19.0F;
            }

            float var14 = var2 + var8;
            float var15 = var3 + var9;
            boolean var16 = MenuKit.presetActive(this.module, var11);
            boolean var17 = var6 >= var14 && var6 < var14 + var13 && var7 >= var15 && var7 < var15 + 17.0F;
            float var18 = this.anim("preset", this.module.name + var11, var17, 14.0F);
            float var19 = this.anim("presetOn", this.module.name + var11, var16, 14.0F);
            if (this.pal.glow() && var19 > 0.01F) {
               Smooth.glow(
                  var1,
                  Math.round(var14 + var13 / 2.0F),
                  Math.round(var15 + 8.5F),
                  Math.round(var13 * 0.6F),
                  this.c(MenuKit.withAlpha(var10, Math.round(64.0F * var19)))
               );
            }

            this.rect(var1, var14, var15, var13, 17.0F, 8, MenuKit.lerp(MenuKit.lerp(this.pal.soft(), this.pal.softHover(), var18), var10, var19));
            if (var19 < 0.99F) {
               this.outline(var1, var14, var15, var13, 17.0F, 8, MenuKit.alpha(this.pal.line(), 1.0F - var19));
            }

            NamedPresets.label(
               this,
               var1,
               NamedPresets.fit(var12, var13 - 12.0F, 0.74F, true),
               var14 + 8.0F,
               var15 + 5.0F,
               0.74F,
               MenuKit.lerp(this.pal.text(), -15069650, var19),
               true
            );
            this.hit(SettingsPane.Kind.PRESET, var14, var15, var13, 17.0F, this.module, var11);
            if (var17) {
               this.hover("preset" + var11, MenuKit.presetDescription(this.module));
            }

            var8 += var13 + 2.0F;
         }

         return var3 + var9 + 19.0F;
      }
   }

   private void drawSetting(DrawContext var1, Setting<?> var2, int var3, float var4, int var5, int var6, int var7) {
      float var8 = var2 instanceof ColorSetting var9 ? this.anim("picker", var9, OPEN_COLORS.contains(var9), 13.0F) : 0.0F;
      float var28 = var2 instanceof IntSetting ? 30.0F : 22.0F;
      float var10 = var28 + 76.0F * var8;
      boolean var11 = var6 >= var3 - 4 && var6 < var3 + var5 + 4 && var7 >= var4 && var7 < var4 + var28;
      float var12 = this.anim("setting", var2, var11, 12.0F);
      if (var12 > 0.01F || var8 > 0.01F) {
         this.rect(var1, var3 - 4, var4 + 1.0F, var5 + 8, var10 - 2.0F, 7, MenuKit.alpha(this.pal.hover(), Math.max(var12, var8)));
      }

      float var13 = this.press(var2);
      if (var13 > 0.0F) {
         this.rect(var1, var3 - 4, var4 + 1.0F, var5 + 8, var28 - 2.0F, 7, MenuKit.withAlpha(this.accent(), Math.round(50.0F * var13)));
      }

      if (var2 == this.focused) {
         float var14 = (float)(System.currentTimeMillis() - this.focusedAt) / 1000.0F;
         float var15 = Math.max(0.0F, 1.0F - var14 / 1.6F);
         if (var15 > 0.0F) {
            this.rect(var1, var3 - 4, var4 + 1.0F, var5 + 8, var28 - 2.0F, 7, MenuKit.withAlpha(this.accent(), Math.round(70.0F * var15)));
            this.outline(var1, var3 - 4, var4 + 1.0F, var5 + 8, var28 - 2.0F, 7, MenuKit.withAlpha(this.accent(), Math.round(200.0F * var15)));
         }
      }

      if (var11) {
         this.hover(var2, var2.description);
      }

      int var29 = this.accent();
      float var30 = var3 + var5;
      if (var2 instanceof IntSetting var16) {
         String var17 = var16.display();
         float var18 = MenuKit.width(var17, 0.74F, true);
         this.text(var1, MenuKit.fit(var2.name, var5 - var18 - 10.0F, 0.8F, true), var3, var4 + 4.0F, 0.8F, this.pal.text(), true);
         this.text(var1, var17, var30 - var18, var4 + 4.5F, 0.74F, this.pal.dark() ? MenuKit.lerp(var29, -1, 0.45F) : var29, true);
         float var19 = (float)(var16.get() - var16.min) / Math.max(1, var16.max - var16.min);
         SettingsPane.Key var20 = new SettingsPane.Key("slider", var2);
         float var21 = MenuKit.approach(this.animations.getOrDefault(var20, var19), var19, 20.0F, this.delta);
         this.animations.put(var20, var21);
         float var22 = var4 + 19.0F;
         this.rect(var1, var3, var22, var5, 3.0F, 1, this.pal.track());
         if (var21 > 0.0F) {
            this.rect(var1, var3, var22, Math.max(3.0F, var5 * var21), 3.0F, 1, var29);
         }

         float var23 = var3 + var5 * var21;
         if (this.pal.glow()) {
            Smooth.glow(var1, Math.round(var23), Math.round(var22 + 1.5F), 9, this.c(MenuKit.withAlpha(var29, 96)));
         }

         this.rect(var1, var23 - 4.0F, var22 - 2.5F, 8.0F, 8.0F, 4, this.pal.knob());
         if (!this.pal.dark()) {
            this.outline(var1, var23 - 4.0F, var22 - 2.5F, 8.0F, 8.0F, 4, this.pal.lineHover());
         }

         this.hit(SettingsPane.Kind.SETTING, var3 - 4, var4, var5 + 8, var28, var2, 0);
      } else {
         float var31 = var5 * (0.56F - ((var2 instanceof StringSetting | var2 instanceof ItemSetting) ? 0.11F : 0.0F));
         this.text(var1, MenuKit.fit(var2.name, var31, 0.8F, true), var3, var4 + 7.0F, 0.8F, this.pal.text(), true);
         if (var2 instanceof BoolSetting var32) {
            float var36 = this.anim("bool", var2, var32.get(), 15.0F);
            this.toggle(var1, var30 - 22.0F, var4 + 5.5F, 22.0F, 11.0F, var36);
         } else if (var2 instanceof ColorSetting var33) {
            boolean var35 = this.editing == var2;
            String var38 = var35 ? this.editBuffer + "|" : var33.display();
            this.hexW = Math.max(MenuKit.width("#DDDDDD|", 0.74F, false), MenuKit.width(var38, 0.74F, false)) + 10.0F;
            this.hexX = var30 - 18.0F - this.hexW;
            boolean var40 = var6 >= this.hexX && var6 < this.hexX + this.hexW && var7 >= var4 && var7 < var4 + var28;
            boolean var43 = this.invalidSetting == var2 && System.currentTimeMillis() < this.invalidUntil;
            float var44 = this.anim("hex", var2, var40 || var35, 14.0F);
            this.rect(var1, this.hexX, var4 + 4.0F, this.hexW, 14.0F, 5, var43 ? -9819600 : MenuKit.lerp(this.pal.soft(), this.pal.softHover(), var44));
            this.outline(
               var1,
               this.hexX,
               var4 + 4.0F,
               this.hexW,
               14.0F,
               5,
               var35 ? MenuKit.withAlpha(var29, 192) : MenuKit.lerp(this.pal.line(), this.pal.lineHover(), var44)
            );
            this.text(var1, var38, this.hexX + 5.0F, var4 + 7.5F, 0.74F, var35 ? this.pal.text() : this.pal.muted(), false);
            if (var40) {
               this.hover("hex" + var2.name, "Click and type a color code like #FF0000.");
            }

            this.rect(var1, var30 - 12.0F, var4 + 5.0F, 12.0F, 12.0F, 4, var33.get().packed() | 0xFF000000);
            this.outline(var1, var30 - 12.0F, var4 + 5.0F, 12.0F, 12.0F, 4, this.pal.lineHover());
            if (var8 > 0.01F) {
               this.drawPicker(var1, var33, var3, var4, var5, var8);
            }
         } else {
            boolean var34 = var2 instanceof StringSetting || var2 instanceof ItemSetting;
            boolean var37 = this.editing == var2;
            String var39;
            if (var37) {
               var39 = MenuKit.tail(this.editBuffer, var5 * 0.52F - 14.0F, 0.74F, false) + "|";
            } else if (this.keyBinding == var2) {
               var39 = "Press a key";
            } else if (var2 instanceof BlockListSetting var41) {
               var39 = var41.get().isEmpty() ? "Pick blocks" : var41.get().size() + " blocks";
            } else {
               var39 = var2.display();
            }

            float var42 = var34
               ? Math.max(70.0F, var5 * 0.52F)
               : Math.min(var5 * 0.44F, MenuKit.width(var39, 0.74F, true) + (var2 instanceof EnumSetting ? 22.0F : 14.0F));
            float var24 = var30 - var42;
            boolean var25 = var37 && System.currentTimeMillis() < this.invalidUntil;
            float var26 = this.anim("pill", var2, var11 || var37, 14.0F);
            this.rect(var1, var24, var4 + 2.0F, var42, 18.0F, 6, var25 ? -9819600 : MenuKit.lerp(this.pal.soft(), this.pal.softHover(), var26));
            this.outline(
               var1, var24, var4 + 2.0F, var42, 18.0F, 6, var37 ? MenuKit.withAlpha(var29, 192) : MenuKit.lerp(this.pal.line(), this.pal.lineHover(), var26)
            );
            String var27 = MenuKit.fit(var39, var42 - (var2 instanceof EnumSetting ? 20.0F : 10.0F), 0.74F, !var34);
            this.text(var1, var27, var24 + 6.0F, var4 + 7.5F, 0.74F, this.pal.text(), !var34);
            if (var2 instanceof EnumSetting) {
               Icons.draw(var1, Icons.Icon.CHEVRON, Math.round(var30 - 12.0F), Math.round(var4 + 7.0F), 8, this.c(this.pal.muted()));
            }
         }

         this.hit(SettingsPane.Kind.SETTING, var3 - 4, var4, var5 + 8, var28, var2, 0);
         if (var2 instanceof ColorSetting) {
            this.hit(SettingsPane.Kind.HEX, this.hexX, var4 + 3.0F, this.hexW, 16.0F, var2, 0);
         }
      }
   }

   private void drawPicker(DrawContext var1, ColorSetting var2, int var3, float var4, int var5, float var6) {
      float var7 = this.opacity;
      this.opacity = var7 * var6;
      float[] var8 = var2.hsv();
      byte var9 = 60;
      int var10 = var3 + 4;
      int var11 = Math.round(var4 + 26.0F);
      ColorWheel.draw(var1, var10, var11, var9, var8[2], this.opacity);
      double var12 = var8[0] * Math.PI * 2.0;
      double var14 = var8[1] * (var9 / 2.0 - 1.0);
      int var16 = var10 + var9 / 2 + (int)Math.round(Math.cos(var12) * var14);
      int var17 = var11 + var9 / 2 + (int)Math.round(Math.sin(var12) * var14);
      Smooth.circle(var1, var16, var17, 4, this.c(-1));
      Smooth.circle(var1, var16, var17, 3, this.c(0xFF000000 | Color.fromHsv(var8[0], var8[1], 1.0F, 255).packed()));
      if (var6 > 0.95F) {
         this.hit(SettingsPane.Kind.WHEEL, var10, var11, var9, var9, var2, 0);
      }

      int var18 = var10 + var9 + 12;
      int var19 = var3 + var5 - 4 - var18;

      for (int var20 = 0; var20 < 2; var20++) {
         int var21 = var11 + 12 + var20 * 26;
         int var22 = var20 == 0 ? -16777216 : var2.get().packed() & 16777215;
         int var23 = 0xFF000000 | (var20 == 0 ? Color.fromHsv(var8[0], var8[1], 1.0F, 255).packed() : var2.get().packed());
         this.text(var1, var20 == 0 ? "Brightness" : "Alpha", var18, var21 - 10, 0.62F, this.pal.muted(), false);
         Smooth.horizontalGradient(var1, var18 + 3, var21, var18 + var19 - 3, var21 + 6, this.c(var22), this.c(var23));
         Smooth.rect(var1, var18, var21, 6, 6, 3, this.c(var22));
         Smooth.rect(var1, var18 + var19 - 6, var21, 6, 6, 3, this.c(var23));
         float var24 = var20 == 0 ? var8[2] : var2.get().a() / 255.0F;
         Smooth.circle(var1, var18 + Math.round(var19 * var24), var21 + 3, 5, this.c(this.pal.text()));
         if (var6 > 0.95F) {
            this.hit(var20 == 0 ? SettingsPane.Kind.BRIGHTNESS : SettingsPane.Kind.ALPHA, var18 - 4, var21 - 4, var19 + 8, 14.0F, var2, var20);
         }
      }

      this.opacity = var7;
   }

   private void drawBind(DrawContext var1, int var2, float var3, int var4, int var5, int var6) {
      boolean var7 = var5 >= var2 - 4 && var5 < var2 + var4 + 4 && var6 >= var3 && var6 < var3 + 20.0F;
      float var8 = this.anim("bindRow", this.module, var7 || this.binding, 12.0F);
      if (var8 > 0.01F) {
         this.rect(var1, var2 - 4, var3, var4 + 8, 20.0F, 7, MenuKit.alpha(this.pal.hover(), var8));
      }

      this.text(var1, "Keybind", var2, var3 + 6.0F, 0.8F, this.pal.text(), true);
      String var9 = this.binding ? "Press a key..." : MenuKit.keyName(this.module.getKey());
      float var10 = Math.min(var4 * 0.5F, MenuKit.width(var9, 0.74F, true) + 14.0F);
      int var11 = this.accent();
      this.rect(
         var1,
         var2 + var4 - var10,
         var3 + 2.0F,
         var10,
         16.0F,
         6,
         this.binding ? MenuKit.withAlpha(var11, 80) : MenuKit.lerp(this.pal.soft(), this.pal.softHover(), var8)
      );
      this.outline(var1, var2 + var4 - var10, var3 + 2.0F, var10, 16.0F, 6, this.binding ? MenuKit.withAlpha(var11, 208) : this.pal.line());
      this.text(var1, MenuKit.fit(var9, var10 - 10.0F, 0.74F, true), var2 + var4 - var10 + 7.0F, var3 + 6.5F, 0.74F, this.pal.text(), true);
      this.hit(SettingsPane.Kind.BIND, var2 - 4, var3, var4 + 8, 20.0F, this.module, 0);
      if (var7) {
         this.hover("bind", "Click, then press a key. Escape or Delete removes the bind.");
      }
   }

   private float configHeight(int var1) {
      return 368.0F
         + MenuKit.wrap("Imported configs never change Auction Sniper, Auto Sell or Panic Order, because they send commands.", var1 - 20, 0.6F, false).size()
            * 9.0F
         + 8.0F;
   }

   private void sectionHeader(DrawContext var1, String var2, int var3, float var4) {
      this.text(var1, var2, var3 + 10, var4 + 2.0F, 0.56F, this.pal.muted(), false);
   }

   private void group(DrawContext var1, int var2, float var3, int var4, float var5) {
      this.rect(var1, var2, var3, var4, var5, 10, 1025252382);
      this.rect(var1, var2, var3, var4, var5, 10, 268435455);
   }

   private float drawConfigs(DrawContext var1, int var2, float var3, int var4, int var5, int var6) {
      Module var7 = this.module;
      byte var8 = 0;
      int var9 = Theme.accent();
      int var10 = -13577896;
      int var11 = -47814;
      this.sectionHeader(var1, "MY CONFIGS", var2, var3);
      float var12 = var3 + 12.0F;
      float var13 = 26.0F;
      this.group(var1, var2, var12, var4, var13 * 5.0F);

      for (int var14 = 0; var14 < 5; var14++) {
         float var15 = var12 + var14 * var13;
         boolean var16 = var5 >= var2 && var5 < var2 + var4 && var6 >= var15 && var6 < var15 + var13;
         float var17 = this.anim("cslot", var14, var16, 12.0F);
         if (var17 > 0.01F) {
            this.rect(var1, var2 + 2, var15 + 1.0F, var4 - 4, var13 - 2.0F, 8, MenuKit.withAlpha(16777215, Math.round(18.0F * var17)));
         }

         float var18 = this.press("cslot" + var14);
         if (var18 > 0.0F) {
            this.rect(var1, var2 + 2, var15 + 1.0F, var4 - 4, var13 - 2.0F, 8, MenuKit.withAlpha(16777215, Math.round(40.0F * var18)));
         }

         boolean var19 = ConfigSlots.active() == var14;
         boolean var20 = ConfigSlots.empty(var14);
         int var21 = var19 ? var10 : (var20 ? -10263706 : var9);
         this.rect(var1, var2 + 9, var15 + 6.0F, 14.0F, 14.0F, 4, var21);
         Icons.draw(var1, var20 ? Icons.Icon.PLUS : Icons.Icon.COLUMNS, var2 + 12, Math.round(var15 + 9.0F), 8, this.c(-1));
         float var22 = var2 + 31;
         if (this.renaming && var14 == var8) {
            float var23 = Math.min(170, var4 - 90);
            this.rect(var1, var22 - 3.0F, var15 + 3.0F, var23, 12.0F, 4, 872415231);
            this.text(var1, MenuKit.tail(this.renameBuffer, var23 - 10.0F, 0.72F, false) + "|", var22, var15 + 5.0F, 0.72F, this.pal.text(), false);
         } else {
            this.text(
               var1,
               MenuKit.fit(ConfigSlots.name(var14), var4 - 110, 0.72F, false),
               var22,
               var15 + 4.5F,
               0.72F,
               var20 ? this.pal.muted() : this.pal.text(),
               false
            );
         }

         this.text(var1, MenuKit.fit(null, var4 - 110, 0.58F, false), var22, var15 + 15.5F, 0.58F, this.pal.muted(), false);
         float var44 = var2 + var4 - 12;
         if (var14 == var8) {
            int var24 = this.c(var9);
            Smooth.polyline(
               var1,
               new float[]{var44 - 9.0F, var44 - 5.5F, var44 + 1.0F},
               new float[]{var15 + 13.0F, var15 + 16.5F, var15 + 9.5F},
               new float[]{1.6F, 1.6F, 1.6F},
               new int[]{var24, var24, var24},
               3
            );
            var44 -= 18.0F;
         }

         if (var19) {
            float var45 = MenuKit.width("In use", 0.62F, false);
            this.text(var1, "In use", var44 - var45, var15 + 9.5F, 0.62F, var10, false);
         }

         if (var14 < 4) {
            this.rect(var1, var22, var15 + var13 - 1.0F, var2 + var4 - var22, 1.0F, 0, 536870911);
         }

         this.hit(SettingsPane.Kind.CONFIG_SLOT, var2, var15, var4, var13, null, var14);
         if (var16) {
            this.hover("cslot" + var14, "Tap to select this config. Double tap to rename it.");
         }
      }

      var12 += var13 * 5.0F + 14.0F;
      this.sectionHeader(var1, "IMPORT", var2, var12);
      var12 += 12.0F;
      this.group(var1, var2, var12, var4, 24.0F);
      float var31 = MenuKit.width("Import", 0.66F, true) + 20.0F;
      float var32 = var4 - var31;
      String var33 = this.codeText.length() > 60 ? this.codeText.length() + " characters pasted" : MenuKit.tail(this.codeText, var32 - 20.0F, 0.66F, false);
      this.text(
         var1,
         this.codeText.isEmpty() ? MenuKit.fit("Paste a code, or leave empty to use the clipboard", var32 - 20.0F, 0.66F, false) : var33,
         var2 + 10,
         var12 + 8.0F,
         0.66F,
         this.codeText.isEmpty() ? this.pal.muted() : this.pal.text(),
         false
      );
      if (this.typingCode) {
         float var34 = (float)(0.5 + 0.5 * Math.cos(System.currentTimeMillis() / 530.0 * Math.PI));
         float var36 = var2 + 11 + (this.codeText.isEmpty() ? 0.0F : MenuKit.width(var33, 0.66F, false));
         this.rect(var1, var36, var12 + 6.0F, 1.0F, 11.0F, 0, MenuKit.withAlpha(var9, Math.round(255.0F * var34)));
      }

      this.hit(SettingsPane.Kind.CONFIG_CODE, var2, var12, var32, 24.0F, null, 0);
      this.actionText(var1, "Import", var2 + var32, var12, var31, 24.0F, 5, var9, true, var5, var6);
      var12 += 38.0F;
      this.sectionHeader(var1, "ACTIONS", var2, var12);
      var12 += 12.0F;
      float var35 = 22.0F;
      this.group(var1, var2, var12, var4, var35 * 5.0F);
      boolean var37 = false;
      String[] var38 = new String[]{
         "Save to This Config", "Load This Config", "Share Code", this.renaming ? "Done Renaming" : "Rename", var37 ? "Tap Again to Delete" : "Delete Config"
      };
      int[] var39 = new int[]{0, 1, 2, 3, 4};

      for (int var40 = 0; var40 < 5; var40++) {
         float var42 = var12 + var40 * var35;
         this.actionText(var1, var38[var40], var2, var42, var4, var35, var39[var40], var40 == 4 ? var11 : var9, false, var5, var6);
         if (var40 < 4) {
            this.rect(var1, var2 + 10, var42 + var35 - 1.0F, var4 - 10, 1.0F, 0, 536870911);
         }
      }

      var12 += var35 * 5.0F + 12.0F;
      this.drawSetting(var1, null, var2, var12, var4, var5, var6);
      var12 += 26.0F;

      for (String var43 : MenuKit.wrap(
         "Imported configs never change Auction Sniper, Auto Sell or Panic Order, because they send commands.", var4 - 20, 0.6F, false
      )) {
         this.text(var1, var43, var2 + 10, var12, 0.6F, this.pal.faint(), false);
         var12 += 9.0F;
      }

      return var12 + 8.0F;
   }

   private void actionText(
      DrawContext var1, String var2, float var3, float var4, float var5, float var6, int var7, int var8, boolean var9, int var10, int var11
   ) {
      boolean var12 = var10 >= var3 && var10 < var3 + var5 && var11 >= var4 && var11 < var4 + var6;
      float var13 = this.anim("caction", var7, var12, 12.0F);
      if (var13 > 0.01F) {
         this.rect(var1, var3 + 2.0F, var4 + 1.0F, var5 - 4.0F, var6 - 2.0F, 8, MenuKit.withAlpha(16777215, Math.round(16.0F * var13)));
      }

      float var14 = this.press("caction" + var7);
      if (var14 > 0.0F) {
         this.rect(var1, var3 + 2.0F, var4 + 1.0F, var5 - 4.0F, var6 - 2.0F, 8, MenuKit.withAlpha(16777215, Math.round(40.0F * var14)));
      }

      String var15 = MenuKit.fit(var2, var5 - 16.0F, 0.68F, var9);
      float var16 = MenuKit.width(var15, 0.68F, var9);
      float var17 = var9 ? var3 + (var5 - var16) / 2.0F : var3 + 10.0F;
      this.text(var1, var15, var17, var4 + (var6 - 7.0F) / 2.0F, 0.68F, MenuKit.lerp(var8, -1, 0.25F * var13), var9);
      this.hit(SettingsPane.Kind.CONFIG_ACTION, var3, var4, var5, var6, null, var7);
      if (var12) {
         this.hover("caction" + var7, (String)((Object[])null)[var7]);
      }
   }

   private void configButton(DrawContext var1, String var2, float var3, float var4, float var5, float var6, int var7, int var8, int var9) {
      boolean var10 = var8 >= var3 && var8 < var3 + var5 && var9 >= var4 && var9 < var4 + var6;
      float var11 = this.anim("caction", var7, var10, 12.0F);
      Module var12 = this.module;
      boolean var13 = var7 == 4 && false;
      boolean var14 = var7 == 1;
      int var15 = this.accent();
      int var16 = var13 ? -47814 : (var14 ? var15 : MenuKit.lerp(this.pal.soft(), this.pal.softHover(), var11));
      this.rect(var1, var3, var4, var5, var6, 7, var16);
      if ((var13 || var14) && var11 > 0.01F) {
         this.rect(var1, var3, var4, var5, var6, 7, MenuKit.withAlpha(16777215, Math.round(36.0F * var11)));
      }

      float var17 = this.press("caction" + var7);
      if (var17 > 0.0F) {
         this.rect(var1, var3, var4, var5, var6, 7, MenuKit.withAlpha(16777215, Math.round(50.0F * var17)));
      }

      String var18 = MenuKit.fit(var13 ? "Sure?" : var2, var5 - 6.0F, 0.62F, true);
      MenuKit.centered(
         var1, var18, var3 + var5 / 2.0F, var4 + (var6 - 6.0F) / 2.0F, 0.62F, this.c(!var14 && !var13 ? (var7 == 4 ? -47814 : this.pal.text()) : -1), true
      );
      this.hit(SettingsPane.Kind.CONFIG_ACTION, var3, var4, var5, var6, null, var7);
      if (var10) {
         this.hover("caction" + var7, (String)((Object[])null)[var7]);
      }
   }

   private void startRename() {
      this.renaming = true;
      this.renameBuffer = ConfigSlots.name(0);
      this.typingCode = false;
   }

   private void commitRename() {
      this.renaming = false;
      Module var2 = this.module;
      if (false) {
         Module var1 = var2;
      }
   }

   private void configAction(int var1) {
      Module var3 = this.module;
      if (false) {
         Module var2 = var3;
         if (var1 == 3) {
            if (this.renaming) {
               this.commitRename();
            } else {
               this.startRename();
            }
         } else {
            if (var1 == 5) {
               this.codeText = "";
               this.typingCode = false;
            }

            SoberClient.CONFIG.save();
         }
      }
   }

   void commit() {
      if (this.editing != null) {
         this.commitEdit();
      }

      if (this.renaming) {
         this.commitRename();
      }

      this.binding = false;
      this.keyBinding = null;
      this.typingCode = false;
      this.dragging = null;
   }

   private void commitEdit() {
      if (this.editing instanceof ItemSetting var1) {
         if (!var1.setFromId(this.editBuffer)) {
            this.invalidUntil = System.currentTimeMillis() + 600L;
            this.editing = null;
            return;
         }
      } else if (this.editing instanceof StringSetting var2) {
         var2.set(this.editBuffer.trim());
      } else if (this.editing instanceof ColorSetting var3 && !var3.setHex(this.editBuffer)) {
         this.invalidSetting = var3;
         this.invalidUntil = System.currentTimeMillis() + 600L;
      }

      this.editing = null;
      SoberClient.CONFIG.save();
   }

   boolean click(double var1, double var3, int var5, boolean var6) {
      if (this.module instanceof ConfigPanel) {
         return ConfigPanel.click(var1, var3, var5, var6);
      } else {
         SettingsPane.Hit var7 = this.contains(var1, var3) ? this.hitAt(var1, var3) : null;
         if (this.editing != null && (var7 == null || var7.target() != this.editing)) {
            this.commitEdit();
         }

         if (this.binding && (var7 == null || var7.kind() != SettingsPane.Kind.BIND)) {
            this.binding = false;
         }

         if (this.keyBinding != null && (var7 == null || var7.target() != this.keyBinding)) {
            this.keyBinding = null;
         }

         if (this.renaming && (var7 == null || var7.kind() != SettingsPane.Kind.CONFIG_ACTION || var7.index() != 3)) {
            this.commitRename();
         }

         if (var7 == null || var7.kind() != SettingsPane.Kind.CONFIG_CODE) {
            this.typingCode = false;
         }

         if (!this.contains(var1, var3)) {
            return false;
         } else if (var7 == null) {
            return true;
         } else {
            switch (var7.kind()) {
               case SETTING:
                  this.clickSetting(var7, var1, var5);
                  break;
               case HEX:
                  ColorSetting var8 = (ColorSetting)var7.target();
                  if (var5 == 1) {
                     var8.reset();
                     this.editing = null;
                     SoberClient.CONFIG.save();
                  } else if (this.editing != var8) {
                     this.editing = var8;
                     this.editBuffer = var8.display();
                  }

                  UiSounds.click();
                  break;
               case PRESET:
                  MenuKit.selectPreset((Module)var7.target(), var7.index());
                  UiSounds.click();
                  SoberClient.CONFIG.save();
                  break;
               case STATUS:
                  this.pressedAt.put("status" + var7.index(), System.nanoTime());
                  UiSounds.click();
                  MenuKit.openLink((String)var7.target());
                  break;
               case BIND:
                  this.binding = !this.binding;
                  UiSounds.click();
                  break;
               case WHEEL:
               case BRIGHTNESS:
               case ALPHA:
                  this.dragging = var7;
                  this.updateDrag(var7, var1, var3);
                  break;
               case CONFIG_SLOT:
                  var7.index();
                  this.pressedAt.put("cslot" + var7.index(), System.nanoTime());
                  UiSounds.click();
                  if (var6) {
                     this.startRename();
                  }

                  SoberClient.CONFIG.save();
                  break;
               case CONFIG_ACTION:
                  this.pressedAt.put("caction" + var7.index(), System.nanoTime());
                  UiSounds.click();
                  this.configAction(var7.index());
                  break;
               case CONFIG_CODE:
                  this.typingCode = true;
            }

            return true;
         }
      }
   }

   private void clickSetting(SettingsPane.Hit var1, double var2, int var4) {
      Setting var5 = (Setting)var1.target();
      this.pressedAt.put(var5, System.nanoTime());
      if (var5 instanceof BoolSetting var6) {
         var6.toggle();
         UiSounds.toggle(var6.get());
      } else if (var5 instanceof IntSetting) {
         this.dragging = var1;
         this.updateDrag(var1, var2, 0.0);
      } else if (var5 instanceof EnumSetting var7) {
         var7.cycle(var4 != 1);
         UiSounds.click();
      } else if (var5 instanceof ColorSetting var8) {
         if (!OPEN_COLORS.remove(var8)) {
            OPEN_COLORS.add(var8);
         }

         UiSounds.click();
      } else {
         if (var5 instanceof BlockListSetting var12) {
            UiSounds.click();
            this.client.setScreen(new BlockPickerScreen(this.host, var12));
            return;
         }

         if (var5 instanceof ItemSetting var9) {
            if (var4 == 1) {
               var9.reset();
               this.editing = null;
            } else {
               this.editing = var9;
               this.editBuffer = var9.id();
            }
         } else if (var5 instanceof KeySetting var10) {
            if (var4 == 1) {
               var10.bind(-1);
               this.keyBinding = null;
            } else {
               this.keyBinding = this.keyBinding == var10 ? null : var10;
            }

            UiSounds.click();
         } else if (var5 instanceof StringSetting var11) {
            if (var4 == 1) {
               var11.set("");
               this.editing = null;
            } else {
               this.editing = var11;
               this.editBuffer = var11.get();
            }
         }
      }

      SoberClient.CONFIG.save();
   }

   private void updateDrag(SettingsPane.Hit var1, double var2, double var4) {
      if (var1.target() instanceof IntSetting var6) {
         float var12 = var1.x() + 4.0F;
         float var9 = var1.w() - 8.0F;
         double var10 = Math.max(0.0, Math.min(1.0, (var2 - var12) / var9));
         var6.set((int)Math.round(var6.min + var10 * (var6.max - var6.min)));
      } else if (var1.target() instanceof ColorSetting var7) {
         if (var1.kind() == SettingsPane.Kind.WHEEL) {
            float[] var14 = ColorWheel.pick(var2, var4, Math.round(var1.x()), Math.round(var1.y()), Math.round(var1.w()));
            float var16 = var7.hsv()[2];
            var7.setHsv(var14[0], var14[1], var16 < 0.05F ? 1.0F : var16);
         } else {
            double var15 = Math.max(0.0, Math.min(1.0, (var2 - (var1.x() + 4.0F)) / (var1.w() - 8.0F)));
            if (var1.kind() == SettingsPane.Kind.BRIGHTNESS) {
               float[] var17 = var7.hsv();
               var7.setHsv(var17[0], var17[1], (float)var15);
            } else {
               var7.setAlpha((int)Math.round(var15 * 255.0));
            }
         }
      }
   }

   boolean drag(double var1, double var3) {
      if (this.dragging == null) {
         return false;
      } else {
         this.updateDrag(this.dragging, var1, var3);
         return true;
      }
   }

   boolean release() {
      if (this.dragging == null) {
         return false;
      } else {
         this.dragging = null;
         SoberClient.CONFIG.save();
         return true;
      }
   }

   boolean scroll(double var1, double var3, double var5, boolean var7, boolean var8) {
      if (this.contains(var1, var3) && this.module != null) {
         int var9 = var5 > 0.0 ? 1 : -1;
         SettingsPane.Hit var10 = this.hitAt(var1, var3);
         if (var7 && var10 != null && var10.target() instanceof IntSetting var11) {
            var11.set(var11.get() + var9 * (var8 ? 10 : 1));
            return true;
         } else {
            this.scrollTarget = Math.max(0.0F, Math.min(Math.max(0.0F, this.content - this.view), this.scrollTarget - var9 * 34.0F));
            return true;
         }
      } else {
         return false;
      }
   }

   boolean key(dev.sober.compat.TeclaInput var1) {
      if (this.module instanceof ConfigPanel) {
         return ConfigPanel.key(var1);
      } else {
         int var2 = var1.comp_4795();
         if (this.binding && this.module != null) {
            this.module.setKey(var2 != 256 && var2 != 259 && var2 != 261 ? var2 : -1);
            UiSounds.keybind(this.module.getKey() >= 0);
            this.binding = false;
            this.swallowUntil = System.currentTimeMillis() + 150L;
            SoberClient.CONFIG.save();
            return true;
         } else if (this.keyBinding == null) {
            if (this.renaming) {
               switch (var2) {
                  case 86:
                     if (var1.method_75377()) {
                        String var4 = this.renameBuffer + this.client.keyboard.getClipboard().replace("\n", "").replace("\r", "");
                        this.renameBuffer = var4.length() > 32 ? var4.substring(0, 32) : var4;
                     }
                     break;
                  case 256:
                     this.renaming = false;
                     break;
                  case 257:
                  case 335:
                     this.commitRename();
                     break;
                  case 259:
                     if (!this.renameBuffer.isEmpty()) {
                        this.renameBuffer = this.renameBuffer.substring(0, this.renameBuffer.length() - 1);
                     }
               }

               return true;
            } else if (this.typingCode) {
               switch (var2) {
                  case 86:
                     if (var1.method_75377()) {
                        String var3 = this.codeText + this.client.keyboard.getClipboard().replace("\r", "").replace('\n', ' ').replace('\t', ' ');
                        this.codeText = var3.length() > 200000 ? var3.substring(0, 200000) : var3;
                     }
                     break;
                  case 256:
                     this.typingCode = false;
                     break;
                  case 257:
                  case 335:
                     this.configAction(5);
                     break;
                  case 259:
                     if (!this.codeText.isEmpty()) {
                        this.codeText = this.codeText.substring(0, this.codeText.length() - 1);
                     }
               }

               return true;
            } else if (this.editing != null) {
               switch (var2) {
                  case 86:
                     if (var1.method_75377()) {
                        this.editBuffer = this.editBuffer + this.client.keyboard.getClipboard().replace("\n", "").replace("\r", "");
                     }
                     break;
                  case 256:
                  case 257:
                  case 335:
                     this.commitEdit();
                     break;
                  case 259:
                     if (!this.editBuffer.isEmpty()) {
                        this.editBuffer = this.editBuffer.substring(0, this.editBuffer.length() - 1);
                     }
               }

               return true;
            } else {
               return false;
            }
         } else {
            if (var2 != 256) {
               this.keyBinding.bind(var2 != 259 && var2 != 261 ? var2 : -1);
            }

            UiSounds.keybind(this.keyBinding.get() >= 0);
            this.keyBinding = null;
            this.swallowUntil = System.currentTimeMillis() + 150L;
            SoberClient.CONFIG.save();
            return true;
         }
      }
   }

   boolean typed(dev.sober.compat.CaractereInput var1) {
      if (this.module instanceof ConfigPanel) {
         return ConfigPanel.typed(var1);
      } else if (System.currentTimeMillis() < this.swallowUntil) {
         this.swallowUntil = 0L;
         return true;
      } else if (this.renaming) {
         if (this.renameBuffer.length() < 32) {
            this.renameBuffer = this.renameBuffer + var1.method_74226();
         }

         return true;
      } else if (this.typingCode) {
         if (this.codeText.length() < 200000) {
            this.codeText = this.codeText + var1.method_74226();
         }

         return true;
      } else if (this.editing != null) {
         String var2 = var1.method_74226();
         if (this.editing instanceof ColorSetting) {
            if (this.editBuffer.length() < 9 && var2.matches("[#0-9a-fA-FxX]")) {
               this.editBuffer = this.editBuffer + var2.toUpperCase(Locale.ROOT);
            }
         } else if (this.editBuffer.length() < 100) {
            this.editBuffer = this.editBuffer + var2;
         }

         return true;
      } else {
         return this.binding || this.keyBinding != null;
      }
   }

   private record Hit(SettingsPane.Kind kind, float x, float y, float w, float h, Object target, int index) {
      boolean contains(double var1, double var3) {
         return var1 >= this.x && var3 >= this.y && var1 < this.x + this.w && var3 < this.y + this.h;
      }
   }

   private record Key(String tag, Object target) {
   }

   private static enum Kind {
      SETTING,
      HEX,
      PRESET,
      STATUS,
      BIND,
      WHEEL,
      BRIGHTNESS,
      ALPHA,
      CONFIG_SLOT,
      CONFIG_ACTION,
      CONFIG_CODE;
   }

   record Palette(
      boolean dark,
      int text,
      int muted,
      int faint,
      int soft,
      int softHover,
      int line,
      int lineHover,
      int track,
      int hover,
      int knob,
      int toggleOff,
      int toggleOn,
      boolean glow,
      int accent
   ) {
   }
}
