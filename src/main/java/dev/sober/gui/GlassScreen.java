package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.Setting;
import dusk.bridge.Addons;
import dusk.gifts.PackLoot;
import dusk.gifts.Packs;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.text.Text;

public final class GlassScreen extends Screen {
   private static final Category[] CATS = new Category[]{
      Category.COMBAT, Category.MOVEMENT, Category.BASE_FINDING, Category.DONUT, Category.VISUALS, Category.CLIENT, Category.EMODES, Category.PACKS
   };
   private static final int W = 372;
   private static final int H = 232;
   private static final int STRIP_W = 28;
   private static final int ROW = 28;
   private static final float SIZE = 0.92F;
   private static final float FOLLOW = 16.0F;
   private static final float PS = 0.76F;
   private static final SettingsPane.Palette PALETTE = new SettingsPane.Palette(
      true,
      -167772161,
      -1711276033,
      1509949439,
      452984831,
      704643071,
      536870911,
      1040187391,
      788529151,
      352321535,
      -1,
      956301311,
      -218103809,
      false,
      -218103809
   );
   public static GlassScreen.Open openStyle = GlassScreen.Open.SIDE;
   private static final int SIDE_W = 196;
   private static final int POP_W = 214;
   private static GlassScreen.Tab tab = GlassScreen.Tab.MODULES;
   private static Category category = Category.COMBAT;
   private static float targetX = Float.NaN;
   private static float targetY = Float.NaN;
   private final SettingsPane pane = new SettingsPane(this);
   private final SkinTab skins = new SkinTab();
   private final List<GlassScreen.Hit> hits = new ArrayList<>();
   private float x = Float.NaN;
   private float y;
   private float z = 1.0F;
   private float vw;
   private float vh;
   private boolean dragging;
   private double grabX;
   private double grabY;
   private Module selected;
   private Module binding;
   private String search = "";
   private float scroll;
   private float scrollTarget;
   private float content;
   private float expandH;
   private Module expandFor;
   private float open;
   private boolean closing;
   private long lastFrame = System.nanoTime();
   private float delta;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private float sideShift;
   private float sideOpen;
   private float selectedRowTop = Float.NaN;
   private float[] popRect;

   public GlassScreen() {
      super(Text.literal("SoberClient"));
      this.pane.palette(PALETTE);
   }

   public void openSettings(Module var1) {
      tab = GlassScreen.Tab.MODULES;
      if (var1 != null && var1.category != Category.CONFIG) {
         category = var1.category;
      }

      this.search = "";
      this.select(var1);
   }

   public void openSettingsTab() {
      this.switchTab(GlassScreen.Tab.SETTINGS);
   }

   public void openConfigsTab() {
      this.switchTab(GlassScreen.Tab.CONFIGS);
   }

   public static GlassScreen openCategory(Category var0) {
      tab = GlassScreen.Tab.MODULES;
      category = var0;
      return new GlassScreen();
   }

   public static GlassScreen openTab(String var0) {
      GlassScreen var1 = new GlassScreen();

      var1.switchTab(switch (var0) {
         case "configs" -> GlassScreen.Tab.CONFIGS;
         case "skins" -> GlassScreen.Tab.SKINS;
         default -> GlassScreen.Tab.SETTINGS;
      });
      return var1;
   }

