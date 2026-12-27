package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.Setting;
import dusk.bridge.Addons;
import dusk.gifts.PackLoot;
import dusk.gifts.Packs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class PanelScreen extends Screen {
   private static final ExactImage WORDMARK = new ExactImage("textures/brand/lockup.png");
   private static final Category[] SIDEBAR = new Category[]{
      Category.COMBAT, Category.MOVEMENT, Category.BASE_FINDING, Category.DONUT, Category.VISUALS, Category.EMODES, Category.CLIENT, Category.PACKS
   };
   private static final int TOP_H = 30;
   private static final int CARD_H = 26;
   private static final int GAP = 5;
   private static final int SEARCH_W = 170;
   private static final int FOOTER_H = 16;
   private static final int MIN_W = 380;
   private static final int MIN_H = 250;
   private static final int GRIP = 12;
   private static final String HINT = "Left click toggles  ·  Right click opens settings  ·  Middle click binds a key";
   private static final float NAME_EM = 7.6F;
   private static final float SMALL_EM = 6.4F;
   private static final float TAB_EM = 7.2F;
   private static final SettingsPane.Palette PALETTE = new SettingsPane.Palette(
      true, -1, -1712591883, 1307306997, 536870911, 872415231, 654311423, 1207959551, 1551399040, 352321535, -1, 1551399040, -13318311, false, -16087809
   );
   private static PanelScreen.Tab tab = PanelScreen.Tab.MODULES;
   private static Category category = Category.VISUALS;
   private static boolean acUnlocked;
   private final List<PanelScreen.Hit> hits = new ArrayList<>();
   private final Map<PanelScreen.Key, Float> animations = new HashMap<>();
   private final SettingsPane pane = new SettingsPane(this);
   private final SkinTab skins = new SkinTab();
   private Module selected;
   private Module binding;
   private String search = "";
   private float scroll;
   private float scrollTarget;
   private float content;
   private float view;
   private long lastFrame = System.nanoTime();
   private long swallowUntil;
   private float delta;
   private float open;
   private float alpha;
   private boolean closing;
   private int wx;
   private int wy;
   private int ww;
   private int wh;
   private int gridX;
   private int gridY;
   private int gridW;
   private int gridH;
   private float z = 1.0F;
   private int vw;
   private int vh;
   private boolean resizing;
   private double resizeX;
   private double resizeY;
   private int resizeW;
   private int resizeH;
   private String tooltip;
   private float tabPillX = -1.0F;
   private float tabPillW;
   private float catPill = -1.0F;
   private String listKey = "";
   private long listTime = System.nanoTime();
   private static final int BLUE = -16087809;
   private static final int GREEN = -13318311;
   private static final int LABEL2 = -1712591883;
   private static final int LABEL3 = 1307306997;
   private static final int SWITCH_OFF = 1551399040;
   private static final String SEMI = "inter-bold.ttf";
   private static final String MED = "inter-regular.ttf";
   private static final String BOLD = "inter-bold.ttf";
   private static final String REG = "inter-regular.ttf";
   private static final int SIDE_X = 8;
   private static final int SIDE_PANEL_W = 138;
   private static final int SIDE_PILL_W = 122;
   private static final int CONTENT_X = 160;
   private static final int RIGHT = 14;
   private static final int BAR_Y = 13;
   private static final int BAR_H = 24;
   private static final int LIST_TOP = 70;
   private static final int ROW = 24;
   private static final ExactImage MARK = new ExactImage("textures/brand/sc_mark.png");

   public PanelScreen() {
      super(Text.literal("SoberClient"));
      this.pane.palette(PALETTE);
   }

   private static MenuOptions options() {
      return SoberClient.MODULES.get(MenuOptions.class);
   }

   public void openSettings(Module var1) {
      tab = PanelScreen.Tab.MODULES;
      this.selected = var1;
      this.pane.show(var1);
   }

   public static PanelScreen openSkins() {
      PanelScreen var0 = new PanelScreen();
      var0.switchTab(PanelScreen.Tab.SKINS);
      return var0;
   }

   public void openConfigsTab() {
      this.switchTab(PanelScreen.Tab.CONFIGS);
   }

   public void openSettingsTab() {
      this.switchTab(PanelScreen.Tab.SETTINGS);
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Override
   protected void init() {
      this.layout();
      if (tab != PanelScreen.Tab.MODULES) {
         this.pane.show(tabModule(tab));
      } else if (this.selected != null) {
         this.pane.show(this.selected);
      }
   }

   private void layout() {
      MenuOptions var1 = options();
      float var2 = Math.max(0.5F, Math.min(this.width / 538.0F, this.height / 258.0F));
      Math.max(0.5F, Math.min(var1.panelScale.get().intValue() / 100.0F, var2));
      this.z = Silver.scale(this.width, this.height);
      this.vw = Math.round(this.width / this.z);
      this.vh = Math.round(this.height / this.z);
      this.ww = Math.min(Math.clamp((long)Math.round(this.vw * var1.panelWidth.get() / 100.0F), Math.min(530, this.vw - 8), this.vw - 8), 560);
      this.wh = Math.min(Math.clamp((long)Math.round(this.vh * var1.panelHeight.get() / 100.0F), Math.min(250, this.vh - 8), this.vh - 8), 252);
      this.wx = (this.vw - this.ww) / 2;
      this.wy = (this.vh - this.wh) / 2;
   }

   @Override
   public void close() {
      if (!this.closing) {
         this.pane.commit();
         this.binding = null;
         this.closing = true;
         UiSounds.close();
      }
   }

   @Override
   public void removed() {
      SoberClient.CONFIG.save();
   }

   private static Module tabModule(PanelScreen.Tab var0) {
      if (var0 == PanelScreen.Tab.CONFIGS) {
         return ConfigPanel.INSTANCE;
      } else {
         return (Module)(switch (var0) {
            case HUD -> (Module)SoberClient.MODULES.get(Module.class);
            case CONFIGS -> (Module)SoberClient.MODULES.get(Module.class);
            case SETTINGS -> (MenuOptions)SoberClient.MODULES.get(MenuOptions.class);
            default -> null;
         });
      }
   }

   private void switchTab(PanelScreen.Tab var1) {
      ConfigPanel.reset();
      Packs.reset();
      tab = var1;
      this.selected = null;
      this.binding = null;
      this.scrollTarget = 0.0F;
      this.scroll = 0.0F;
      this.pane.show(tabModule(var1));
      if (var1 == PanelScreen.Tab.SKINS) {
         this.skins.reset();
      }
   }

   private float anim(String var1, Object var2, boolean var3, float var4) {
      PanelScreen.Key var5 = new PanelScreen.Key(var1, var2);
      float var6 = MenuKit.approach(this.animations.getOrDefault(var5, var3 ? 1.0F : 0.0F), var3 ? 1.0F : 0.0F, var4, this.delta);
      this.animations.put(var5, var6);
      return var6;
   }

   private int c(int var1) {
      return MenuKit.alpha(var1, this.alpha);
   }

   private void text(DrawContext var1, String var2, String var3, float var4, float var5, float var6, int var7) {
      CrispText.draw(var1, var2, var3, var4, var5, var6, 0.0F, this.c(var7));
   }

   private static float width(String var0, String var1, float var2) {
      return CrispText.width(var0, var1, var2, 0.0F);
   }

   private static String fit(String var0, String var1, float var2, float var3) {
      if (var0 != null && !(var2 < 8.0F)) {
         if (width(var0, var1, var3) <= var2) {
            return var0;
         } else {
            String var4 = var0;

            while (var4.length() > 1 && width(var4 + "...", var1, var3) > var2) {
               var4 = var4.substring(0, var4.length() - 1);
            }

            return var4.stripTrailing() + "...";
         }
      } else {
         return "";
      }
   }

   private void hit(String var1, float var2, float var3, float var4, float var5, Object var6) {
      this.hits.add(new PanelScreen.Hit(var1, var2, var3, var4, var5, var6));
   }

   private void toggle(DrawContext var1, float var2, float var3, float var4) {
      int var5 = Math.round(var2);
      int var6 = Math.round(var3);
      Smooth.rect(var1, var5, var6, 24, 14, 7, this.c(MenuKit.lerp(1551399040, -16152577, var4)));
      int var7 = var5 + 1 + Math.round(10.0F * var4);
      Smooth.shadow(var1, var7, var6 + 1, 12, 12, 6, 2, 1, this.c(1711276032));
      Smooth.rect(var1, var7, var6 + 1, 12, 12, 6, this.c(-1));
   }

   private void chevron(DrawContext var1, float var2, float var3, int var4) {
      int var5 = this.c(var4);
      Smooth.polyline(
         var1,
         new float[]{var2 - 2.0F, var2 + 2.0F, var2 - 2.0F},
         new float[]{var3 - 4.0F, var3, var3 + 4.0F},
         new float[]{1.4F, 1.4F, 1.4F},
         new int[]{var5, var5, var5},
         3
      );
   }

   private static boolean hasSettings(Module var0) {
      if (MenuKit.opensMenu(var0)) {
         return true;
      } else {
         for (Setting var2 : var0.getSettings()) {
            if (var2.isVisible()) {
               return true;
            }
         }

         return false;
      }
   }

   private void soft(DrawContext var1, int var2, int var3, int var4, int var5, int var6, float var7) {
      Smooth.rect(var1, var2, var3, var4, var5, var6, this.c(MenuKit.lerp(1031305344, 1551399040, var7)));
   }

   private void glassButton(DrawContext var1, int var2, int var3, int var4, int var5, float var6) {
      Smooth.frost(var1, var2, var3, var4, var5, var5 / 2, this.alpha, 872415231);
      this.rim(var1, var2, var3, var4, var5, var5 / 2);
      if (var6 > 0.01F) {
         Smooth.rect(var1, var2, var3, var4, var5, var5 / 2, this.c(MenuKit.withAlpha(16777215, Math.round(22.0F * var6))));
      }
   }

   private static int active(Category var0) {
      int var1 = 0;

      for (Module var3 : SoberClient.MODULES.all()) {
         if (Addons.belongs(var3, var0) && var3.isActive()) {
            var1++;
         }
      }

      return var1;
   }

   private void lock(DrawContext var1, float var2, float var3, float var4, int var5) {
      int var6 = Math.round(var4);
      int var7 = Math.round(var4 * 0.68F);
      int var8 = Math.round(var2 - var6 / 2.0F);
      int var9 = Math.round(var3 - var7 / 2.0F + var4 * 0.2F);
      Smooth.rect(var1, var8, var9, var6, var7, 1, this.c(var5));
      byte var10 = 11;
      float var11 = var4 * 0.3F;
      float var12 = var9 - 0.5F;
      float[] var13 = new float[var10 + 2];
      float[] var14 = new float[var10 + 2];
      float[] var15 = new float[var10 + 2];
      int[] var16 = new int[var10 + 2];
      var13[0] = var2 - var11;
      var14[0] = var9 + 1.0F;

      for (int var17 = 0; var17 < var10; var17++) {
         double var18 = Math.PI + Math.PI * var17 / (var10 - 1);
         var13[var17 + 1] = var2 + (float)Math.cos(var18) * var11;
         var14[var17 + 1] = var12 + (float)Math.sin(var18) * var11;
      }

      var13[var10 + 1] = var2 + var11;
      var14[var10 + 1] = var9 + 1.0F;

      for (int var20 = 0; var20 < var10 + 2; var20++) {
         var15[var20] = Math.max(1.0F, var4 * 0.14F);
         var16[var20] = this.c(var5);
      }

      Smooth.polyline(var1, var13, var14, var15, var16, var10 + 2);
   }

   @Override
   public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
      if (this.client.world == null) {
         Silver.landscape(context, this.width, this.height, 1.0F);
      } else {
         context.fill(0, 0, this.width, this.height, MenuKit.withAlpha(0, Math.round(0.0F * this.alpha)));
      }
   }

   private void rim(DrawContext var1, int var2, int var3, int var4, int var5, int var6) {
      Smooth.outline(var1, var2, var3, var4, var5, var6, this.c(570425343));
      int var7 = var2 + var4 / 2;
      int var8 = Math.max(2, var6);
      if (var4 > var8 * 2 + 4) {
         Smooth.horizontalGradient(var1, var2 + var8, var3, var7, var3 + 1, this.c(16777215), this.c(1728053247));
         Smooth.horizontalGradient(var1, var7, var3, var2 + var4 - var8, var3 + 1, this.c(1728053247), this.c(16777215));
      }
   }

   private static int tileColor(Category var0) {
      return switch (var0) {
         case COMBAT -> -47814;
         case MOVEMENT -> -24822;
         case BASE_FINDING -> Theme.accent();
         case DONUT -> -51361;
         case VISUALS -> -4236558;
         case CLIENT -> -7434605;
         default -> -13577896;
      };
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      LivePalette.restore();
      Packs.reset();
      long var5 = System.nanoTime();
      this.delta = Math.min(0.06F, (float)(var5 - this.lastFrame) / 1.0E9F);
      this.lastFrame = var5;
      this.open = MenuKit.approach(this.open, this.closing ? 0.0F : 1.0F, this.closing ? 11.0F : 6.5F, this.delta);
      if (this.closing && this.open < 0.03F) {
         this.client.setScreen(null);
      } else {
         this.alpha = 1.0F - (float)Math.pow(1.0F - this.open, 3.0);
         super.render(context, mouseX, mouseY, delta);
         this.hits.clear();
         this.tooltip = null;
         this.layout();
         dev.sober.compat.Matriz2D.of(context).pushMatrix();
         dev.sober.compat.Matriz2D.of(context).scale(this.z, this.z);
         float var7 = this.open - 1.0F;
         float var8 = this.closing ? this.open : 1.0F + 2.1F * var7 * var7 * var7 + 1.1F * var7 * var7;
         float var9 = 0.9F + 0.1F * var8;
         float var10 = this.wx + this.ww / 2.0F;
         float var11 = this.wy + this.wh / 2.0F;
         dev.sober.compat.Matriz2D.of(context).translate(var10, var11);
         dev.sober.compat.Matriz2D.of(context).scale(var9, var9);
         dev.sober.compat.Matriz2D.of(context).translate(-var10, -var11);
         int var12 = Math.round(mouseX / this.z);
         int var13 = Math.round(mouseY / this.z);
         byte var14 = 28;
         Smooth.shadow(context, this.wx, this.wy, this.ww, this.wh, var14, 22, 8, this.c(-1728053248));
         Smooth.frost(context, this.wx, this.wy, this.ww, this.wh, var14, this.alpha, 1880495642);
         LivePalette.glass(context, this.wx, this.wy, this.ww, this.wh, this.alpha);
         Smooth.rect(context, this.wx, this.wy, this.ww, this.wh, var14, this.c(184549375));
         this.rim(context, this.wx, this.wy, this.ww, this.wh, var14);
         if (tab == PanelScreen.Tab.MODULES) {
            this.drawSidebar(context, var12, var13);
         }

         this.drawTop(context, var12, var13);
         if (tab == PanelScreen.Tab.MODULES) {
            this.drawModules(context, var12, var13);
         } else if (tab == PanelScreen.Tab.SKINS) {
            this.skins.render(context, this.wx + 1, this.wy + 46, this.ww - 2, this.wh - 47, var12, var13, this.alpha, this.delta, this.z);
         } else {
            this.drawTabSettings(context, var12, var13);
         }

         this.drawGrip(context, var12, var13);
         String var15 = this.pane.tooltip();
         if (var15 == null || var15.isEmpty()) {
            var15 = this.tooltip;
         }

         if (var15 != null && !var15.isEmpty()) {
            MenuKit.tooltip(context, var15, var12, var13, this.vw, this.vh, this.alpha);
         }

         dev.sober.compat.Matriz2D.of(context).popMatrix();
      }
   }

   private boolean overGrip(double var1, double var3) {
      return var1 >= this.wx + this.ww - 12 && var1 < this.wx + this.ww + 2 && var3 >= this.wy + this.wh - 12 && var3 < this.wy + this.wh + 2;
   }

   private void drawGrip(DrawContext var1, int var2, int var3) {
      float var4 = this.anim("grip", this, this.resizing || this.overGrip(var2, var3), 8.0F);
      int var5 = this.c(MenuKit.lerp(-10724252, -723723, var4));
      float var6 = this.wx + this.ww - 3.0F;
      float var7 = this.wy + this.wh - 3.0F;

      for (int var8 = 0; var8 < 3; var8++) {
         float var9 = 3.0F + var8 * 3.0F;
         Smooth.polyline(var1, new float[]{var6 - var9, var6}, new float[]{var7, var7 - var9}, new float[]{1.0F, 1.0F}, new int[]{var5, var5}, 2);
      }

      if (this.overGrip(var2, var3) && !this.resizing) {
         this.tooltip = "Drag to resize";
      }
   }

   private List<PanelScreen.Tab> topTabs() {
      ArrayList var1 = new ArrayList();

      for (PanelScreen.Tab var5 : (PanelScreen.Tab[])LivePalette.tabs(PanelScreen.Tab.values())) {
         var1.add(var5);
      }

      return var1;
   }

   private int contentLeft() {
      return tab == PanelScreen.Tab.MODULES ? this.wx + 160 : this.wx + 18;
   }

   private void drawTop(DrawContext var1, int var2, int var3) {
      List var4 = this.topTabs();
      float var5 = this.contentLeft();
      float var6 = this.wy + 13;
      float var7 = 0.0F;

      for (PanelScreen.Tab var9 : (Iterable<PanelScreen.Tab>)(Iterable)var4) {
         var7 += width(var9.label, "inter-bold.ttf", 7.0F);
      }

      float var22 = this.wx + this.ww - 14 - 24 - 8.0F - var5;
      float var23 = Math.max(10.0F, Math.min(22.0F, (var22 - 6.0F - var7) / Math.max(1, var4.size())));
      float var10 = 6.0F;
      float var11 = var5 + 3.0F;
      float var12 = 0.0F;

      for (PanelScreen.Tab var14 : (Iterable<PanelScreen.Tab>)(Iterable)var4) {
         float var15 = width(var14.label, "inter-bold.ttf", 7.0F) + var23;
         if (var14 == tab) {
            var11 = var5 + var10 - 3.0F;
            var12 = var15;
         }

         var10 += var15;
      }

      Smooth.rect(var1, Math.round(var5), Math.round(var6), Math.round(var10), 24, 12, this.c(536870911));
      this.rim(var1, Math.round(var5), Math.round(var6), Math.round(var10), 24, 12);
      if (this.tabPillX < 0.0F) {
         this.tabPillX = var11;
         this.tabPillW = var12;
      }

      this.tabPillX = MenuKit.approach(this.tabPillX, var11, 13.0F, this.delta);
      this.tabPillW = MenuKit.approach(this.tabPillW, var12, 13.0F, this.delta);
      if (this.tabPillW > 1.0F) {
         int var24 = Math.round(this.tabPillX);
         int var26 = Math.round(this.tabPillW);
         Smooth.rect(var1, var24, Math.round(var6 + 3.0F), var26, 18, 9, this.c(452984831));
      }

      float var25 = var5 + 3.0F;

      for (PanelScreen.Tab var29 : (Iterable<PanelScreen.Tab>)(Iterable)var4) {
         float var16 = width(var29.label, "inter-bold.ttf", 7.0F) + var23;
         boolean var17 = var2 >= var25 && var2 < var25 + var16 && var3 >= var6 && var3 < var6 + 24.0F;
         float var18 = this.anim("tabOn", var29, var29 == tab, 8.0F);
         float var19 = this.anim("tab", var29, var17, 8.0F);
         String var20 = var29 == tab ? "inter-bold.ttf" : "inter-regular.ttf";
         float var21 = width(var29.label, var20, 7.0F);
         this.text(var1, var29.label, var20, var25 + (var16 - var21) / 2.0F, var6 + 14.6F, 7.0F, MenuKit.lerp(MenuKit.lerp(-637534209, -1, var19), -1, var18));
         this.hit("tab", var25, var6, var16, 24.0F, var29);
         var25 += var16;
      }

      int var28 = this.wx + this.ww - 14 - 24;
      boolean var30 = var2 >= var28 && var2 < var28 + 24 && var3 >= var6 && var3 < var6 + 24.0F;
      this.glassButton(var1, var28, Math.round(var6), 24, 24, this.anim("closeBtn", this, var30, 8.0F));
      Icons.draw(var1, Icons.Icon.CLOSE, var28 + 8, Math.round(var6 + 8.0F), 8, this.c(-1));
      this.hit("close", var28, var6, 24.0F, 24.0F, null);
      if (tab == PanelScreen.Tab.MODULES) {
         float var31 = var28 - 6.0F;
         float var32 = var31 - (var5 + var10 + 8.0F);
         boolean var33 = !this.search.isEmpty();
         if (var32 >= 90.0F) {
            float var34 = Math.min(118.0F, var32);
            float var36 = var31 - var34;
            this.glassButton(var1, Math.round(var36), Math.round(var6), Math.round(var34), 24, var33 ? 0.6F : 0.0F);
            Icons.draw(var1, Icons.Icon.SEARCH, Math.round(var36 + 9.0F), Math.round(var6 + 7.0F), 10, this.c(-1712591883));
            String var38 = var33
               ? fit(this.search, "inter-regular.ttf", var34 - 32.0F, 7.0F) + (System.currentTimeMillis() / 500L % 2L == 0L ? "|" : "")
               : fit("Search", "inter-regular.ttf", var34 - 30.0F, 7.0F);
            this.text(var1, var38, "inter-regular.ttf", var36 + 24.0F, var6 + 14.8F, 7.0F, var33 ? -1 : -1712591883);
         } else if (var32 >= 24.0F) {
            int var35 = Math.round(var31 - 24.0F);
            boolean var37 = var2 >= var35 && var2 < var35 + 24 && var3 >= var6 && var3 < var6 + 24.0F;
            this.glassButton(var1, var35, Math.round(var6), 24, 24, var33 ? 0.6F : this.anim("searchBtn", this, var37, 8.0F));
            Icons.draw(var1, Icons.Icon.SEARCH, var35 + 7, Math.round(var6 + 7.0F), 10, this.c(var33 ? -1 : -1712591883));
            if (var37) {
               this.tooltip = "Just start typing to search";
            }
         }
      }
   }

   private void drawSidebar(DrawContext var1, int var2, int var3) {
      int var4 = this.wx + 8;
      int var5 = this.wy + 8;
      int var6 = this.wh - 16;
      Smooth.rect(var1, var4, var5, 138, var6, 20, this.c(318767103));
      this.rim(var1, var4, var5, 138, var6, 20);
      float var7 = 15.0F;
      MARK.draw(var1, var4 + 13, this.wy + 13 + 12.0F - var7 * MARK.aspect() / 2.0F, var7, this.c(-1));
      this.text(var1, "Modules", "inter-bold.ttf", var4 + 12, this.wy + 50.0F, 5.8F, -1712591883);
      int var8 = var4 + 8;
      float var9 = this.wy + 60.0F;
      float var10 = 19.0F;
      int var11 = -1;

      for (int var12 = 0; var12 < SIDEBAR.length; var12++) {
         if (SIDEBAR[var12] == category) {
            var11 = var12;
         }
      }

      float var24 = var9 + Math.max(0, var11) * var10;
      if (this.catPill < 0.0F) {
         this.catPill = var24;
      }

      this.catPill = MenuKit.approach(this.catPill, var24, 12.7F, this.delta);
      float var13 = this.anim("catPill", this, var11 >= 0 && this.search.isEmpty(), 8.0F);
      if (var13 > 0.01F) {
         Smooth.rect(var1, var8, Math.round(this.catPill), 122, 18, 11, this.c(MenuKit.withAlpha(Theme.accent(), Math.round(255.0F * var13))));
      }

      for (int var14 = 0; var14 < SIDEBAR.length; var14++) {
         Category var15 = SIDEBAR[var14];
         float var16 = var9 + var14 * var10;
         boolean var17 = var2 >= var8 && var2 < var8 + 122 && var3 >= var16 && var3 < var16 + 18.0F;
         boolean var18 = var15 == category && this.search.isEmpty();
         float var19 = this.anim("cat", var15, var17, 8.0F);
         float var20 = this.anim("catOn", var15, var18, 8.0F);
         if (var19 > 0.01F && var20 < 0.99F) {
            Smooth.rect(var1, var8, Math.round(var16), 122, 18, 11, this.c(MenuKit.withAlpha(16777215, Math.round(20.0F * var19 * (1.0F - var20)))));
         }

         Icons.draw(var1, sidebarIcon(var15), var8 + 9, Math.round(var16 + 6.0F), 10, this.c(MenuKit.lerp(-7434605, -1, var20)));
         String var21 = var15 == Category.MOVEMENT ? "AC Off" : var15.title;
         this.text(var1, fit(var21, "inter-regular.ttf", 72.0F, 7.2F), "inter-regular.ttf", var8 + 27.0F, var16 + 12.7F, 7.2F, -1);
         String var22 = Integer.toString(PackLoot.sidebarCount(count(var15), var15));
         float var23 = width(var22, "inter-regular.ttf", 6.6F);
         this.text(var1, var22, "inter-regular.ttf", var8 + 122 - 9.0F - var23, var16 + 12.7F, 6.6F, MenuKit.lerp(-1712591883, -419430401, var20));
         this.hit("cat", var8, var16, 122.0F, 19.0F, var15);
      }

      int var25 = var5 + var6 - 34;
      if (var25 > var9 + SIDEBAR.length * var10 + 6.0F) {
         var1.fill(var4 + 12, var25 - 6, var4 + 138 - 12, var25 - 5, this.c(654311423));
         this.drawProfile(var1, var4 + 12, var25 + 3, 118, 18);
      }
   }

   private void sober$originalList(DrawContext var1, int var2, int var3) {
      int var4 = this.wx + 160;
      int var5 = this.ww - 160 - 14;
      String var6 = !this.search.isEmpty() ? "“" + this.search + "”" : (category == Category.MOVEMENT ? "AC Off" : category.title);
      this.text(var1, fit(var6, "inter-bold.ttf", var5 - 70, 12.0F), "inter-bold.ttf", var4, this.wy + 63.0F, 12.0F, -1);
      List var7 = this.modules();
      int var8 = 0;

      for (Module var10 : (Iterable<Module>)(Iterable)var7) {
         if (var10.isActive()) {
            var8++;
         }
      }

      String var13 = var8 + " on  ·  " + var7.size() + (var7.size() == 1 ? " module" : " modules");
      this.text(var1, var13, "inter-regular.ttf", var4 + var5 - width(var13, "inter-regular.ttf", 5.6F), this.wy + 62.0F, 5.6F, -1712591883);
      int var14 = this.selected == null ? var5 : Math.round(var5 * 0.54F - 6.0F);
      boolean var11 = this.selected != null && var14 < 210;
      if (var11) {
         var14 = 0;
      }

      this.gridX = var4;
      this.gridY = this.wy + 70;
      this.gridW = var14;
      this.gridH = this.wy + this.wh - 14 - this.gridY;
      boolean var12 = category == Category.MOVEMENT && !acUnlocked && this.search.isEmpty();
      if (var12) {
         this.drawLock(var1, var4, var5, var2, var3);
      } else {
         if (var11) {
            this.content = 0.0F;
            this.drawDrawer(var1, var4, this.gridY, var5, this.gridH, var2, var3);
         } else {
            this.drawGrid(var1, var7, var2, var3);
         }

         if (this.selected != null && !var11) {
            this.drawDrawer(var1, var4 + var14 + 10, this.gridY, var5 - var14 - 10, this.gridH, var2, var3);
         }
      }
   }

   private void drawProfile(DrawContext var1, int var2, int var3, int var4, int var5) {
      if (this.client.player != null) {
         Avatars.draw(var1, this.client.player.getSkinTextures(), var2, var3, var5);
         Smooth.outline(var1, var2, var3, var5, var5, 5, this.c(452984831));
      } else {
         Smooth.rect(var1, var2, var3, var5, var5, var5 / 2, this.c(1551399040));
         Icons.draw(var1, Icons.Icon.PERSON, var2 + 6, var3 + 6, var5 - 12, this.c(-1));
      }

      String var6 = this.client.getSession() == null ? "Player" : this.client.getSession().getUsername();
      this.text(var1, fit(var6, "inter-bold.ttf", var4 - var5 - 10, 7.0F), "inter-bold.ttf", var2 + var5 + 7, var3 + 9.5F, 7.0F, -1);
      String var7 = "Default";

      try {
         int var8 = ConfigPanel.active();
         if (var8 >= 0) {
            String var9 = ConfigPanel.title(var8);
            if (var9 != null && !var9.isBlank()) {
               var7 = var9;
            }
         }
      } catch (Exception var10) {
      }

      this.text(
         var1, fit("Config · " + var7, "inter-regular.ttf", var4 - var5 - 10, 5.8F), "inter-regular.ttf", var2 + var5 + 7, var3 + 18.5F, 5.8F, -1712591883
      );
   }

   private List<Module> modules() {
      ArrayList var1 = new ArrayList();
      String var2 = this.search.toLowerCase(Locale.ROOT).trim();

      for (Module var4 : SoberClient.MODULES.all()) {
         if (!var2.isEmpty()) {
            if (var4.name.toLowerCase(Locale.ROOT).contains(var2)) {
               var1.add(var4);
            }
         } else if (Addons.belongs(var4, category)) {
            var1.add(var4);
         }
      }

      return var1;
   }

   private static int count(Category var0) {
      int var1 = 0;

      for (Module var3 : SoberClient.MODULES.all()) {
         if (Addons.belongs(var3, var0)) {
            var1++;
         }
      }

      return var1;
   }

   private void drawGrid(DrawContext var1, List<Module> var2, int var3, int var4) {
      String var5 = category + "|" + this.search;
      if (!var5.equals(this.listKey)) {
         this.listKey = var5;
         this.listTime = System.nanoTime();
      }

      float var6 = (float)(System.nanoTime() - this.listTime) / 1.0E9F;
      this.content = Drift.rows(var2.size(), this.gridW) * 32;
      this.view = this.gridH;
      this.scrollTarget = Math.max(0.0F, Math.min(this.scrollTarget, Math.max(0.0F, this.content - this.view)));
      this.scroll = MenuKit.approach(this.scroll, this.scrollTarget, 10.0F, this.delta);
      if (var2.isEmpty()) {
         String var17 = "No Results";
         this.text(var1, var17, "inter-bold.ttf", this.gridX + (this.gridW - width(var17, "inter-bold.ttf", 9.0F)) / 2.0F, this.gridY + 40, 9.0F, -1);
         String var18 = "Check the spelling or try a new search.";
         this.text(
            var1, var18, "inter-regular.ttf", this.gridX + (this.gridW - width(var18, "inter-regular.ttf", 6.6F)) / 2.0F, this.gridY + 52, 6.6F, -1712591883
         );
      } else {
         int var7 = Math.round(Math.min((float)this.gridH, this.content));
         Smooth.rect(var1, this.gridX, this.gridY, this.gridW, var7, 12, this.c(0));
         Smooth.rect(var1, this.gridX, this.gridY, this.gridW, var7, 12, this.c(0));
         this.rim(var1, this.gridX, this.gridY, this.gridW, var7, 12);
         boolean var8 = var3 >= this.gridX && var3 < this.gridX + this.gridW && var4 >= this.gridY && var4 < this.gridY + var7;
         var1.enableScissor(this.gridX, this.gridY, this.gridX + this.gridW, this.gridY + var7);

         for (int var9 = 0; var9 < var2.size(); var9++) {
            Module var10 = (Module)var2.get(var9);
            float var11 = Math.max(0.0F, Math.min(1.0F, (var6 - var9 * 0.02F) / 0.3F));
            var11 = 1.0F - (1.0F - var11) * (1.0F - var11) * (1.0F - var11);
            float var12 = this.gridY + Drift.row(var9, this.gridW) * 32 - this.scroll + (1.0F - var11) * 6.0F;
            if (!(var12 + 32.0F < this.gridY) && !(var12 > this.gridY + var7)) {
               boolean var13 = Drift.hover(var8 && var4 >= var12 && var4 < var12 + 32.0F, var3, var9, this.gridX, this.gridW);
               float var14 = this.alpha;
               this.alpha = var14 * var11;
               this.drawCard(var1, var10, Drift.left(this.gridX, var9, this.gridW), var12, Drift.width(this.gridW), var13, var9 == var2.size() - 1);
               this.alpha = var14;
               float var15 = Math.max(var12, (float)this.gridY);
               float var16 = Math.min(var12 + 32.0F, (float)(this.gridY + var7));
               if (var16 > var15) {
                  this.hit("card", Drift.left(this.gridX, var9, this.gridW), var15, Drift.width(this.gridW), var16 - var15, var10);
               }
            }
         }

         var1.disableScissor();
         if (this.content > this.view + 1.0F) {
            float var19 = var7 - 12.0F;
            float var20 = Math.max(18.0F, var19 * this.view / this.content);
            float var22 = this.gridY + 6.0F + (var19 - var20) * (this.scroll / Math.max(1.0F, this.content - this.view));
            Smooth.rect(var1, this.gridX + this.gridW - 4, Math.round(var22), 2, Math.round(var20), 1, this.c(1509949439));
         }
      }
   }

   private void drawCard(DrawContext var1, Module var2, float var3, float var4, float var5, boolean var6, boolean var7) {
      var7 = true;
      var4 += 4.0F;
      float var8 = this.anim("card", var2, var6, 12.0F);
      float var9 = this.anim("on", var2, var2.isActive(), 10.0F);
      float var10 = Math.max(var8, var2 == this.selected ? 1.0F : 0.0F);
      Silver.card(var1, var3, var4, var5, var10, var9, this.alpha);
      if (var10 > 0.01F) {
         var1.fill(
            Math.round(var3),
            Math.round(var4),
            Math.round(var3 + var5),
            Math.round(var4 + 24.0F),
            this.c(MenuKit.withAlpha(16777215, Math.round(0.0F * var10)))
         );
      }

      if (!var7) {
         var1.fill(Math.round(var3 + 33.0F), Math.round(var4 + 24.0F) - 1, Math.round(var3 + var5), Math.round(var4 + 24.0F), this.c(704643071));
      }

      float var11 = var3 + var5 - 12.0F - 24.0F;
      this.toggle(var1, var11, var4 + 5.0F, var9);
      boolean var12 = hasSettings(var2);
      float var13 = var11 - 8.0F;
      if (var12) {
         this.chevron(var1, var11 - 10.0F, var4 + 12.0F, MenuKit.lerp(1307306997, -1712591883, var10));
         var13 = var11 - 18.0F;
      }

      byte var14 = 15;
      int var15 = Math.round(var3 + 10.0F);
      int var16 = Math.round(var4 + (24 - var14) / 2.0F);
      Identifier var17 = ModuleIcons.of(var2);
      if (var17 != null) {
         dev.sober.compat.Matriz2D var18 = dev.sober.compat.Matriz2D.of(var1);
         var18.pushMatrix();
         var18.translate(var15, var16);
         var18.scale(var14 / 64.0F, var14 / 64.0F);
         dev.sober.compat.Gui2D.textura(var1, var17, 0, 0, 0.0F, 0.0F, 64, 64, 64, 64, 64, 64, this.c(-1));
         var18.popMatrix();
      } else {
         Smooth.rect(var1, var15, var16, var14, var14, 4, this.c(-14803424));
         Icons.draw(var1, MenuKit.icon(var2), var15 + 3, var16 + 3, var14 - 6, this.c(-1));
      }

      float var26 = var3 + 10.0F + var14 + 8.0F;
      String var19 = fit(Theme.label(var2.name), "inter-regular.ttf", Math.max(20.0F, var13 - var26 - 22.0F), 6.8F);
      this.text(var1, var19, "inter-regular.ttf", var26, var4 + 10.6F, 6.8F, -1);
      boolean var20 = var2 == this.binding;
      if (var20 || var2.getKey() >= 0) {
         String var21 = var20 ? "..." : MenuKit.keyName(var2.getKey()).toUpperCase(Locale.ROOT);
         float var22 = Math.max(10.0F, width(var21, "inter-bold.ttf", 4.8F) + 7.0F);
         float var23 = var26 + width(var19, "inter-regular.ttf", 6.8F) + 5.0F;
         if (var23 + var22 < var13) {
            Smooth.rect(var1, Math.round(var23), Math.round(var4 + 3.5F), Math.round(var22), 9, 4, this.c(var20 ? Theme.accent() : 1551399040));
            this.text(var1, var21, "inter-bold.ttf", var23 + (var22 - width(var21, "inter-bold.ttf", 4.8F)) / 2.0F, var4 + 10.0F, 4.8F, -1);
         }
      }

      String var27 = fit(var2.description, "inter-regular.ttf", var13 - var26, 5.2F);
      if (!var27.isEmpty()) {
         this.text(var1, var27, "inter-regular.ttf", var26, var4 + 18.8F, 5.2F, -1712591883);
      }
   }

   private void drawDrawer(DrawContext var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      Smooth.rect(var1, var2, var3, var4, var5, 14, this.c(452984831));
      this.rim(var1, var2, var3, var4, var5, 14);
      String var8 = "Done";
      float var9 = width(var8, "inter-bold.ttf", 7.4F);
      float var10 = var2 + var4 - 12 - var9;
      boolean var11 = var6 >= var10 - 6.0F && var6 < var10 + var9 + 6.0F && var7 >= var3 + 6 && var7 < var3 + 24;
      this.text(var1, var8, "inter-bold.ttf", var10, var3 + 18.0F, 7.4F, var11 ? -10833665 : Theme.accent());
      this.hit("drawerClose", var10 - 6.0F, var3 + 6, var9 + 12.0F, 18.0F, null);
      this.text(var1, fit(Theme.label(this.selected.name), "inter-bold.ttf", var10 - var2 - 24.0F, 9.0F), "inter-bold.ttf", var2 + 12, var3 + 18.0F, 9.0F, -1);
      this.text(var1, fit(this.selected.description, "inter-regular.ttf", var4 - 24, 6.0F), "inter-regular.ttf", var2 + 12, var3 + 30.0F, 6.0F, -1712591883);
      var1.fill(var2 + 12, var3 + 37, var2 + var4 - 12, var3 + 38, this.c(704643071));
      this.pane.render(var1, var2 + 8, var3 + 44, var4 - 16, var5 - 50, var6, var7, this.alpha, this.delta);
   }

   private void drawLock(DrawContext var1, int var2, int var3, int var4, int var5) {
      float var6 = var2 + var3 / 2.0F;
      float var7 = this.gridY + Math.max(16.0F, this.gridH * 0.22F);
      this.lock(var1, var6, var7, 13.0F, -723723);
      String var8 = "AC Off";
      this.text(var1, var8, "geist-semibold.ttf", var6 - width(var8, "geist-semibold.ttf", 10.0F) / 2.0F, var7 + 26.0F, 10.0F, -723723);
      String[] var9 = new String[]{"Anticheats can easily spot these modules.", "Only use them on servers where the anticheat is off."};

      for (int var10 = 0; var10 < var9.length; var10++) {
         this.text(var1, var9[var10], "geist-medium.ttf", var6 - width(var9[var10], "geist-medium.ttf", 6.8F) / 2.0F, var7 + 42.0F + var10 * 11, 6.8F, -7434602);
      }

      float var20 = 96.0F;
      float var11 = 20.0F;
      float var12 = var7 + 70.0F;
      float var13 = 8.0F;
      float var14 = var6 - var20 - var13 / 2.0F;
      float var15 = var6 + var13 / 2.0F;
      boolean var16 = var4 >= var14 && var4 < var14 + var20 && var5 >= var12 && var5 < var12 + var11;
      boolean var17 = var4 >= var15 && var4 < var15 + var20 && var5 >= var12 && var5 < var12 + var11;
      this.soft(var1, Math.round(var14), Math.round(var12), Math.round(var20), Math.round(var11), 7, this.anim("lockCancel", this, var16, 8.0F));
      Smooth.rect(
         var1,
         Math.round(var15),
         Math.round(var12),
         Math.round(var20),
         Math.round(var11),
         7,
         this.c(MenuKit.lerp(Theme.accent(), -1, 0.25F * this.anim("lockOpen", this, var17, 8.0F)))
      );
      String var18 = "Cancel";
      String var19 = "Show modules";
      this.text(var1, var18, "geist-semibold.ttf", var14 + (var20 - width(var18, "geist-semibold.ttf", 7.2F)) / 2.0F, var12 + 13.2F, 7.2F, -723723);
      this.text(var1, var19, "geist-semibold.ttf", var15 + (var20 - width(var19, "geist-semibold.ttf", 7.2F)) / 2.0F, var12 + 13.2F, 7.2F, -1);
      this.hit("lockCancel", var14, var12, var20, var11, null);
      this.hit("lockOpen", var15, var12, var20, var11, null);
   }

   private void drawTabSettings(DrawContext var1, int var2, int var3) {
      Module var4 = tabModule(tab);
      if (var4 != null) {
         int var5 = Math.min(this.ww - 60, 460);
         int var6 = this.wx + (this.ww - var5) / 2;
         int var7 = this.wy + 48;

         String var8 = switch (tab) {
            case HUD -> "HUD";
            case CONFIGS -> "Configs";
            default -> "Themes";
         };

         String var9 = switch (tab) {
            case HUD -> "What your HUD shows. Open the chat to move and resize the cards.";
            case CONFIGS -> "Save module switches in five slots. Turn off to restore your previous setup.";
            default -> "Choose a theme.";
         };
         this.text(var1, var8, "inter-bold.ttf", var6, var7 + 18.0F, 15.0F, -1);
         this.text(var1, fit(var9, "inter-regular.ttf", var5, 6.4F), "inter-regular.ttf", var6, var7 + 30.0F, 6.4F, -1712591883);
         int var10 = var7 + 37;
         int var11 = this.wy + this.wh - 14 - var10;
         Smooth.rect(var1, var6, var10, var5, var11, 14, this.c(1025252382));
         Smooth.rect(var1, var6, var10, var5, var11, 14, this.c(268435455));
         this.rim(var1, var6, var10, var5, var11, 14);
         this.pane.render(var1, var6 + 8, var10 + 8, var5 - 16, var11 - 16, var2, var3, this.alpha, this.delta);
      }
   }

   private PanelScreen.Hit hitAt(double var1, double var3) {
      for (int var5 = this.hits.size() - 1; var5 >= 0; var5--) {
         if (this.hits.get(var5).contains(var1, var3)) {
            return this.hits.get(var5);
         }
      }

      return null;
   }

   @Override
   public boolean mouseClicked(double x, double y, int b) {
      return clique_PanelScreen(dev.sober.compat.CliqueInput.de(x, y, b), dev.sober.compat.CliqueDuplo.checar(this, b));
   }

   public boolean clique_PanelScreen(dev.sober.compat.CliqueInput var1, boolean var2) {
      if (Packs.press(this, var1)) {
         return true;
      } else if (this.closing) {
         return true;
      } else {
         double var3 = var1.comp_4798() / this.z;
         double var5 = var1.comp_4799() / this.z;
         int var7 = var1.method_74245();
         if (var7 == 0 && this.overGrip(var3, var5)) {
            this.resizing = true;
            this.resizeX = var3;
            this.resizeY = var5;
            this.resizeW = this.ww;
            this.resizeH = this.wh;
            return true;
         } else if (this.binding != null) {
            this.binding = null;
            return true;
         } else {
            boolean var8 = tab != PanelScreen.Tab.MODULES && tab != PanelScreen.Tab.SKINS || this.selected != null;
            if (var8 && this.pane.click(var3, var5, var7, var2)) {
               return true;
            } else {
               PanelScreen.Hit var9 = this.hitAt(var3, var5);
               if (var9 == null) {
                  if (tab == PanelScreen.Tab.SKINS) {
                     this.skins.click(var3, var5, var7);
                  }

                  return true;
               } else {
                  String var10 = var9.kind();
                  switch (var10) {
                     case "tab":
                        if (var9.target() != tab) {
                           this.switchTab((PanelScreen.Tab)var9.target());
                        }

                        UiSounds.click();
                        break;
                     case "close":
                        this.close();
                        break;
                     case "style":
                        options().style.set(MenuOptions.Style.Dropdown);
                        SoberClient.CONFIG.save();
                        UiSounds.click();
                        this.pane.commit();
                        this.client.setScreen(new DropdownScreen());
                        break;
                     case "cat":
                        category = PackLoot.choose((Category)var9.target(), this, category);
                        this.search = "";
                        this.selected = null;
                        this.pane.show(null);
                        this.scrollTarget = 0.0F;
                        this.scroll = 0.0F;
                        UiSounds.click();
                        break;
                     case "card":
                        this.clickCard((Module)var9.target(), var7);
                        break;
                     case "drawerClose":
                        this.selected = null;
                        this.pane.show(null);
                        UiSounds.click();
                        break;
                     case "lockCancel":
                        category = PackLoot.choose(Category.BASE_FINDING, this, category);
                        UiSounds.click();
                        break;
                     case "lockOpen":
                        acUnlocked = true;
                        UiSounds.click();
                  }

                  return true;
               }
            }
         }
      }
   }

   private void clickCard(Module var1, int var2) {
      if (var2 == 2) {
         this.binding = var1.bindable() ? var1 : null;
         UiSounds.click();
      } else if (var2 != 1 && !MenuKit.opensMenu(var1)) {
         var1.toggle();
         MenuKit.touch(var1);
         UiSounds.moduleToggle(var1.isActive());
         SoberClient.CONFIG.save();
      } else {
         this.selected = this.selected == var1 ? null : var1;
         this.pane.show(this.selected);
         UiSounds.click();
      }
   }

   @Override
   public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
      return arrasto_PanelScreen(dev.sober.compat.CliqueInput.de(x, y, b), dx, dy);
   }

   public boolean arrasto_PanelScreen(dev.sober.compat.CliqueInput var1, double var2, double var4) {
      if (this.resizing) {
         double var6 = var1.comp_4798() / this.z;
         double var8 = var1.comp_4799() / this.z;
         int var10 = (int)Math.round(this.resizeW + (var6 - this.resizeX) * 2.0);
         int var11 = (int)Math.round(this.resizeH + (var8 - this.resizeY) * 2.0);
         options().panelWidth.set(Math.round(Math.clamp((long)var10, 380, this.vw - 8) * 100.0F / this.vw));
         options().panelHeight.set(Math.round(Math.clamp((long)var11, 250, this.vh - 8) * 100.0F / this.vh));
         return true;
      } else {
         return tab == PanelScreen.Tab.SKINS && this.skins.drag(var1.comp_4798() / this.z)
            ? true
            : this.pane.drag(var1.comp_4798() / this.z, var1.comp_4799() / this.z) || super.mouseDragged(var1.comp_4798(), var1.comp_4799(), var1.method_74245(), var2, var4);
      }
   }

   @Override
   public boolean mouseReleased(double x, double y, int b) {
      return soltar_PanelScreen(dev.sober.compat.CliqueInput.de(x, y, b));
   }

   public boolean soltar_PanelScreen(dev.sober.compat.CliqueInput var1) {
      if (this.resizing) {
         this.resizing = false;
         SoberClient.CONFIG.save();
         return true;
      } else {
         this.skins.release();
         return this.pane.release() || super.mouseReleased(var1.comp_4798(), var1.comp_4799(), var1.method_74245());
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      boolean var9 = InputUtil.isKeyPressed(this.client.getWindow().getHandle(), 341) || InputUtil.isKeyPressed(this.client.getWindow().getHandle(), 345);
      boolean var10 = InputUtil.isKeyPressed(this.client.getWindow().getHandle(), 340);
      if (tab == PanelScreen.Tab.SKINS) {
         this.skins.scroll(verticalAmount);
         return true;
      } else if ((tab != PanelScreen.Tab.MODULES || this.selected != null) && this.pane.scroll(mouseX /= this.z, mouseY /= this.z, verticalAmount, var9, var10)
         )
       {
         return true;
      } else if (var9 && verticalAmount != 0.0) {
         options().panelScale.set(options().panelScale.get() + (verticalAmount > 0.0 ? 10 : -10));
         SoberClient.CONFIG.save();
         return true;
      } else {
         if (tab == PanelScreen.Tab.MODULES
            && Silver.coord(mouseX, this.selected, this.z) >= this.gridX
            && Silver.coord(mouseX, this.selected, this.z) < this.gridX + this.gridW + 6
            && Silver.coord(mouseY, this.selected, this.z) >= this.gridY
            && Silver.coord(mouseY, this.selected, this.z) < this.gridY + this.gridH) {
            this.scrollTarget = Math.max(0.0F, Math.min(Math.max(0.0F, this.content - this.view), this.scrollTarget - (float)verticalAmount * 32.0F));
         }

         return true;
      }
   }

   @Override
   public boolean keyPressed(int k, int s, int m) {
      return tecla_PanelScreen(new dev.sober.compat.TeclaInput(k, s, m));
   }

   public boolean tecla_PanelScreen(dev.sober.compat.TeclaInput var1) {
      if (this.closing) {
         return true;
      } else {
         int var2 = var1.comp_4795();
         if (this.binding == null) {
            if (tab == PanelScreen.Tab.SKINS) {
               if (this.skins.key(var2)) {
                  return true;
               } else if (var2 != 256 && var2 != options().getKey()) {
                  return super.keyPressed(var1.comp_4795(), var1.comp_4796(), var1.comp_4797());
               } else {
                  this.close();
                  return true;
               }
            } else if (this.pane.key(var1)) {
               return true;
            } else if (var2 == 259 && !this.search.isEmpty()) {
               this.search = this.search.substring(0, this.search.length() - 1);
               UiSounds.key(0.7F);
               return true;
            } else if (var2 == 256) {
               if (!this.search.isEmpty()) {
                  this.search = "";
               } else if (this.selected != null) {
                  this.selected = null;
                  this.pane.show(null);
               } else {
                  this.close();
               }

               return true;
            } else if (var2 == options().getKey() && this.search.isEmpty() && !this.pane.typing()) {
               this.close();
               return true;
            } else {
               return super.keyPressed(var1.comp_4795(), var1.comp_4796(), var1.comp_4797());
            }
         } else {
            this.binding.setKey(var2 != 256 && var2 != 259 && var2 != 261 ? var2 : -1);
            UiSounds.keybind(this.binding.getKey() >= 0);
            this.binding = null;
            this.swallowUntil = System.currentTimeMillis() + 150L;
            SoberClient.CONFIG.save();
            return true;
         }
      }
   }

   @Override
   public boolean charTyped(char c, int m) {
      return caractere_PanelScreen(new dev.sober.compat.CaractereInput(c, m));
   }

   public boolean caractere_PanelScreen(dev.sober.compat.CaractereInput var1) {
      if (!this.closing && var1.method_74227()) {
         if (System.currentTimeMillis() < this.swallowUntil) {
            this.swallowUntil = 0L;
            return true;
         } else if (tab == PanelScreen.Tab.SKINS) {
            this.skins.typed(var1.method_74226());
            return true;
         } else if (this.pane.typed(var1)) {
            return true;
         } else if (tab != PanelScreen.Tab.MODULES) {
            return true;
         } else {
            String var2 = var1.method_74226();
            if (this.search.isEmpty() && var2.isBlank()) {
               return true;
            } else {
               if (this.search.length() < 40) {
                  this.search = this.search + var2;
                  this.selected = null;
                  this.pane.show(null);
                  this.scrollTarget = 0.0F;
                  this.scroll = 0.0F;
                  UiSounds.key(1.0F);
               }

               return true;
            }
         }
      } else {
         return true;
      }
   }

   private static Icons.Icon sidebarIcon(Category var0) {
      return var0 == Category.PACKS ? Icons.Icon.CUBE : MenuKit.icon(var0);
   }

   private void drawModules(DrawContext var1, int var2, int var3) {
      if (category == Category.PACKS && this.search.isEmpty()) {
         Packs.draw(this, var1, this.wx + 160, this.wy + 47, this.ww - 174, this.wh - 59, var2, var3);
      } else {
         this.sober$originalList(var1, var2, var3);
      }
   }

   private record Hit(String kind, float x, float y, float w, float h, Object target) {
      boolean contains(double var1, double var3) {
         return var1 >= this.x && var3 >= this.y && var1 < this.x + this.w && var3 < this.y + this.h;
      }
   }

   private record Key(String tag, Object target) {
   }

   private static enum Tab {
      MODULES("Modules"),
      SKINS("3D Skins"),
      HUD("HUD"),
      CONFIGS("Configs"),
      SETTINGS("Themes");

      final String label;

      private Tab(String var3) {
         this.label = var3;
      }
   }
}