   public static GlassScreen openSkins() {
      GlassScreen var0 = new GlassScreen();
      var0.switchTab(GlassScreen.Tab.SKINS);
      return var0;
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Override
   protected void init() {
      this.layout();
      if (tab != GlassScreen.Tab.MODULES) {
         this.pane.show(tabModule(tab));
      }
   }

   private void layout() {
      Window var1 = this.client.getWindow();
      float var2 = (float)Math.max(1.0, (double)var1.getScaleFactor());
      float var3 = var1.getFramebufferHeight() / 360.0F * 0.92F;
      this.z = Math.max(0.25F, var3 / var2);
      this.vw = this.width / this.z;
      this.vh = this.height / this.z;
      if (Float.isNaN(targetX)) {
         targetX = (this.vw - 372.0F) / 2.0F + 14.0F;
         targetY = (this.vh - 232.0F) / 2.0F - 14.0F;
      }

      targetX = clamp(targetX, 42.0F, this.vw - 372.0F - 4.0F);
      targetY = clamp(targetY, 4.0F, this.vh - 232.0F - 40.0F);
      if (Float.isNaN(this.x)) {
         this.x = targetX;
         this.y = targetY;
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return var2 < var1 ? var1 : Math.max(var1, Math.min(var2, var0));
   }

   private static Module tabModule(GlassScreen.Tab var0) {
      if (var0 == GlassScreen.Tab.CONFIGS) {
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

   private void switchTab(GlassScreen.Tab var1) {
      ConfigPanel.reset();
      Packs.reset();
      tab = var1;
      this.selected = null;
      this.binding = null;
      this.scroll = 0.0F;
      this.scrollTarget = 0.0F;
      this.pane.show(tabModule(var1));
      if (var1 == GlassScreen.Tab.SKINS) {
         this.skins.reset();
      }
   }

   private void select(Module var1) {
      this.selected = var1;
      this.pane.show(var1);
      int var2 = this.modules().indexOf(var1);
      if (var2 >= 0) {
         this.scrollTarget = Math.max(0.0F, (float)(var2 * 28));
      }
   }

   private List<Module> modules() {
      ArrayList var1 = new ArrayList();
      String var2 = this.search.toLowerCase(Locale.ROOT).trim();

      for (Module var4 : SoberClient.MODULES.all()) {
         if (!var2.isEmpty() ? var4.name.toLowerCase(Locale.ROOT).contains(var2) : Addons.belongs(var4, category)) {
            var1.add(var4);
         }
      }

      return var1;
   }

   private int c(int var1) {
      return MenuKit.alpha(var1, this.alpha());
   }

   private float alpha() {
      return 1.0F - (float)Math.pow(1.0F - this.open, 3.0);
   }

   private void hit(String var1, float var2, float var3, float var4, float var5, Object var6) {
      this.hits.add(new GlassScreen.Hit(var1, var2, var3, var4, var5, var6));
   }

   private void glass(DrawContext var1, int var2, int var3, int var4, int var5, int var6) {
      float var7 = this.alpha();
      Smooth.shadow(var1, var2, var3, var4, var5, var6, 20, 8, this.c(1711276032));
      Backdrop.drawFrost(var1, var2, var3, var4, var5, var6, var7);
      Smooth.rect(var1, var2, var3, var4, var5, var6, this.c(771751936));
      if (UiTheme.colored()) {
         Smooth.rect(var1, var2, var3, var4, var5, var6, this.c(UiTheme.argb(UiTheme.mixRgb(UiTheme.deep(), UiTheme.tint(), 0.3F), 0.5F)));
         Smooth.outline(var1, var2, var3, var4, var5, var6, this.c(UiTheme.argb(UiTheme.accent(), 0.45F)));
      } else {
         Smooth.rect(var1, var2, var3, var4, var5, var6, this.c(402653183));
         Smooth.outline(var1, var2, var3, var4, var5, var6, this.c(654311423));
      }
   }

   private void renderPane(DrawContext var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      dev.sober.compat.Matriz2D.of(var1).pushMatrix();
      dev.sober.compat.Matriz2D.of(var1).scale(0.76F, 0.76F);
      this.pane
         .render(
            var1,
            Math.round(var2 / 0.76F),
            Math.round(var3 / 0.76F),
            Math.round(var4 / 0.76F),
            Math.round(var5 / 0.76F),
            Math.round(var6 / 0.76F),
            Math.round(var7 / 0.76F),
            this.alpha(),
            this.delta
         );
      dev.sober.compat.Matriz2D.of(var1).popMatrix();
   }

   private static int onColor() {
      return UiTheme.colored() ? -234881024 | UiTheme.mixRgb(UiTheme.accent(), 16777215, 0.15F) : -218103809;
   }

   private void icon(DrawContext var1, String var2, int var3, int var4, int var5, int var6) {
      MonoKit.iconFile(var1, "sc", var2, var3, var4, var5, this.c(var6));
   }

   @Override
   public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
      if (this.client.world == null) {
         Silver.landscape(context, this.width, this.height, 1.0F);
      } else {
         context.fill(0, 0, this.width, this.height, MenuKit.withAlpha(0, Math.round(70.0F * this.alpha())));
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      LivePalette.restore();
      Packs.reset();
      long var5 = System.nanoTime();
      this.delta = Math.min(0.06F, (float)(var5 - this.lastFrame) / 1.0E9F);
      this.lastFrame = var5;
      this.open = MenuKit.approach(this.open, this.closing ? 0.0F : 1.0F, this.closing ? 11.0F : 7.0F, this.delta);
      if (this.closing && this.open < 0.03F) {
         this.client.setScreen(null);
      } else {
         super.render(context, mouseX, mouseY, delta);
         if (UiTheme.colored()) {
            int var7 = -234881024 | UiTheme.accent();
            this.pane
               .palette(
                  new SettingsPane.Palette(
                     true,
                     -167772161,
                     -1711276033,
                     1509949439,
                     452984831,
                     704643071,
                     536870911,
                     1040187391,
                     788529151,
                     352321535,
                     -1,
                     956301311,
                     var7,
                     false,
                     var7
                  )
               );
         } else {
            this.pane.palette(PALETTE);
         }

         MenuOptions var18 = SoberClient.MODULES.get(MenuOptions.class);
         if (var18 != null) {
            openStyle = var18.settingsOpen.get();
         }

         this.layout();
         float var8 = 1.0F - (float)Math.exp(-16.0F * this.delta);
         this.x = this.x + (targetX - this.x) * var8;
         this.y = this.y + (targetY - this.y) * var8;
         this.hits.clear();
         float var9 = mouseX / this.z;
         float var10 = mouseY / this.z;
         dev.sober.compat.Matriz2D.of(context).pushMatrix();
         dev.sober.compat.Matriz2D.of(context).scale(this.z, this.z);
         float var11 = 0.95F + 0.05F * this.alpha();
         float var12 = this.x + 186.0F;
         float var13 = this.y + 116.0F;
         dev.sober.compat.Matriz2D.of(context).translate(var12, var13);
         dev.sober.compat.Matriz2D.of(context).scale(var11, var11);
         dev.sober.compat.Matriz2D.of(context).translate(-var12, -var13);
         boolean var14 = tab == GlassScreen.Tab.MODULES
            && openStyle == GlassScreen.Open.SIDE
            && this.selected != null
            && this.modules().contains(this.selected);
         this.sideOpen = MenuKit.approach(this.sideOpen, var14 ? 1.0F : 0.0F, 12.0F, this.delta);
         this.sideShift = 103.0F * this.sideOpen;
         int var15 = Math.round(this.x - this.sideShift);
         int var16 = Math.round(this.y);
         this.glass(context, var15, var16, 372, 232, 22);
         this.strip(context, var15, var16, var9, var10);
         this.header(context, var15, var16, var9, var10);
         if (tab == GlassScreen.Tab.MODULES) {
            this.moduleList(context, var15, var16, Math.round(var9), Math.round(var10));
         } else if (tab == GlassScreen.Tab.SKINS) {
            this.skins.render(context, var15 + 1, var16 + 44, 370, 187, Math.round(var9), Math.round(var10), this.alpha(), this.delta, this.z);
         } else {
            this.page(context, var15, var16, Math.round(var9), Math.round(var10));
         }

         this.tabs(context, var15, var16, var9, var10);
         String var17 = this.pane.tooltip();
         if (var17 != null && !var17.isEmpty()) {
            MenuKit.tooltip(context, var17, Math.round(var9), Math.round(var10), Math.round(this.vw), Math.round(this.vh), this.alpha());
         }

         dev.sober.compat.Matriz2D.of(context).popMatrix();
      }
   }

   private void strip(DrawContext var1, int var2, int var3, float var4, float var5) {
      int var6 = CATS.length * 24 + 8;
      int var7 = var2 - 28 - 10;
      int var8 = var3 + (232 - var6) / 2;
      this.glass(var1, var7, var8, 28, var6, 14);

      for (int var9 = 0; var9 < CATS.length; var9++) {
         int var10 = var8 + 4 + var9 * 24;
         boolean var11 = tab == GlassScreen.Tab.MODULES && this.search.isEmpty() && CATS[var9] == category;
         boolean var12 = var4 >= var7 && var4 < var7 + 28 && var5 >= var10 && var5 < var10 + 24;
         if (var11) {
            Smooth.rect(var1, var7 + 3, var10 + 2, 22, 22, 11, this.c(956301311));
         } else if (var12) {
            Smooth.rect(var1, var7 + 3, var10 + 2, 22, 22, 11, this.c(402653183));
         }

         this.icon(var1, "cat_" + CATS[var9].name().toLowerCase(Locale.ROOT), var7 + 14 - 7, var10 + 6, 14, !var11 && !var12 ? -1275068417 : -1);
         this.hit("cat", var7, var10, 28.0F, 24.0F, CATS[var9]);
      }
   }

   private void header(DrawContext var1, int var2, int var3, float var4, float var5) {
      this.hit("drag", var2, var3, 372.0F, 42.0F, null);

      String var6 = switch (tab) {
         case MODULES -> !this.search.isEmpty() ? "“" + this.search + "”" : (category == Category.MOVEMENT ? "AC Off" : category.title);
         case SKINS -> "3D Skins";
         case HUD -> "HUD";
         case CONFIGS -> "Configs";
         case SETTINGS -> "Themes";
      };
      MonoKit.top(var1, MonoKit.fit(var6, "inter-bold.ttf", 10.0F, 182.0F), "inter-bold.ttf", var2 + 18, var3 + 13, 10.0F, this.c(-167772161));
      String var7;
      if (tab == GlassScreen.Tab.MODULES) {
         List var8 = this.modules();
         int var9 = 0;

         for (Module var11 : (Iterable<Module>)(Iterable)var8) {
            if (var11.isActive()) {
               var9++;
            }
         }

         var7 = var8.size() + (var8.size() == 1 ? " module" : " modules") + "  ·  " + var9 + " on";
      } else {
         var7 = switch (tab) {
            case HUD -> "What your HUD shows. Open the chat to move cards.";
            case CONFIGS -> "Save module switches in five slots. Turn off to restore your previous setup.";
            case SETTINGS -> "Choose a theme.";
            default -> "Wear a 3D model in game.";
         };
      }

      MonoKit.top(var1, MonoKit.fit(var7, "inter-regular.ttf", 4.6F, 182.0F), "inter-regular.ttf", var2 + 18, var3 + 27, 4.6F, this.c(-1711276033));
      int var15 = var2 + 372 - 14 - 18;
      int var16 = var3 + 11;
      boolean var17 = var4 >= var15 && var4 < var15 + 18 && var5 >= var16 && var5 < var16 + 18;
      Smooth.rect(var1, var15, var16, 18, 18, 9, this.c(var17 ? 956301311 : 620756991));
      Icons.draw(var1, Icons.Icon.CLOSE, var15 + 5, var16 + 5, 8, this.c(-167772161));
      this.hit("close", var15, var16, 18.0F, 18.0F, null);
      if (tab == GlassScreen.Tab.MODULES) {
         byte var18 = 96;
         int var12 = var15 - 6 - var18;
         boolean var13 = !this.search.isEmpty();
         Smooth.rect(var1, var12, var16, var18, 18, 9, this.c(var13 ? 872415231 : 620756991));
         Icons.draw(var1, Icons.Icon.SEARCH, var12 + 7, var16 + 5, 8, this.c(-1711276033));
         String var14 = var13
            ? MonoKit.fit(this.search, "inter-regular.ttf", 5.0F, var18 - 30) + (System.currentTimeMillis() / 500L % 2L == 0L ? "|" : "")
            : "Search";
         MonoKit.mid(var1, var14, "inter-regular.ttf", var12 + 19, var16 + 9, 5.0F, this.c(var13 ? -167772161 : 1509949439));
      }
   }

   private void tabs(DrawContext var1, int var2, int var3, float var4, float var5) {
      float var6 = 6.0F;
      float[] var7 = new float[GlassScreen.Tab.values().length];

      for (GlassScreen.Tab var11 : (GlassScreen.Tab[])LivePalette.tabs(GlassScreen.Tab.values())) {
         var7[var11.ordinal()] = MonoKit.w(var11.label, "inter-bold.ttf", 5.0F) + 20.0F;
         var6 += var7[var11.ordinal()];
      }

      int var18 = Math.round(var2 + (372.0F - var6) / 2.0F);
      int var19 = var3 + 232 + 8;
      this.glass(var1, var18, var19, Math.round(var6), 22, 11);
      float var20 = var18 + 3;

      for (GlassScreen.Tab var14 : (GlassScreen.Tab[])LivePalette.tabs(GlassScreen.Tab.values())) {
         float var15 = var7[var14.ordinal()];
         boolean var16 = var14 == tab;
         boolean var17 = var4 >= var20 && var4 < var20 + var15 && var5 >= var19 && var5 < var19 + 22;
         if (var16) {
            Smooth.rect(var1, Math.round(var20), var19 + 3, Math.round(var15), 16, 8, this.c(-218103809));
         } else if (var17) {
            Smooth.rect(var1, Math.round(var20), var19 + 3, Math.round(var15), 16, 8, this.c(452984831));
         }

         MonoKit.midCenter(var1, var14.label, "inter-bold.ttf", var20 + var15 / 2.0F, var19 + 11, 5.0F, this.c(var16 ? -15658733 : -1711276033));
         this.hit("tab", var20, var19, var15, 22.0F, var14);
         var20 += var15;
      }
   }

   private void page(DrawContext var1, int var2, int var3, int var4, int var5) {
      int var6 = var2 + 12;
      int var7 = var3 + 44;
      short var8 = 348;
      short var9 = 176;
      Smooth.rect(var1, var6, var7, var8, var9, 14, this.c(268435455));
      this.renderPane(var1, var6 + 12, var7 + 8, var8 - 24, var9 - 16, var4, var5);
   }

   private void sober$originalList(DrawContext var1, int var2, int var3, int var4, int var5) {
      List var6 = this.modules();
      this.listX = var2 + 12;
      this.listY = var3 + 44;
      this.listW = 348;
      this.listH = 176;
      this.popRect = null;
      this.selectedRowTop = Float.NaN;
      Smooth.rect(var1, this.listX, this.listY, this.listW, this.listH, 14, this.c(268435455));
      if (openStyle == GlassScreen.Open.PAGE && this.selected != null && var6.contains(this.selected)) {
         this.settingsPage(var1, var4, var5);
      } else if (var6.isEmpty()) {
         MonoKit.midCenter(var1, "No modules found", "inter-bold.ttf", this.listX + this.listW / 2.0F, this.listY + 40, 6.5F, this.c(-167772161));
         MonoKit.midCenter(
            var1, "Check the spelling or try another word.", "inter-regular.ttf", this.listX + this.listW / 2.0F, this.listY + 52, 4.8F, this.c(-1711276033)
         );
      } else {
         if (this.expandFor != this.selected) {
            this.expandFor = this.selected;
            this.expandH = 0.0F;
         }

         boolean var7 = openStyle == GlassScreen.Open.INLINE && this.selected != null && var6.contains(this.selected);
         float var8 = Math.max(80.0F, this.listH * 0.72F);
         float var9 = var7 ? Math.min(Math.max(this.pane.contentHeight() * 0.76F, 20.0F), var8) + 12.0F : 0.0F;
         this.expandH = MenuKit.approach(this.expandH, var9, 14.0F, this.delta);
         this.content = var6.size() * 28 + this.expandH + 8.0F;
         this.scrollTarget = clamp(this.scrollTarget, 0.0F, Math.max(0.0F, this.content - this.listH));
         this.scroll = MenuKit.approach(this.scroll, this.scrollTarget, 12.0F, this.delta);
         boolean var10 = var4 >= this.listX && var4 < this.listX + this.listW && var5 >= this.listY && var5 < this.listY + this.listH;
         var1.enableScissor(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH);
         float var11 = this.listY + 4 - this.scroll;

         for (int var12 = 0; var12 < var6.size(); var12++) {
            Module var13 = (Module)var6.get(var12);
            boolean var14 = openStyle == GlassScreen.Open.INLINE && var13 == this.selected && this.expandH > 0.5F;
            if (var13 == this.selected) {
               this.selectedRowTop = var11;
            }

            float var15 = var11 + 28.0F + (var14 ? this.expandH : 0.0F);
            if (var15 >= this.listY && var11 <= this.listY + this.listH) {
               boolean var16 = var10 && var5 >= var11 && var5 < var11 + 28.0F;
               this.row(var1, var13, this.listX, Math.round(var11), this.listW, var16 || var13 == this.selected, var14, var12 == var6.size() - 1);
               if (var14) {
                  int var17 = this.listX + 38;
                  int var18 = Math.round(var11 + 28.0F + 2.0F);
                  int var19 = this.listW - 38 - 14;
                  int var20 = Math.round(this.expandH) - 10;
                  if (var20 > 4) {
                     this.renderPane(var1, var17, var18, var19, var20, var4, var5);
                  }
               }
            }

            var11 = var15;
         }

         var1.disableScissor();
         if (this.selected != null && var6.contains(this.selected)) {
            if (openStyle == GlassScreen.Open.SIDE && this.sideOpen > 0.02F) {
               this.sidePanel(var1, var2, var3, var4, var5);
            } else if (openStyle == GlassScreen.Open.POPOVER && !Float.isNaN(this.selectedRowTop)) {
               this.popover(var1, Math.round(this.selectedRowTop), var4, var5);
            }
         }

         if (this.content > this.listH + 1.0F) {
            float var21 = this.listH - 16.0F;
            float var22 = Math.max(16.0F, var21 * this.listH / this.content);
            float var23 = this.listY + 8.0F + (var21 - var22) * (this.scroll / Math.max(1.0F, this.content - this.listH));
            Smooth.rect(var1, this.listX + this.listW - 4, Math.round(var23), 2, Math.round(var22), 1, this.c(1308622847));
         }
      }
   }

   private void settingsHeader(DrawContext var1, Module var2, int var3, int var4, int var5, boolean var6) {
      this.icon(var1, MonoKit.slug(var2), var3, var4, 18, -218103809);
      int var7 = var3 + var5;
      int var8 = var5 - 26 - 30 - (var6 ? 22 : 0);
      MonoKit.mid(var1, MonoKit.fit(var2.name, "inter-bold.ttf", 6.2F, var8), "inter-bold.ttf", var3 + 26, var4 + 6, 6.2F, this.c(-167772161));
      MonoKit.mid(var1, MonoKit.fit(var2.description, "inter-regular.ttf", 4.3F, var8), "inter-regular.ttf", var3 + 26, var4 + 14.5F, 4.3F, this.c(-1711276033));
      int var9 = var7 - 22 - (var6 ? 22 : 0);
      boolean var10 = var2.isActive();
      Smooth.rect(var1, var9, var4 + 3, 22, 13, 6, this.c(var10 ? onColor() : 956301311));
      Smooth.rect(var1, var10 ? var9 + 11 : var9 + 2, var4 + 5, 9, 9, 4, this.c(var10 ? -14935010 : -1));
      this.hit("toggleSel", var9, var4 + 1, 22.0F, 17.0F, var2);
      if (var6) {
         Smooth.rect(var1, var7 - 16, var4 + 2, 16, 16, 8, this.c(620756991));
         Icons.draw(var1, Icons.Icon.CLOSE, var7 - 12, var4 + 6, 8, this.c(-167772161));
         this.hit("closeSettings", var7 - 16, var4 + 2, 16.0F, 16.0F, null);
      }
   }

   private void sidePanel(DrawContext var1, int var2, int var3, int var4, int var5) {
      float var6 = 1.0F - this.sideOpen;
      int var7 = Math.round(var2 + 372 + 10 - 16.0F * var6);
      this.glass(var1, var7, var3, 196, 232, 22);
      this.hit("panel", var7, var3, 196.0F, 232.0F, null);
      this.settingsHeader(var1, this.selected, var7 + 12, var3 + 12, 172, true);
      var1.fill(var7 + 12, var3 + 38, var7 + 196 - 12, var3 + 39, this.c(452984831));
      this.renderPane(var1, var7 + 12, var3 + 44, 172, 176, var4, var5);
   }

   private void popover(DrawContext var1, int var2, int var3, int var4) {
      int var5 = Math.round(Math.min(this.pane.contentHeight() * 0.76F + 52.0F, 168.0F));
      int var6 = this.listX + this.listW - 214 - 8;
      int var7 = var2 + 28 + 4;
      if (var7 + var5 > this.listY + this.listH + 30) {
         var7 = var2 - var5 - 4;
      }

      this.glass(var1, var6, var7, 214, var5, 16);
      int var8 = this.listX + this.listW - 14 - 34;
      boolean var9 = var7 > var2;
      int var10 = var9 ? var7 : var7 + var5;
      Smooth.triangle(var1, var8, var9 ? var10 - 2 : var10 + 2, 5.0F, this.c(1090519039));
      this.popRect = new float[]{var6, var7, 214.0F, var5};
      this.hit("panel", var6, var7, 214.0F, var5, null);
      this.settingsHeader(var1, this.selected, var6 + 10, var7 + 9, 194, false);
      var1.fill(var6 + 10, var7 + 34, var6 + 214 - 10, var7 + 35, this.c(452984831));
      this.renderPane(var1, var6 + 10, var7 + 40, 194, var5 - 48, var3, var4);
   }

   private void settingsPage(DrawContext var1, int var2, int var3) {
      int var4 = this.listX + 10;
      int var5 = this.listY + 8;
      String var6 = this.search.isEmpty() ? (category == Category.MOVEMENT ? "AC Off" : category.title) : "Results";
      MonoKit.chevronLeft(var1, var4 + 2, var5 + 6, this.c(-855638017));
      MonoKit.mid(var1, var6, "inter-regular.ttf", var4 + 8, var5 + 6, 5.0F, this.c(-855638017));
      this.hit("back", var4 - 4, var5 - 2, MonoKit.w(var6, "inter-regular.ttf", 5.0F) + 18.0F, 16.0F, null);
      this.settingsHeader(var1, this.selected, var4, var5 + 18, this.listW - 24, false);
      var1.fill(var4, var5 + 44, this.listX + this.listW - 14, var5 + 45, this.c(452984831));
      this.renderPane(var1, var4 + 4, var5 + 50, this.listW - 32, this.listH - 66, var2, var3);
   }

   private void row(DrawContext var1, Module var2, int var3, int var4, int var5, boolean var6, boolean var7, boolean var8) {
      if (var7 || var6) {
         Smooth.rect(var1, var3 + 4, var4, var5 - 8, 28, 11, this.c(var7 ? 402653183 : 268435455));
      }

      this.icon(var1, MonoKit.slug(var2), var3 + 11, var4 + 5, 18, -218103809);
      boolean var9 = var2 == this.binding;
      String var10 = MonoKit.fit(var2.name, "inter-bold.ttf", 5.8F, var5 - 120);
      MonoKit.mid(var1, var10, "inter-bold.ttf", var3 + 38, var4 + 10.5F, 5.8F, this.c(-167772161));
      String var11 = var9 ? "..." : MonoKit.bind(var2);
      if (!var11.isEmpty()) {
         float var12 = var3 + 38 + MonoKit.w(var10, "inter-bold.ttf", 5.8F) + 6.0F;
         int var13 = Math.max(10, Math.round(MonoKit.w(var11, "inter-bold.ttf", 4.0F)) + 7);
         Smooth.rect(var1, Math.round(var12), var4 + 5, var13, 11, 3, this.c(var9 ? 1728053247 : 654311423));
         MonoKit.midCenter(var1, var11, "inter-bold.ttf", var12 + var13 / 2.0F, var4 + 10.5F, 4.0F, this.c(-855638017));
      }

      int var17 = var3 + var5 - 14;
      MonoKit.mid(
         var1,
         MonoKit.fit(var2.description, "inter-regular.ttf", 4.4F, var5 - 38 - 14 - 22 - 26),
         "inter-regular.ttf",
         var3 + 38,
         var4 + 19.5F,
         4.4F,
         this.c(-1711276033)
      );
      int var18 = var17 - 22;
      int var14 = var4 + 7;
      boolean var15 = var2.isActive();
      Smooth.rect(var1, var18, var14, 22, 13, 6, this.c(var15 ? onColor() : 956301311));
      Smooth.rect(var1, var15 ? var18 + 11 : var18 + 2, var14 + 2, 9, 9, 4, this.c(var15 ? -14935010 : -1));
      this.hit("card", var3, var4, var5, 28.0F, var2);
      if (hasSettings(var2)) {
         int var16 = var17 - 34;
         if (var7) {
            MonoKit.chevronDown(var1, var16, var4 + 14.0F, this.c(-167772161));
         } else {
            MonoKit.chevronRight(var1, var16, var4 + 14.0F, this.c(var6 ? -855638017 : 1509949439));
         }

         this.hit("expand", var16 - 10, var4, 20.0F, 28.0F, var2);
      }

      if (!var8 && !var7) {
         var1.fill(var3 + 38, var4 + 28 - 1, var3 + var5 - 14, var4 + 28, this.c(452984831));
      }
   }

   private static boolean hasSettings(Module var0) {
      if (!MenuKit.opensMenu(var0) && !var0.bindable()) {
         for (Setting var2 : var0.getSettings()) {
            if (var2.isVisible()) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private GlassScreen.Hit hitAt(double var1, double var3) {
      for (int var5 = this.hits.size() - 1; var5 >= 0; var5--) {
         if (this.hits.get(var5).contains(var1, var3)) {
            return this.hits.get(var5);
         }
      }

      return null;
   }

   @Override
   public boolean mouseClicked(double x, double y, int b) {
      return clique_GlassScreen(dev.sober.compat.CliqueInput.de(x, y, b), dev.sober.compat.CliqueDuplo.checar(this, b));
   }

   public boolean clique_GlassScreen(dev.sober.compat.CliqueInput var1, boolean var2) {
      if (Packs.press(this, var1)) {
         return true;
      } else if (this.closing) {
         return true;
      } else {
         double var3 = var1.comp_4798() / this.z;
         double var5 = var1.comp_4799() / this.z;
         int var7 = var1.method_74245();
         if (this.binding != null) {
            this.binding = null;
            return true;
         } else {
            boolean var8 = tab != GlassScreen.Tab.MODULES && tab != GlassScreen.Tab.SKINS || this.selected != null;
            if (var8 && this.pane.click(var3 / 0.76F, var5 / 0.76F, var7, var2)) {
               return true;
            } else {
               GlassScreen.Hit var9 = this.hitAt(var3, var5);
               if (openStyle == GlassScreen.Open.POPOVER
                  && this.selected != null
                  && (var9 == null || !"panel".equals(var9.kind()) && !"toggleSel".equals(var9.kind()))
                  && (var9 == null || var9.target() != this.selected || !"expand".equals(var9.kind()))) {
                  this.selected = null;
                  this.pane.show(null);
                  if (var9 == null) {
                     return true;
                  }
               }

               if (var9 == null) {
                  if (tab == GlassScreen.Tab.SKINS) {
                     this.skins.click(var3, var5, var7);
                  }

                  return true;
               } else {
                  String var10 = var9.kind();
                  switch (var10) {
                     case "drag":
                        if (var7 == 0) {
                           this.dragging = true;
                           this.grabX = var3 - targetX;
                           this.grabY = var5 - targetY;
                        }
                        break;
                     case "close":
                        this.close();
                        break;
                     case "tab":
                        if (var9.target() != tab) {
                           this.switchTab((GlassScreen.Tab)var9.target());
                        }

                        UiSounds.click();
                        break;
                     case "cat":
                        tab = GlassScreen.Tab.MODULES;
                        category = PackLoot.choose((Category)var9.target(), this, category);
                        this.search = "";
                        this.selected = null;
                        this.pane.show(null);
                        this.scroll = 0.0F;
                        this.scrollTarget = 0.0F;
                        UiSounds.click();
                        break;
                     case "expand":
                        this.clickModule((Module)var9.target(), 1);
                        break;
                     case "toggleSel":
                        this.clickModule((Module)var9.target(), 0);
                        break;
                     case "closeSettings":
                     case "back":
                        this.selected = null;
                        this.pane.show(null);
                        UiSounds.click();
                        break;
                     case "card":
                        this.clickModule((Module)var9.target(), var7);
                  }

                  return true;
               }
            }
         }
      }
   }

   private void clickModule(Module var1, int var2) {
      if (var2 == 2) {
         this.binding = var1.bindable() ? var1 : null;
         UiSounds.click();
      } else if (var2 != 1 && !MenuKit.opensMenu(var1)) {
         var1.toggle();
         MenuKit.touch(var1);
         UiSounds.moduleToggle(var1.isActive());
         SoberClient.CONFIG.save();
      } else {
         if (this.selected == var1) {
            this.selected = null;
            this.pane.show(null);
         } else {
            this.select(var1);
         }

         UiSounds.click();
      }
   }

   @Override
   public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
      return arrasto_GlassScreen(dev.sober.compat.CliqueInput.de(x, y, b), dx, dy);
   }

   public boolean arrasto_GlassScreen(dev.sober.compat.CliqueInput var1, double var2, double var4) {
      double var6 = var1.comp_4798() / this.z;
      double var8 = var1.comp_4799() / this.z;
      if (this.dragging) {
         targetX = (float)(var6 - this.grabX);
         targetY = (float)(var8 - this.grabY);
         return true;
      } else {
         return tab == GlassScreen.Tab.SKINS && this.skins.drag(var6)
            ? true
            : this.pane.drag(var6 / 0.76F, var8 / 0.76F) || super.mouseDragged(var1.comp_4798(), var1.comp_4799(), var1.method_74245(), var2, var4);
      }
   }

   @Override
   public boolean mouseReleased(double x, double y, int b) {
      return soltar_GlassScreen(dev.sober.compat.CliqueInput.de(x, y, b));
   }

   public boolean soltar_GlassScreen(dev.sober.compat.CliqueInput var1) {
      if (this.dragging) {
         this.dragging = false;
         return true;
      } else {
         this.skins.release();
         return this.pane.release() || super.mouseReleased(var1.comp_4798(), var1.comp_4799(), var1.method_74245());
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      double var9 = mouseX / this.z;
      double var11 = mouseY / this.z;
      boolean var13 = InputUtil.isKeyPressed(this.client.getWindow().getHandle(), 341) || InputUtil.isKeyPressed(this.client.getWindow().getHandle(), 345);
      boolean var14 = InputUtil.isKeyPressed(this.client.getWindow().getHandle(), 340);
      if (tab == GlassScreen.Tab.SKINS) {
         this.skins.scroll(verticalAmount);
         return true;
      } else {
         boolean var15 = tab != GlassScreen.Tab.MODULES || this.selected != null && (var13 || this.pane.contentHeight() * 0.76F > this.expandH - 12.0F + 1.0F);
         if (var15 && this.pane.scroll(var9 / 0.76F, var11 / 0.76F, verticalAmount, var13, var14)) {
            return true;
         } else {
            if (tab == GlassScreen.Tab.MODULES) {
               this.scrollTarget = clamp(this.scrollTarget - (float)verticalAmount * 30.0F, 0.0F, Math.max(0.0F, this.content - this.listH));
            }

            return true;
         }
      }
   }

   @Override
   public boolean keyPressed(int k, int s, int m) {
      return tecla_GlassScreen(new dev.sober.compat.TeclaInput(k, s, m));
   }

   public boolean tecla_GlassScreen(dev.sober.compat.TeclaInput var1) {
      if (this.closing) {
         return true;
      } else {
         int var2 = var1.comp_4795();
         if (this.binding == null) {
            if (tab == GlassScreen.Tab.SKINS) {
               if (this.skins.key(var2)) {
                  return true;
               }
            } else if (this.pane.key(var1)) {
               return true;
            }

            if (var2 == 259 && !this.search.isEmpty()) {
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
            } else {
               MenuOptions var3 = SoberClient.MODULES.get(MenuOptions.class);
               if (var3 != null && var2 == var3.getKey() && this.search.isEmpty() && !this.pane.typing()) {
                  this.close();
                  return true;
               } else {
                  return super.keyPressed(var1.comp_4795(), var1.comp_4796(), var1.comp_4797());
               }
            }
         } else {
            this.binding.setKey(var2 != 256 && var2 != 259 && var2 != 261 ? var2 : -1);
            UiSounds.keybind(this.binding.getKey() >= 0);
            this.binding = null;
            SoberClient.CONFIG.save();
            return true;
         }
      }
   }

   @Override
   public boolean charTyped(char c, int m) {
      return caractere_GlassScreen(new dev.sober.compat.CaractereInput(c, m));
   }

   public boolean caractere_GlassScreen(dev.sober.compat.CaractereInput var1) {
      if (this.closing || !var1.method_74227()) {
         return true;
      } else if (tab == GlassScreen.Tab.SKINS) {
         this.skins.typed(var1.method_74226());
         return true;
      } else if (!this.pane.typed(var1) && tab == GlassScreen.Tab.MODULES) {
         String var2 = var1.method_74226();
         if (this.search.isEmpty() && var2.isBlank()) {
            return true;
         } else {
            if (this.search.length() < 40) {
               this.search = this.search + var2;
               this.selected = null;
               this.pane.show(null);
               this.scroll = 0.0F;
               this.scrollTarget = 0.0F;
               UiSounds.key(1.0F);
            }

            return true;
         }
      } else {
         return true;
      }
   }

   @Override
   public void close() {
      if (!this.closing) {
         this.pane.commit();
         this.binding = null;
         this.dragging = false;
         this.closing = true;
         UiSounds.close();
      }
   }

   @Override
   public void removed() {
      SoberClient.CONFIG.save();
   }

   private void moduleList(DrawContext var1, int var2, int var3, int var4, int var5) {
      if (category == Category.PACKS && this.search.isEmpty()) {
         Packs.draw(this, var1, var2 + 12, var3 + 44, 348, 176, var4, var5);
      } else {
         this.sober$originalList(var1, var2, var3, var4, var5);
      }
   }

   private record Hit(String kind, float x, float y, float w, float h, Object target) {
      boolean contains(double var1, double var3) {
         return var1 >= this.x && var3 >= this.y && var1 < this.x + this.w && var3 < this.y + this.h;
      }
   }

   public static enum Open {
      INLINE("In The List"),
      SIDE("Side Panel"),
      POPOVER("Popover"),
      PAGE("Own Page");

      private final String title;

      private Open(String var3) {
         this.title = var3;
      }

      @Override
      public String toString() {
         return this.title;
      }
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
