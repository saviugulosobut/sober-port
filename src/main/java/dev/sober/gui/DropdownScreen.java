package dev.sober.gui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.sober.ConfigSlots;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.Presets;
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
import dusk.gifts.Custom;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class DropdownScreen extends Screen implements ModuleMenu {
   private static final int CANVAS_W = 1386;
   private static final int CANVAS_H = 780;
   private static final int PANEL_W = 166;
   private static final int GAP = 12;
   private static final int HEADER_H = 34;
   private static final int BAR_H = 34;
   private static final int ROW_H = 20;
   private static final int ROW_STEP = 21;
   private static final int PAD = 6;
   private static final int PICKER_H = 150;
   private static final int BAR_W = 436;
   private static final int PILL_H = 22;
   private static final int TOP_SPACE = 76;
   private static final int POPUP_H = 254;
   private static final int GROUP_H = 13;
   private static final int TILE = 24;
   private static final int TILE_GAP = 3;
   private static final int LINK = -2829096;
   private static final ExactImage LOGO = new ExactImage("textures/brand/orbit_glow.png");
   private static final ExactImage WORDMARK = new ExactImage("textures/brand/wordmark.png");
   private static final String[] BOTTOM = new String[]{"CONFIGS", "HUD", "SETTINGS"};
   private static final int PANEL_BASE = -401270497;
   private static final int CARD_BASE = 201326591;
   private static final int CARD_HOVER_BASE = 385875967;
   private static final int SUB_BASE = 150994943;
   private static final int SUB_HOVER_BASE = 318767103;
   private static final int BORDER_BASE = 956301311;
   private static final int TEXT_BASE = -1184016;
   private static final int MUTED_BASE = -6052178;
   private static final int VALUE_BASE = 352321535;
   private static int PANEL = -401270497;
   private static int CARD = 201326591;
   private static int CARD_HOVER = 385875967;
   private static int SUB = 150994943;
   private static int SUB_HOVER = 318767103;
   private static int BORDER = 956301311;
   private static int TEXT = -1184016;
   private static int MUTED = -6052178;
   private static int ACCENT = -2762274;
   private static int VALUE = 352321535;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("soberclient-dropdown.json");
   private static final EnumMap<Category, DropdownScreen.Panel> PANELS = new EnumMap<>(Category.class);
   private static final List<DropdownScreen.Panel> ORDER = new ArrayList<>();
   private static final List<DropdownScreen.Panel> HOME = new ArrayList<>();
   private static final Set<Module> EXPANDED = new HashSet<>();
   private static final Set<ColorSetting> OPEN_COLORS = new HashSet<>();
   private final Map<Object, Float> animations = new HashMap<>();
   private final Map<DropdownScreen.Key, DropdownScreen.Timed> timed = new HashMap<>();
   private Supplier<SkinTextures> skin;
   private long frame = System.nanoTime();
   private final Map<Object, Long> pressedAt = new HashMap<>();
   private final List<DropdownScreen.Hit> hits = new ArrayList<>();
   private String search = "";
   private final TypedText searchText = new TypedText();
   private boolean searching;
   private DropdownScreen.Panel draggingPanel;
   private float grabX;
   private float grabY;
   private double pressX;
   private double pressY;
   private boolean panelMoved;
   private DropdownScreen.Hit dragging;
   private Setting<?> editing;
   private String editBuffer = "";
   private long invalidUntil;
   private Setting<?> invalidSetting;
   private Module binding;
   private KeySetting keyBinding;
   private long swallowUntil;
   private long lastFrame = System.nanoTime();
   private float delta;
   private float openProgress;
   private final long openedAt = System.nanoTime();
   private float alpha;
   private boolean closing;
   private float renderScale = 1.0F;
   private float scaleShown = -1.0F;
   private Object hoveredKey;
   private long hoverStart;
   private String tooltip;
   private boolean configOpen;
   private float popupOpen;
   private int popupX;
   private int popupY;
   private boolean renaming;
   private String renameBuffer = "";
   private int renameSlot;
   private int deleteSlot = -1;
   private long deleteAt;
   private static final int GLASS_VEIL = -2146825716;

   public static void resetLayout() {
      float var0 = layoutLeft(HOME.size());

      for (int var1 = 0; var1 < HOME.size(); var1++) {
         DropdownScreen.Panel var2 = HOME.get(var1);
         var2.x = var0 + var1 * 178;
         var2.y = 76.0F;
         var2.collapsed = false;
         var2.scrollTarget = 0.0F;
         var2.scroll = 0.0F;
      }

      EXPANDED.clear();
      OPEN_COLORS.clear();
   }

   private static float layoutLeft(int var0) {
      return (1386 - var0 * 178 + 12) / 2.0F;
   }

   private static float layoutWidth(int var0) {
      return var0 * 178 - 12;
   }

   public DropdownScreen() {
      super(Text.literal("SoberClient"));
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Override
   public void removed() {
      SoberClient.CONFIG.save();
      save();
   }

   @Override
   public void close() {
      if (!this.closing) {
         if (this.editing != null) {
            this.commitEdit();
         }

         if (this.renaming) {
            this.commitRename();
         }

         this.binding = null;
         this.closing = true;
         UiSounds.close();
      }
   }

   private static MenuOptions options() {
      return SoberClient.MODULES.get(MenuOptions.class);
   }

   private static Module configs() {
      return SoberClient.MODULES.get(Module.class);
   }

   private static int withAlpha(int var0, int var1) {
      return (Math.max(0, Math.min(255, var1)) & 0xFF) << 24 | var0 & 16777215;
   }

   private static int lerp(int var0, int var1, float var2) {
      var2 = Math.max(0.0F, Math.min(1.0F, var2));
      int var3 = var0 >>> 24;
      int var4 = var0 >> 16 & 0xFF;
      int var5 = var0 >> 8 & 0xFF;
      int var6 = var0 & 0xFF;
      int var7 = var1 >>> 24;
      int var8 = var1 >> 16 & 0xFF;
      int var9 = var1 >> 8 & 0xFF;
      int var10 = var1 & 0xFF;
      return (int)(var3 + (var7 - var3) * var2) << 24
         | (int)(var4 + (var8 - var4) * var2) << 16
         | (int)(var5 + (var9 - var5) * var2) << 8
         | (int)(var6 + (var10 - var6) * var2);
   }

   private int col(int var1) {
      return withAlpha(var1, Math.round((var1 >>> 24) * this.alpha));
   }

   private static void palette() {
      PANEL = Theme.fill(-401270497);
      CARD = Theme.tint(201326591);
      CARD_HOVER = Theme.tint(385875967);
      SUB = Theme.tint(150994943);
      SUB_HOVER = Theme.tint(318767103);
      BORDER = Theme.tint(956301311);
      TEXT = Theme.textTint(-1184016);
      MUTED = Theme.textTint(Theme.liquidGlass() ? -3749167 : -6052178);
      ACCENT = Theme.accent();
      VALUE = Theme.tint(352321535);
      if (Theme.liquidGlass()) {
         CARD = 486539263;
         CARD_HOVER = 822083583;
         SUB = 318767103;
         SUB_HOVER = 620756991;
         BORDER = 1090519039;
      }
   }

   private int panel(int var1) {
      return withAlpha(var1, Math.round((var1 >>> 24) * options().glassOpacity.get() / 100.0F));
   }

   private float approach(float var1, float var2, float var3) {
      float var4 = var1 + (var2 - var1) * (1.0F - (float)Math.exp(-this.delta * var3 * Theme.animationSpeed()));
      return Math.abs(var4 - var2) < 0.002F ? var2 : var4;
   }

   private static int millis(String var0) {
      return switch (var0) {
         case "open", "bool", "switch" -> 480;
         case "expand", "picker" -> 620;
         default -> 300;
      };
   }

   private static boolean eased(String var0) {
      return switch (var0) {
         case "open", "expand", "picker", "match" -> true;
         default -> false;
      };
   }

   private float anim(String var1, Object var2, boolean var3) {
      DropdownScreen.Key var4 = new DropdownScreen.Key(var1, var2);
      float var5 = var3 ? 1.0F : 0.0F;
      DropdownScreen.Timed var6 = this.timed.get(var4);
      if (var6 == null) {
         var6 = new DropdownScreen.Timed(var5);
         this.timed.put(var4, var6);
      } else if (var6.target != var5) {
         var6.from = var6.at(this.frame);
         var6.target = var5;
         var6.start = this.frame;
         var6.duration = Math.round((float)(millis(var1) * 1000000L) / Math.max(0.05F, Theme.animationSpeed()));
         var6.eased = eased(var1);
      }

      return var6.at(this.frame);
   }

   private float value(String var1, Object var2) {
      DropdownScreen.Timed var3 = this.timed.get(new DropdownScreen.Key(var1, var2));
      return var3 == null ? 0.0F : var3.at(this.frame);
   }

   private float press(Object var1) {
      Long var2 = this.pressedAt.get(var1);
      return var2 == null ? 0.0F : Math.max(0.0F, 1.0F - (float)(System.nanoTime() - var2) / 2.1E8F);
   }

   private float fitScale() {
      return Math.min(this.width / 1386.0F, this.height / 780.0F);
   }

   private float baseScale() {
      if (this.scaleShown < 0.0F) {
         this.scaleShown = options().guiScale.get().intValue();
      }

      return Math.max(0.2F, this.fitScale() * this.scaleShown / 100.0F);
   }

   private boolean previewingScale() {
      return this.dragging != null && this.dragging.target() == options().guiScale;
   }

   private void drawScalePreview(DrawContext var1) {
      float var2 = this.anim("scalepreview", options().guiScale, this.previewingScale());
      if (!(var2 <= 0.01F)) {
         int var3 = options().guiScale.get();
         float var4 = Math.max(0.2F, this.fitScale() * var3 / 100.0F);
         float var5 = 1386.0F * var4;
         float var6 = 780.0F * var4;
         float var7 = (this.width - var5) / 2.0F;
         float var8 = (this.height - var6) / 2.0F;
         float var9 = this.alpha;
         this.alpha = var9 * var2;
         this.rect(var1, var7, var8, var5, var6, 8, withAlpha(ACCENT, 20));
         byte var10 = 7;
         byte var11 = 5;
         int var12 = Math.round(var7);
         int var13 = Math.round(var8);
         int var14 = Math.round(var7 + var5);
         int var15 = Math.round(var8 + var6);
         int var16 = this.col(withAlpha(ACCENT, 230));

         for (int var17 = var12; var17 < var14; var17 += var10 + var11) {
            var1.fill(var17, var13, Math.min(var14, var17 + var10), var13 + 1, var16);
            var1.fill(var17, var15 - 1, Math.min(var14, var17 + var10), var15, var16);
         }

         for (int var29 = var13; var29 < var15; var29 += var10 + var11) {
            var1.fill(var12, var29, var12 + 1, Math.min(var15, var29 + var10), var16);
            var1.fill(var14 - 1, var29, var14, Math.min(var15, var29 + var10), var16);
         }

         double var30 = (int)this.client.getWindow().getScaleFactor();
         String var19 = var3 + "%";
         String var20 = Math.round(var5 * var30) + " × " + Math.round(var6 * var30);
         float var21 = 30.0F;
         float var22 = 9.0F;
         float var23 = CrispText.width(var19, menuFont(true), menuEm(var21), 0.0F);
         float var24 = CrispText.width(var20, menuFont(false), menuEm(var22), 0.0F);
         float var25 = Math.max(var23, var24) + 36.0F;
         float var26 = 58.0F;
         float var27 = this.width / 2.0F;
         float var28 = this.height / 2.0F;
         this.rect(var1, var27 - var25 / 2.0F, var28 - var26 / 2.0F, var25, var26, 12, withAlpha(1316380, 216));
         CrispText.draw(var1, var19, menuFont(true), var27 - var23 / 2.0F, var28 + 6.0F, menuEm(var21), 0.0F, this.col(-1));
         CrispText.draw(var1, var20, menuFont(false), var27 - var24 / 2.0F, var28 + 20.0F, menuEm(var22), 0.0F, this.col(withAlpha(16777215, 168)));
         CrispText.draw(var1, "New size", menuFont(false), var12 + 8, var13 + 14, menuEm(var22), 0.0F, this.col(withAlpha(ACCENT, 240)));
         this.alpha = var9;
      }
   }

   private float viewLeft() {
      return 693.0F - this.width / (2.0F * this.baseScale());
   }

   private float viewRight() {
      return 693.0F + this.width / (2.0F * this.baseScale());
   }

   private float viewTop() {
      return 390.0F - this.height / (2.0F * this.baseScale());
   }

   private float viewBottom() {
      return 390.0F + this.height / (2.0F * this.baseScale());
   }

   private double uiX(double var1) {
      return (var1 - this.width / 2.0) / this.renderScale + 693.0;
   }

   private double uiY(double var1) {
      return (var1 - this.height / 2.0) / this.renderScale + 390.0;
   }

   private void rect(DrawContext var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      if (var7 >>> 24 != 0) {
         Smooth.rect(var1, Math.round(var2), Math.round(var3), Math.round(var4), Math.round(var5), var6, this.col(var7));
      }
   }

   private void glass(DrawContext var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (Theme.liquidGlass()) {
         Smooth.liquid(var1, var2, var3, var4, var5, var6, this.alpha, true);
         Smooth.rect(var1, var2, var3, var4, var5, var6, MenuKit.alpha(-2146825716, this.alpha));
      } else {
         Smooth.rect(var1, var2, var3, var4, var5, var6, this.col(var7));
      }
   }

   private void text(DrawContext var1, String var2, int var3, int var4, int var5) {
      if (Theme.menuCrisp()) {
         ScreenStyle.crisp(var1, var2, var3, var4, 1.0F, this.col(var5), false);
      } else if (Theme.smoothFont(var2)) {
         SdfText.draw(var1, var2, var3, var4, this.col(var5));
      } else {
         var1.drawText(this.textRenderer, Theme.text(var2), var3, var4, this.col(var5), false);
      }
   }

   private int textWidth(String var1) {
      if (Theme.menuCrisp()) {
         return (int)Math.ceil(ScreenStyle.crispWidth(var1, 1.0F, false));
      } else {
         return Theme.smoothFont(var1) ? SdfText.width(var1) : this.textRenderer.getWidth(Theme.text(var1));
      }
   }

   private String fit(String var1, int var2) {
      if (var2 < 12) {
         return "";
      } else if (this.textWidth(var1) <= var2) {
         return var1;
      } else {
         while (!var1.isEmpty() && this.textWidth(var1 + "...") > var2) {
            var1 = var1.substring(0, var1.length() - 1);
         }

         return var1 + "...";
      }
   }

   private String tail(String var1, int var2) {
      while (!var1.isEmpty() && this.textWidth(var1) > var2) {
         var1 = var1.substring(1);
      }

      return var1;
   }

   private void icon(DrawContext var1, Category var2, int var3, int var4, int var5) {
      String var6 = switch (var2) {
         case BASE_FINDING -> "boxes";
         case DONUT -> "crown";
         case COMBAT -> "flame";
         case VISUALS -> "sparkles";
         case CLIENT -> "box";
         case CONFIG -> "config";
         case MOVEMENT -> "lock";
         default -> "sparkles";
      };
      dev.sober.compat.Desenho.textura(var1, Identifier.of("sober", "textures/gui/" + var6 + ".png"), var3, var4, 0.0F, 0.0F, var5, var5, 128, 128, 128, 128, this.col(-1)
      );
   }

   private void brand(DrawContext var1, int var2, int var3, int var4) {
      Smooth.brand(var1, var2, var3, var4, this.renderScale, this.col(-1));
   }

   private void hit(DropdownScreen.Kind var1, float var2, float var3, float var4, float var5, Object var6, int var7) {
      this.hits.add(new DropdownScreen.Hit(var1, var2, var3, var4, var5, var6, var7));
   }

   private void clippedHit(DropdownScreen.Kind var1, float var2, float var3, float var4, float var5, Object var6, int var7, float var8, float var9) {
      float var10 = Math.max(var3, var8);
      float var11 = Math.min(var3 + var5, var9);
      if (var11 > var10) {
         this.hits.add(new DropdownScreen.Hit(var1, var2, var10, var4, var11 - var10, var6, var7));
      }
   }

   private DropdownScreen.Hit hitAt(double var1, double var3) {
      for (int var5 = this.hits.size() - 1; var5 >= 0; var5--) {
         if (this.hits.get(var5).contains(var1, var3)) {
            return this.hits.get(var5);
         }
      }

      return null;
   }

   private static boolean inside(double var0, double var2, float var4, float var5, float var6, float var7) {
      return var0 >= var4 && var2 >= var5 && var0 < var4 + var6 && var2 < var5 + var7;
   }

   private float sinceOpen() {
      return (float)(System.nanoTime() - this.openedAt) / 1.0E9F;
   }

   private static float quint(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1 * var1 * var1;
   }

   private void chevron(DrawContext var1, float var2, float var3, float var4, float var5, int var6) {
      dev.sober.compat.Matriz2D var7 = dev.sober.compat.Matriz2D.of(var1);
      var7.pushMatrix();
      var7.translate(var2, var3);
      var7.rotate(var5);
      Smooth.triangle(var1, 0.0F, 0.0F, var4, this.col(var6));
      var7.popMatrix();
   }

   private int pillWidth(String var1) {
      return Math.round(CrispText.width(var1, menuFont(true), menuEm(8.0F), 0.5F)) + 40;
   }

   private float topY() {
      return this.viewTop() + 16.0F;
   }

   private float bottomY() {
      return this.viewBottom() - 22.0F - 12.0F;
   }

   private String[] bottomLabels() {
      return new String[]{BOTTOM[0], BOTTOM[1], "LAYOUT", BOTTOM[2]};
   }

   private int bottomWidth() {
      int var1 = 0;

      String[] var2;
      for (String var6 : var2 = this.bottomLabels()) {
         var1 += this.pillWidth(var6);
      }

      return var1 + (var2.length - 1) * 6;
   }

   private float barLeft() {
      return layoutLeft(PANELS.size());
   }

   private float barWidth() {
      return layoutWidth(PANELS.size());
   }

   private boolean inBars(double var1, double var3) {
      return inside(var1, var3, this.barLeft(), this.topY(), this.barWidth(), 34.0F)
         ? true
         : inside(var1, var3, 693.0F - this.bottomWidth() / 2.0F, this.bottomY(), this.bottomWidth(), 22.0F);
   }

   private void spaced(DrawContext var1, String var2, float var3, float var4, float var5, int var6) {
      CrispText.draw(var1, var2, menuFont(true), var3, var4, menuEm(var5), 0.5F, this.col(var6));
   }

   private static String menuFont(boolean var0) {
      return Theme.crispFile(var0);
   }

   private static float menuEm(float var0) {
      return var0 * Theme.crispScale();
   }

   private void zeroPanel(DrawContext var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8) {
      if (Theme.liquidGlass()) {
         Smooth.liquid(var1, Math.round(var2), Math.round(var3), Math.round(var4), Math.round(var5), var6, this.alpha, true);
         Smooth.rect(var1, Math.round(var2), Math.round(var3), Math.round(var4), Math.round(var5), var6, MenuKit.alpha(-2146825716, this.alpha));
      } else {
         MenuKit.shadow(var1, Math.round(var2), Math.round(var3), Math.round(var4), Math.round(var5), var6, this.alpha * 0.85F);
         this.rect(var1, var2, var3, var4, var5, var6, var7);
         Smooth.outline(var1, Math.round(var2), Math.round(var3), Math.round(var4), Math.round(var5), var6, this.col(var8));
      }
   }

   private static int groupCount(Module var0) {
      int var1 = 0;
      String var2 = null;

      for (Setting var4 : visibleSettings(var0)) {
         if (!var4.getGroup().equals(var2)) {
            var2 = var4.getGroup();
            var1++;
         }
      }

      return var1;
   }

   private List<Module> all(Category var1) {
      ArrayList var2 = new ArrayList();

      for (Module var4 : SoberClient.MODULES.all()) {
         if (var4.category == var1) {
            var2.add(var4);
         }
      }

      return var2;
   }

   private boolean matches(Module var1) {
      return this.search.isEmpty() || var1.name.toLowerCase(Locale.ROOT).contains(this.search.toLowerCase(Locale.ROOT));
   }

   private List<Module> modules(Category var1) {
      ArrayList var2 = new ArrayList();

      for (Module var4 : this.all(var1)) {
         if (this.matches(var4)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   private static List<Setting<?>> visibleSettings(Module var0) {
      ArrayList var1 = new ArrayList();

      for (Setting var3 : var0.getSettings()) {
         if (var3.isVisible()) {
            var1.add(var3);
         }
      }

      return var1;
   }

   private float settingHeight(Setting<?> var1) {
      if (var1 instanceof IntSetting) {
         return 28.0F;
      } else {
         return var1 instanceof ColorSetting var2 ? 20.0F + 150.0F * this.value("picker", var2) : 20.0F;
      }
   }

   private static int tileColumns() {
      return Math.max(1, 5);
   }

   private static int tileRows(int var0) {
      return (var0 + tileColumns() - 1) / tileColumns();
   }

   private float settingsHeight(Module var1) {
      float var2 = 4.0F;
      Status var3;
      int var4;
      if (var1 instanceof Status && (var4 = (var3 = (Status)var1).statusRows().size()) > 0) {
         var2 += 16 + var4 * 30 + 3;
      }

      int var5;
      if ((var5 = MenuKit.presetCount(var1)) > 0 && MenuKit.presetIcons(var1)) {
         var2 += 15 + tileRows(var5) * 27 + 3;
      } else if (var5 > 0) {
         var2 += 15 + var5 * 20 + 3;
      }

      for (Setting var7 : visibleSettings(var1)) {
         var2 += this.settingHeight(var7);
      }

      var2 += 13 * groupCount(var1);
      if (var1.bindable()) {
         var2 += 20.0F;
      }

      return var2 + 2.0F;
   }

   private float moduleHeight(Module var1) {
      return 21.0F + (this.settingsHeight(var1) + 4.0F) * this.value("expand", var1);
   }

   private float rowHeight(Module var1) {
      return this.moduleHeight(var1) * this.value("match", var1);
   }

   private void clampPanel(DropdownScreen.Panel var1) {
      var1.x = Math.clamp(var1.x, this.viewLeft() + 2.0F, Math.max(this.viewLeft() + 2.0F, this.viewRight() - 166.0F - 2.0F));
      var1.y = Math.clamp(var1.y, this.viewTop() + 76.0F, Math.max(this.viewTop() + 76.0F, this.viewBottom() - 34.0F - 22.0F - 30.0F));
   }

   private void front(DropdownScreen.Panel var1) {
      ORDER.remove(var1);
      ORDER.add(var1);
   }

   @Override
   public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
      if (this.client.world == null) {
         super.renderBackground(context, mouseX, mouseY, delta);
      } else {
         if (options().blur.get()) {
            net.minecraft.client.MinecraftClient.getInstance().gameRenderer.renderBlur(net.minecraft.client.MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false)); net.minecraft.client.MinecraftClient.getInstance().getFramebuffer().beginWrite(false);
         }

         int var5 = Math.round(255 * options().backgroundDim.get() / 100.0F * this.alpha * (Theme.liquidGlass() ? 0.45F : 1.0F));
         context.fill(0, 0, this.width, this.height, withAlpha(526861, var5));
         if (Theme.liquidGlass()) {
            float var6 = options().glassTint.get().intValue() / 100.0F * this.alpha;
            int var7 = Theme.glassTint();
            context.fillGradient(0, 0, this.width, this.height, withAlpha(var7, Math.round(80.0F * var6)), withAlpha(656912, Math.round(112.0F * var6)));
         }
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      palette();
      long var5 = System.nanoTime();
      this.delta = Math.min(0.06F, (float)(var5 - this.lastFrame) / 1.0E9F);
      this.lastFrame = var5;
      this.frame = var5;
      this.openProgress = this.approach(this.openProgress, this.closing ? 0.0F : 1.0F, this.closing ? 11.0F : 6.5F);
      if (this.closing && this.openProgress < 0.025F) {
         this.client.setScreen(null);
      } else {
         this.alpha = 1.0F - (float)Math.pow(1.0F - this.openProgress, 3.0);
         if (this.scaleShown < 0.0F) {
            this.scaleShown = options().guiScale.get().intValue();
         }

         if (!this.previewingScale()) {
            this.scaleShown = this.approach(this.scaleShown, options().guiScale.get().intValue(), 11.0F);
         }

         float var7;
         this.renderScale = var7 = this.baseScale();
         this.hits.clear();
         this.tooltip = null;
         dev.sober.compat.Matriz2D var8 = dev.sober.compat.Matriz2D.of(context);
         var8.pushMatrix();
         var8.translate(this.width / 2.0F, this.height / 2.0F);
         var8.scale(var7, var7);
         var8.translate(-693.0F, -390.0F);
         int var9 = (int)Math.round(this.uiX(mouseX));
         int var10 = (int)Math.round(this.uiY(mouseY));
         DropdownScreen.Panel var11 = this.topPanel(var9, var10);
         boolean var12 = true;

         for (DropdownScreen.Panel var14 : new ArrayList<>(ORDER)) {
            this.clampPanel(var14);
            if (!var12) {
               context.draw();
            }

            var12 = false;
            boolean var15 = var14 == var11 || this.draggingPanel == var14;
            float var16 = Math.max(0.0F, Math.min(1.0F, (this.sinceOpen() - var14.category.ordinal() * 0.075F) / 0.95F));
            float var17 = var16 - 1.0F;
            float var18 = 1.0F + 2.1F * var17 * var17 * var17 + 1.1F * var17 * var17;
            float var19 = quint(var16 * 1.5F);
            float var20 = this.alpha;
            this.alpha = var20 * var19;
            var8.pushMatrix();
            var8.translate(0.0F, 54.0F * (1.0F - var18));
            this.drawPanel(context, var14, var15 ? var9 : Integer.MIN_VALUE, var15 ? var10 : Integer.MIN_VALUE);
            var8.popMatrix();
            this.alpha = var20;
         }

         context.draw();
         this.drawTopBar(context, var9, var10);
         this.drawBottomBar(context, var9, var10);
         this.drawConfigPopup(context, var9, var10);
         var8.popMatrix();
         context.draw();
         this.drawScalePreview(context);
         context.draw();
         Notifications.render(context, true);
         context.draw();
         this.drawTooltip(context, mouseX, mouseY);
      }

      Custom.tab(context, mouseX, mouseY);
   }

   private DropdownScreen.Panel topPanel(double var1, double var3) {
      if (this.inBars(var1, var3)) {
         return null;
      } else if (this.popupOpen > 0.5F && inside(var1, var3, this.popupX, this.popupY, 436.0F, 254.0F)) {
         return null;
      } else {
         for (int var5 = ORDER.size() - 1; var5 >= 0; var5--) {
            DropdownScreen.Panel var6 = ORDER.get(var5);
            if (inside(var1, var3, var6.x, var6.y, 166.0F, Math.max(34.0F, var6.height))) {
               return var6;
            }
         }

         return null;
      }
   }

   private void drawPanel(DrawContext var1, DropdownScreen.Panel var2, int var3, int var4) {
      List var5 = this.all(var2.category);
      int var6 = 0;

      for (Module var8 : (Iterable<Module>)(Iterable)var5) {
         boolean var9 = this.matches(var8);
         if (var9) {
            var6++;
         }

         this.anim("match", var8, var9);
         boolean var10 = EXPANDED.contains(var8);
         this.anim("expand", var8, var10);
         if (var10 || !(this.value("expand", var8) < 0.01F)) {
            for (Setting var12 : var8.getSettings()) {
               if (var12 instanceof ColorSetting var13) {
                  this.anim("picker", var13, OPEN_COLORS.contains(var13));
               }
            }
         }
      }

      int var32 = Math.round(var2.x);
      int var33 = Math.round(var2.y);
      float var34 = this.anim("open", var2.category, !var2.collapsed);
      float var35 = 0.0F;

      for (Module var38 : (Iterable<Module>)(Iterable)var5) {
         var35 += this.rowHeight(var38);
      }

      float var37 = 6.0F + var35;
      if (var6 == 0) {
         var37 = Math.max(28.0F, var37);
      }

      float var39 = Math.max(40.0F, this.bottomY() - 12.0F - (var33 + 34));
      var2.content = var37;
      var2.view = Math.min(var37, var39);
      var2.scrollTarget = Math.clamp(var2.scrollTarget, 0.0F, Math.max(0.0F, var37 - var2.view));
      var2.scroll = this.approach(var2.scroll, var2.scrollTarget, 10.0F);
      float var40 = var2.view * var34;
      int var14 = 34 + Math.round(var40);
      var2.height = var14;
      this.hit(DropdownScreen.Kind.PANEL, var32, var33, 166.0F, var14, var2, 0);
      this.zeroPanel(var1, var32, var33, 166.0F, var14, 9, PANEL, 587202559);
      if (!Theme.liquidGlass() && var34 > 0.05F) {
         this.rect(var1, var32 + 10, var33 + 32, 146.0F, 1.0F, 0, withAlpha(ACCENT, Math.round(96.0F * var34)));
      }

      boolean var15 = inside(var3, var4, var32, var33, 166.0F, 34.0F);
      float var16 = this.anim("header", var2.category, var15 || this.draggingPanel == var2);
      if (var16 > 0.01F) {
         this.rect(var1, var32 + 4, var33 + 4, 158.0F, 26.0F, 4, withAlpha(16777215, Math.round(12.0F * var16)));
      }

      this.icon(var1, var2.category, var32 + 12, var33 + 11, 12);
      String var17 = this.fit(var2.category.title.toUpperCase(Locale.ROOT), 106);
      this.spaced(var1, var17, var32 + 32, var33 + 20.5F, 9.2F, -1);
      float var18 = Math.max(var16, 1.0F - var34);
      if (var18 > 0.01F) {
         this.chevron(
            var1,
            var32 + 166 - 15,
            var33 + 17.0F,
            5.0F,
            (float)((Math.PI / 2) + (Math.PI / 2) * var34),
            withAlpha(lerp(MUTED, TEXT, var16), Math.round(255.0F * var18))
         );
      }

      this.hit(DropdownScreen.Kind.HEADER, var32, var33, 166.0F, 34.0F, var2, 0);
      if (var15) {
         this.hover(var2.category, "Drag to move. Click to fold the panel in or out.");
      }

      if (!(var40 < 0.5F)) {
         int var19 = var33 + 34 - 2;
         int var20 = var19 + Math.round(var40);
         var1.enableScissor(var32, var19, var32 + 166, var20);
         float var21 = var19 - var2.scroll;
         float var22 = this.sinceOpen() - var2.category.ordinal() * 0.075F - 0.22F;
         int var23 = 0;

         for (Module var25 : (Iterable<Module>)(Iterable)var5) {
            float var26 = this.rowHeight(var25);
            if (!(var26 < 0.5F)) {
               int var27 = Math.max(var19, Math.round(var21));
               int var28 = Math.min(var20, Math.round(var21 + var26));
               if (var28 > var27) {
                  float var29 = quint((var22 - var23 * 0.022F) / 0.6F);
                  float var30 = this.alpha;
                  this.alpha = var30 * var29;
                  boolean var31 = this.value("match", var25) < 1.0F;
                  if (var31) {
                     var1.enableScissor(var32, var27, var32 + 166, var28);
                  }

                  this.drawModule(var1, var25, var32, var21, var2.content > var2.view + 1.0F ? 6 : 0, var3, var4, var31 ? var27 : var19, var31 ? var28 : var20);
                  if (var31) {
                     var1.disableScissor();
                  }

                  this.alpha = var30;
               }

               var21 += var26;
               var23++;
            }
         }

         float var41;
         if (var6 == 0 && (var41 = 1.0F - Math.min(1.0F, var35 / 21.0F)) > 0.01F) {
            this.text(var1, this.search.isEmpty() ? "Empty" : "No matches", var32 + 12, var19 + 9, withAlpha(MUTED, Math.round(255.0F * var41)));
         }

         var1.disableScissor();
         if (var2.content > var2.view + 1.0F) {
            float var42 = Math.max(16.0F, var40 * var2.view / var2.content);
            float var43 = var19 + (var40 - var42) * (var2.scroll / Math.max(1.0F, var2.content - var2.view));
            this.rect(var1, var32 + 166 - 7, var43 + 2.0F, 2.5F, var42 - 6.0F, 1, 1023410175);
         }
      }
   }

   private String fitCrisp(String var1, String var2, float var3, float var4) {
      if (CrispText.width(var1, var2, var3, 0.0F) <= var4) {
         return var1;
      } else {
         while (var1.length() > 1 && CrispText.width(var1 + "...", var2, var3, 0.0F) > var4) {
            var1 = var1.substring(0, var1.length() - 1);
         }

         return var1 + "...";
      }
   }

   private void drawModule(DrawContext var1, Module var2, int var3, float var4, int var5, int var6, int var7, int var8, int var9) {
      int var10 = var3 + 6;
      int var11 = 154 - var5;
      int var12 = Math.round(var4);
      boolean var13 = var6 >= var10 && var6 < var10 + var11 && var7 >= Math.max(var4, (float)var8) && var7 < Math.min(var4 + 20.0F, (float)var9);
      boolean var14 = var13 && var6 >= var10 + var11 - 22;
      float var15 = this.anim("module", var2, var13);
      boolean var16 = false;
      float var17 = this.anim("enabled", var2, var16 || var2.isActive());
      float var18;
      float var19;
      float var20 = Math.max(var17, (var19 = Math.max(var15 * 0.6F, (var18 = this.value("expand", var2)) * 0.6F)) * 0.6F);
      if (var20 > 0.01F && !var16) {
         this.rect(var1, var10, var12, var11, 20.0F, 5, withAlpha(16777215, Math.round(14.0F * var19)));
         if (var17 > 0.01F) {
            this.rect(var1, var10, var12, var11, 20.0F, 5, withAlpha(ACCENT, Math.round(48.0F * var17)));
            Smooth.outline(var1, var10, var12, var11, 20, 5, this.col(withAlpha(ACCENT, Math.round(84.0F * var17))));
            this.rect(var1, var10 + 2, var12 + 5, 2.0F, 10.0F, 1, withAlpha(ACCENT, Math.round(255.0F * var17)));
         }
      }

      float var21;
      if ((var21 = this.press(var2)) > 0.0F) {
         this.rect(var1, var10, var12, var11, 20.0F, 3, withAlpha(16777215, Math.round(255.0F * var21 * 0.12F)));
      }

      String var22 = menuFont(var17 > 0.5F);
      int var23 = lerp(lerp(Theme.liquidGlass() ? -3091238 : -3946546, -1512722, var15), -1, var17);
      String var24 = this.fitCrisp(Theme.label(var2.name), var22, menuEm(8.8F), var11 - (var16 ? 52 : 30));
      CrispText.draw(var1, var24, var22, var10 + 7, var12 + 13.4F, menuEm(8.8F), 0.1F, this.col(var23));
      float var25 = Math.max(var14 ? 1.0F : 0.0F, var18);
      float var26 = var10 + var11 - 12;
      float var27 = var12 + 10.0F;
      if (var16) {
         float var28 = CrispText.width("OPEN", menuFont(true), menuEm(8.0F), 0.4F);
         CrispText.draw(
            var1,
            "OPEN",
            menuFont(true),
            var10 + var11 - 8 - var28,
            var12 + 13.2F,
            menuEm(8.0F),
            0.4F,
            this.col(lerp(-2829096, -1, Math.max(var15, this.configOpen ? 1.0F : 0.0F)))
         );
      } else if (var25 > 0.01F) {
         this.chevron(var1, var26, var27, 4.0F, (float)((Math.PI / 2) + (Math.PI / 2) * var18), withAlpha(lerp(MUTED, TEXT, var18), Math.round(255.0F * var25)));
      } else {
         float var29 = 1.8F + 0.4F * var17;
         Smooth.softDot(var1, var26, var27, var29, this.col(lerp(1023410175, ACCENT | 0xFF000000, var17)));
      }

      this.clippedHit(DropdownScreen.Kind.MODULE, var10, var4, var11, 20.0F, var2, 0, var8, var9);
      if (!var16) {
         this.clippedHit(DropdownScreen.Kind.MORE, var10 + var11 - 22, var4, 22.0F, 20.0F, var2, 0, var8, var9);
      }

      if (var13) {
         this.hover(var2, var2.description);
      }

      if (var18 > 0.01F) {
         this.drawModuleSettings(var1, var2, var3, var4 + 21.0F, var18, var6, var7, var8, var9);
      }
   }

   private void drawModuleSettings(DrawContext var1, Module var2, int var3, float var4, float var5, int var6, int var7, int var8, int var9) {
      float var10 = this.settingsHeight(var2);
      float var11 = var10 * var5;
      int var12 = Math.max(var8, Math.round(var4));
      int var13 = Math.min(var9, Math.round(var4 + var11));
      if (var13 > var12) {
         var1.enableScissor(var3, var12, var3 + 166, var13);
         this.rect(var1, var3 + 6, var4, 154.0F, var10, 4, 939524096);
         int var14 = var3 + 6 + 4;
         short var15 = 146;
         float var16 = var4 + 4.0F;
         if (var2.bindable()) {
            boolean var17 = var6 >= var14 && var6 < var14 + var15 && var7 >= Math.max(var16, (float)var12) && var7 < Math.min(var16 + 18.0F, (float)var13);
            boolean var18 = this.binding == var2;
            float var19 = this.anim("bind", var2, var17 || var18);
            this.rect(var1, var14, var16, var15, 18.0F, 4, lerp(CARD, CARD_HOVER, var19));
            this.text(var1, Theme.label("Keybind"), var14 + 7, Math.round(var16 + 5.0F), MUTED);
            String var20 = this.fit(var18 ? "Press a key" : MenuKit.keyName(var2.getKey()), var15 - 70);
            int var21 = this.textWidth(var20) + 10;
            this.rect(var1, var14 + var15 - 3 - var21, var16 + 3.0F, var21, 12.0F, 3, var18 ? withAlpha(ACCENT, 85) : VALUE);
            this.text(var1, var20, var14 + var15 - 3 - var21 + 5, Math.round(var16 + 5.0F), var18 ? TEXT : MUTED);
            this.clippedHit(DropdownScreen.Kind.BIND, var14, var16, var15, 18.0F, var2, 0, var12, var13);
            if (var17) {
               this.hover("bind" + var2.name, "Click, then press a key. Escape or Delete removes the bind.");
            }

            var16 += 20.0F;
         }

         Status var31;
         List var32;
         if (var2 instanceof Status && !(var32 = (var31 = (Status)var2).statusRows()).isEmpty()) {
            this.text(var1, this.fit(var31.statusTitle(), var15 - 6), var14 + 3, Math.round(var16 + 4.0F), MUTED);
            var16 += 16.0F;

            for (int var33 = 0; var33 < var32.size(); var33++) {
               Status.Row var35 = (Status.Row)var32.get(var33);
               boolean var39 = var6 >= var14 && var6 < var14 + var15 && var7 >= Math.max(var16, (float)var12) && var7 < Math.min(var16 + 28.0F, (float)var13);
               float var22 = this.anim("status", var2.name + var33, var39);
               this.rect(var1, var14, var16, var15, 28.0F, 4, lerp(CARD, CARD_HOVER, var22));
               float var23 = this.press("status" + var33);
               if (var23 > 0.0F) {
                  this.rect(var1, var14, var16, var15, 28.0F, 6, withAlpha(ACCENT, Math.round(255.0F * var23 * 0.22F)));
               }

               int var24 = this.textWidth(var35.badge()) + 10;
               this.rect(var1, var14 + var15 - 5 - var24, var16 + 7.0F, var24, 14.0F, 7, var35.badgeColor());
               this.text(var1, var35.badge(), var14 + var15 - 5 - var24 + 5, Math.round(var16 + 10.0F), -1);
               this.text(var1, this.fit(var35.title(), var15 - var24 - 18), var14 + 7, Math.round(var16 + 4.0F), TEXT);
               this.text(var1, this.fit(var35.detail(), var15 - var24 - 18), var14 + 7, Math.round(var16 + 16.0F), lerp(MUTED, ACCENT, var22));
               this.clippedHit(DropdownScreen.Kind.STATUS, var14, var16, var15, 28.0F, var35.link(), var33, var12, var13);
               if (var39) {
                  this.hover("status" + var2.name + var33, var31.statusDescription());
               }

               var16 += 30.0F;
            }

            var16 += 3.0F;
         }

         int var34;
         if ((var34 = MenuKit.presetCount(var2)) > 0 && MenuKit.presetIcons(var2)) {
            this.text(var1, "PRESETS", var14 + 3, Math.round(var16 + 4.0F), MUTED);
            var16 += 15.0F;
            int var37 = tileColumns();
            float var41 = var14 + (var15 - (var37 * 27 - 3)) / 2.0F;

            for (int var44 = 0; var44 < var34; var44++) {
               float var47 = var41 + var44 % var37 * 27;
               float var50 = var16 + var44 / var37 * 27;
               if (!(var50 + 24.0F < var12) && !(var50 > var13)) {
                  boolean var25 = MenuKit.presetActive(var2, var44);
                  boolean var26 = var6 >= var47
                     && var6 < var47 + 24.0F
                     && var7 >= Math.max(var50, (float)var12)
                     && var7 < Math.min(var50 + 24.0F, (float)var13);
                  float var27 = this.anim("preset", var2.name + var44, var26);
                  this.rect(var1, var47, var50, 24.0F, 24.0F, 5, lerp(CARD, CARD_HOVER, var27));
                  if (var25) {
                     Smooth.outline(var1, Math.round(var47), Math.round(var50), 24, 24, 5, this.col(ACCENT));
                  }

                  MenuKit.presetItem(var1, MenuKit.presetIcon(var2, var44), var47 + 12.0F, var50 + 12.0F - var27, 18.0F + 2.0F * var27);
                  this.clippedHit(DropdownScreen.Kind.PRESET, var47, var50, 24.0F, 24.0F, var2, var44, var12, var13);
                  if (var26) {
                     this.hover("preset" + var2.name + var44, MenuKit.presetName(var2, var44));
                  }
               }
            }

            var16 += tileRows(var34) * 27 + 3;
         } else if (var34 > 0) {
            this.text(var1, "PRESETS", var14 + 3, Math.round(var16 + 4.0F), MUTED);
            var16 += 15.0F;

            for (int var36 = 0; var36 < var34; var36++) {
               boolean var40 = MenuKit.presetActive(var2, var36);
               boolean var43 = var6 >= var14 && var6 < var14 + var15 && var7 >= Math.max(var16, (float)var12) && var7 < Math.min(var16 + 18.0F, (float)var13);
               float var46 = this.anim("preset", var2.name + var36, var43);
               this.rect(var1, var14, var16, var15, 18.0F, 4, var40 ? ACCENT : lerp(CARD, CARD_HOVER, var46));
               this.text(var1, this.fit(MenuKit.presetName(var2, var36), var15 - 16), var14 + 7, Math.round(var16 + 5.0F), var40 ? -16182498 : TEXT);
               this.clippedHit(DropdownScreen.Kind.PRESET, var14, var16, var15, 18.0F, var2, var36, var12, var13);
               if (var43 && var2 instanceof Presets var49) {
                  this.hover("preset" + var2.name + var36, var49.presetDescription());
               }

               var16 += 20.0F;
            }

            var16 += 3.0F;
         }

         String var38 = null;

         for (Setting var45 : visibleSettings(var2)) {
            if (!var45.getGroup().equals(var38)) {
               var38 = var45.getGroup();
               this.text(var1, this.fit(var38.toUpperCase(Locale.ROOT), var15 - 8), var14 + 3, Math.round(var16 + 3.0F), withAlpha(MUTED, 192));
               var16 += 13.0F;
            }

            float var48;
            if (var16 + (var48 = this.settingHeight(var45)) >= var12 && var16 <= var13) {
               this.drawSetting(var1, var45, var14, var16, var15, var6, var7, var12, var13);
            }

            var16 += var48;
         }

         var1.disableScissor();
      }
   }

   private void drawSetting(DrawContext var1, Setting<?> var2, int var3, float var4, int var5, int var6, int var7, int var8, int var9) {
      float var10;
      if (var2 instanceof ColorSetting var11) {
         var10 = this.value("picker", var11);
      } else {
         var10 = 0.0F;
      }

      int var12 = var2 instanceof IntSetting ? 26 : 18;
      int var13 = var12 + Math.round(150.0F * var10);
      int var14 = Math.round(var4);
      boolean var15 = var6 >= var3 && var6 < var3 + var5 && var7 >= Math.max(var4, (float)var8) && var7 < Math.min(var4 + var12, (float)var9);
      float var16 = this.anim("setting", var2, var15);
      this.rect(var1, var3, var14, var5, var13, 4, lerp(CARD, CARD_HOVER, var16));
      float var17 = this.press(var2);
      if (var17 > 0.0F) {
         this.rect(var1, var3, var14, var5, var12, 4, withAlpha(ACCENT, Math.round(255.0F * var17 * 0.2F)));
      }

      if (var15) {
         this.hover(var2, var2.description);
      }

      if (var2 instanceof BoolSetting var18) {
         this.text(var1, this.fit(var2.name, var5 - 40), var3 + 7, var14 + 5, TEXT);
         float var20 = this.anim("bool", var2, var18.get());
         int var21 = var3 + var5 - 26;
         float var22 = 1.0F - 0.06F * var16;
         dev.sober.compat.Matriz2D var23 = dev.sober.compat.Matriz2D.of(var1);
         var23.pushMatrix();
         var23.translate(var21 + 10, var14 + 9);
         var23.scale(var22, var22);
         var23.translate(-(var21 + 10), -(var14 + 9));
         this.rect(var1, var21, var14 + 4, 20.0F, 10.0F, 5, BORDER);
         if (var20 > 0.0F) {
            var1.enableScissor(var21, var14 + 4, var21 + Math.round(20.0F * var20), var14 + 14);
            this.rect(var1, var21, var14 + 4, 20.0F, 10.0F, 5, ACCENT);
            var1.disableScissor();
         }

         this.rect(var1, var21 + 2 + 10.0F * var20, var14 + 6, 6.0F, 6.0F, 3, -1);
         var23.popMatrix();
      } else if (var2 instanceof IntSetting var19) {
         String var27 = var19.display();
         int var30 = this.textWidth(var27) + 10;
         this.text(var1, this.fit(var2.name, var5 - 18 - var30), var3 + 7, var14 + 5, TEXT);
         this.rect(var1, var3 + var5 - 3 - var30, var14 + 3, var30, 12.0F, 3, VALUE);
         this.text(var1, var27, var3 + var5 - 3 - var30 + 5, var14 + 5, TEXT);
         int var33 = var3 + 7;
         int var36 = var5 - 14;
         this.rect(var1, var33, var14 + 19, var36, 2.0F, 1, BORDER);
         float var24 = (float)(var19.get() - var19.min) / Math.max(1, var19.max - var19.min);
         float var25 = this.approach(this.animations.getOrDefault(new DropdownScreen.Key("slider", var2), var24), var24, 20.0F);
         this.animations.put(new DropdownScreen.Key("slider", var2), var25);
         if (var25 > 0.0F) {
            this.rect(var1, var33, var14 + 19, Math.max(2.0F, var36 * var25), 2.0F, 1, ACCENT);
         }

         int var26 = var33 + Math.round((var36 - 8) * var25);
         this.rect(var1, var26 - 1, var14 + 15, 10.0F, 10.0F, 5, 855638016);
         this.rect(var1, var26, var14 + 16, 8.0F, 8.0F, 4, -1);
      } else {
         if (var2 instanceof ColorSetting var29) {
            boolean var32 = this.editing == var2;
            boolean var35 = this.invalidSetting == var2 && System.currentTimeMillis() < this.invalidUntil;
            String var39 = var32 ? this.editBuffer + "|" : var29.display();
            int var43 = Math.max(this.textWidth("#DDDDDD|"), this.textWidth(var39)) + 10;
            int var46 = var3 + var5 - 21 - var43;
            this.text(var1, this.fit(var2.name, var5 - 30 - var43), var3 + 7, var14 + 5, TEXT);
            this.rect(var1, var46, var14 + 3, var43, 12.0F, 3, var35 ? -11525341 : VALUE);
            this.text(var1, var39, var46 + 5, var14 + 5, var32 ? TEXT : MUTED);
            this.rect(var1, var3 + var5 - 17, var14 + 2, 14.0F, 14.0F, 5, 1090519039);
            this.rect(var1, var3 + var5 - 16, var14 + 3, 12.0F, 12.0F, 4, var29.get().packed() | 0xFF000000);
            if (var10 > 0.01F) {
               this.drawPicker(var1, var29, var3, var14, var5, var10, var8, var9);
            }

            this.clippedHit(DropdownScreen.Kind.SETTING, var3, var4, var5, var12, var2, 0, var8, var9);
            this.clippedHit(DropdownScreen.Kind.HEX, var46, var4 + 2.0F, var43, 14.0F, var2, 0, var8, var9);
            return;
         }

         boolean var28 = this.editing == var2;
         boolean var31 = var28 && System.currentTimeMillis() < this.invalidUntil;
         String var34;
         if (var2 instanceof BlockListSetting var37) {
            int var40 = var37.get().size();
            var34 = var40 == 0 ? "Pick" : var40 + " blocks";
         } else if (var28) {
            var34 = this.tail(this.editBuffer, var5 / 2 - 16) + "|";
         } else if (this.keyBinding == var2) {
            var34 = "Press a key";
         } else {
            String var41;
            if (var2 instanceof EnumSetting var44) {
               var41 = var44.display();
            } else {
               var41 = var2.display();
            }

            var34 = var41;
         }

         boolean var38 = var2 instanceof EnumSetting;
         int var42 = var38 ? 10 : 0;
         int var45 = var28 ? var5 / 2 : Math.max(30, Math.min(var5 / 2 + var42, this.textWidth(var34) + 12 + var42));
         int var47 = var3 + var5 - 3 - var45;
         this.text(var1, this.fit(var2.name, var5 - var45 - 14), var3 + 7, var14 + 5, TEXT);
         this.rect(var1, var47, var14 + 3, var45, 12.0F, 3, var31 ? -11525341 : VALUE);
         this.text(var1, this.fit(var34, var45 - 10 - var42), var47 + 6, var14 + 5, TEXT);
         if (var38) {
            this.chevron(var1, var47 + var45 - 7, var14 + 9, 4.0F, (float) Math.PI, MUTED);
         }
      }

      this.clippedHit(DropdownScreen.Kind.SETTING, var3, var4, var5, var12, var2, 0, var8, var9);
   }

   private void drawPicker(DrawContext var1, ColorSetting var2, int var3, int var4, int var5, float var6, int var7, int var8) {
      float[] var9 = var2.hsv();
      byte var10 = 96;
      int var11 = var3 + (var5 - var10) / 2;
      int var12 = var4 + 22;
      ColorWheel.draw(var1, var11, var12, var10, var9[2], this.alpha);
      double var13 = var9[0] * Math.PI * 2.0;
      double var15 = var9[1] * (var10 / 2.0 - 1.0);
      int var17 = var11 + var10 / 2 + (int)Math.round(Math.cos(var13) * var15);
      int var18 = var12 + var10 / 2 + (int)Math.round(Math.sin(var13) * var15);
      Smooth.circle(var1, var17, var18, 4, this.col(-1));
      Smooth.circle(var1, var17, var18, 3, this.col(0xFF000000 | Color.fromHsv(var9[0], var9[1], 1.0F, 255).packed()));
      if (var6 > 0.95F) {
         this.clippedHit(DropdownScreen.Kind.WHEEL, var11, var12, var10, var10, var2, 0, var7, var8);
      }

      int var19 = var3 + 8;
      int var20 = var5 - 16;

      for (int var21 = 0; var21 < 2; var21++) {
         int var22 = var12 + var10 + 18 + var21 * 24;
         int var23 = var21 == 0 ? -16777216 : var2.get().packed() & 16777215;
         int var24 = 0xFF000000 | (var21 == 0 ? Color.fromHsv(var9[0], var9[1], 1.0F, 255).packed() : var2.get().packed());
         this.text(var1, this.fit(var21 == 0 ? "Brightness" : "Alpha", var20), var19, var22 - 10, MUTED);
         Smooth.horizontalGradient(var1, var19 + 3, var22, var19 + var20 - 3, var22 + 5, this.col(var23), this.col(var24));
         Smooth.rect(var1, var19, var22, 5, 5, 2, this.col(var23));
         Smooth.rect(var1, var19 + var20 - 5, var22, 5, 5, 2, this.col(var24));
         float var25 = var21 == 0 ? var9[2] : var2.get().a() / 255.0F;
         Smooth.circle(var1, var19 + Math.round(var20 * var25), var22 + 2, 5, this.col(1426063360));
         Smooth.circle(var1, var19 + Math.round(var20 * var25), var22 + 2, 4, this.col(TEXT));
         if (var6 > 0.95F) {
            this.clippedHit(
               var21 == 0 ? DropdownScreen.Kind.BRIGHTNESS : DropdownScreen.Kind.ALPHA, var19 - 4, var22 - 4, var20 + 8, 13.0F, var2, var21, var7, var8
            );
         }
      }
   }

   private void pill(DrawContext var1, String var2, int var3, int var4, int var5, boolean var6, int var7, int var8) {
      boolean var9 = inside(var7, var8, var3, var4, var5, 22.0F);
      float var10 = this.anim("pill", var2, var9);
      this.zeroPanel(var1, var3, var4, var5, 22.0F, 4, this.panel(PANEL), lerp(452984831, 1090519039, Math.max(var10, var6 ? 1.0F : 0.0F)));
      if (var10 > 0.01F) {
         this.rect(var1, var3, var4, var5, 22.0F, 4, withAlpha(16777215, Math.round(14.0F * var10)));
      }

      if (var6) {
         Smooth.outline(var1, var3, var4, var5, 22, 4, this.col(-1929379841));
      }

      float var11;
      if ((var11 = this.press("pill" + var2)) > 0.0F) {
         this.rect(var1, var3, var4, var5, 22.0F, 4, withAlpha(16777215, Math.round(255.0F * var11 * 0.14F)));
      }
      Icons.Icon var12 = switch (var2) {
         case "CONFIGS" -> Icons.Icon.CHEST;
         case "HUD" -> Icons.Icon.WINDOW;
         case "LAYOUT" -> Icons.Icon.GRID;
         default -> Icons.Icon.GEAR;
      };
      int var13 = lerp(-922746881, -1, Math.max(var10, var6 ? 1.0F : 0.0F));
      Icons.draw(var1, var12, var3 + 10, var4 + 6, 10, this.col(var13));
      this.spaced(var1, var2, var3 + 27, var4 + 11.0F + 3.0F, 8.0F, var13);
   }

   private void drawTopBar(DrawContext var1, int var2, int var3) {
      float var4 = this.topY();
      float var5 = this.barLeft();
      float var6 = this.barWidth();
      float var7 = 18.0F;
      float var8 = var7 / LOGO.aspect();
      LOGO.draw(var1, var5 - 2.0F, var4 + (34.0F - var7) / 2.0F, var8, this.col(-1));
      float var9 = 25.0F;
      float var10 = var9 / WORDMARK.aspect();
      WORDMARK.draw(var1, var5 + var8 + 3.0F, var4 + (34.0F - var9) / 2.0F, var10, this.col(-1));
      String var11 = this.client.getSession() == null ? "Player" : this.client.getSession().getUsername();
      float var12 = Math.max(200.0F, 52.0F + CrispText.width(var11, menuFont(true), menuEm(9.4F), 0.0F) + 20.0F);
      float var13 = var5 + var6 - var12;
      this.zeroPanel(var1, var13, var4, var12, 34.0F, 5, this.panel(PANEL), 452984831);

      try {
         if (this.skin == null) {
            this.skin = () -> this.client.getSkinProvider().getSkinTextures(this.client.getGameProfile());
         }

         SkinTextures var14 = this.skin.get();
         Module var15 = SoberClient.MODULES.get(Module.class);
         if (var14 != null && var15 != null && false) {
            var14 = null;
         }

         if (var14 != null && this.alpha > 0.6F) {
            Avatars.draw(var1, var14, Math.round(var13 + 8.0F), Math.round(var4 + 6.0F), 22);
         }
      } catch (RuntimeException var25) {
      }

      CrispText.draw(var1, var11, menuFont(true), var13 + 38.0F, var4 + 15.0F, menuEm(9.4F), 0.0F, this.col(-1));
      this.spaced(var1, this.client.world != null ? "IN GAME" : "IN MENU", var13 + 38.0F, var4 + 26.0F, 7.0F, -1593835521);
      float var26 = Math.max(var5 + 166.0F + 12.0F + 120.0F, var5 + var8 + var10 + 16.0F);
      float var27 = var13 - 28.0F - var26;
      boolean var16 = inside(var2, var3, var26, var4, var27, 34.0F);
      float var17 = this.anim("searchfocus", "search", this.searching);
      float var18 = this.anim("searchhover", "search", var16);
      this.zeroPanel(var1, var26, var4, var27, 34.0F, 5, this.panel(PANEL), lerp(lerp(452984831, 822083583, var18), -1929379841, var17));
      int var19 = this.col(lerp(-1426063361, -1, var17));
      int var20 = Math.round(var26 + 14.0F);
      int var21 = Math.round(var4 + 17.0F);
      var1.fill(var20, var21 - 4, var20 + 8, var21 - 3, var19);
      var1.fill(var20, var21, var20 + 5, var21 + 1, var19);
      var1.fill(var20, var21 + 4, var20 + 5, var21 + 5, var19);
      Smooth.ring(var1, var20 + 9, var21 + 1, 3, var19);
      var1.fill(var20 + 11, var21 + 4, var20 + 13, var21 + 5, var19);
      int var22 = 0;
      if (!this.search.isEmpty()) {
         for (DropdownScreen.Panel var24 : ORDER) {
            var22 += this.modules(var24.category).size();
         }
      }

      String var28 = this.search.isEmpty() ? "" : var22 + (var22 == 1 ? " RESULT" : " RESULTS");
      float var29 = var28.isEmpty() ? 0.0F : CrispText.width(var28, menuFont(true), menuEm(7.4F), 0.5F) + 14.0F;
      if (!var28.isEmpty()) {
         this.spaced(var1, var28, var26 + var27 - 12.0F - var29 + 14.0F, var4 + 17.0F + 2.8F, 7.4F, -1258291201);
      }

      this.searchText.sync(this.search, var0 -> CrispText.width(var0, menuFont(true), menuEm(8.6F), 0.3F));
      this.searchText
         .draw(
            var1,
            var26 + 36.0F,
            var4 + 17.0F - 3.6F,
            var27 - 52.0F - var29,
            8.0F,
            this.searching,
            "SEARCH MODULES",
            -1,
            -1090519041,
            -1,
            this.alpha,
            var0 -> CrispText.width(var0, menuFont(true), menuEm(8.6F), 0.3F),
            (var1x, var2x, var3x, var4x, var5x) -> CrispText.draw(var1x, var2x, menuFont(true), var3x, var4x + 6.9F, menuEm(8.6F), 0.3F, this.col(var5x))
         );
      this.hit(DropdownScreen.Kind.SEARCH, var26, var4, var27, 34.0F, null, 0);
   }

   private void drawBottomBar(DrawContext var1, int var2, int var3) {
      int var4 = Math.round(this.bottomY());
      int var5 = Math.round(693.0F - this.bottomWidth() / 2.0F);
      String[] var6 = this.bottomLabels();

      for (int var7 = 0; var7 < var6.length; var7++) {
         String var8 = var6[var7];
         int var9 = this.pillWidth(var8);
         boolean var10 = var7 == 0 && this.configOpen;
         this.pill(var1, var8, var5, var4, var9, var10, var2, var3);
         boolean var11 = inside(var2, var3, var5, var4, var9, 22.0F);
         switch (var7) {
            case 2:
               this.hit(DropdownScreen.Kind.LAYOUT, var5, var4, var9, 22.0F, null, 0);
               if (var11) {
                  this.hover("layout", "Opens the chat so you can drag, resize and reset your HUD cards.");
               }
               break;
            default:
               byte var12 = (byte)(var7 == 3 ? 2 : var7);
               this.hit(DropdownScreen.Kind.BOTTOM, var5, var4, var9, 22.0F, BOTTOM[var12], var12);
               if (var11) {
                  String var13 = "bottom" + var12;

                  this.hover(var13, switch (var12) {
                     case 0 -> "Opens your configs: save, activate, rename, delete, export and import.";
                     case 1 -> "Opens the HUD settings in the Client panel.";
                     default -> "Opens the menu settings: style, colors, fonts and sounds.";
                  });
               }
         }

         var5 += var9 + 6;
      }
   }

   private void reveal(Module var1) {
      if (var1 != null) {
         DropdownScreen.Panel var2 = PANELS.get(var1.category);
         if (var2 != null) {
            this.search = "";
            this.searching = false;
            var2.collapsed = false;
            this.front(var2);
            EXPANDED.add(var1);
            float var3 = 0.0F;

            for (Module var5 : this.modules(var2.category)) {
               if (var5 == var1) {
                  break;
               }

               var3 += this.moduleHeight(var5);
            }

            var2.scrollTarget = var3;
            UiSounds.click();
            save();
         }
      }
   }

   private void drawConfigPopup(DrawContext var1, int var2, int var3) {
      this.popupOpen = this.approach(this.popupOpen, this.configOpen ? 1.0F : 0.0F, 14.0F);
      if (!(this.popupOpen < 0.01F)) {
         int var4 = Math.round(475.0F);
         short var5 = 436;
         int var6 = Math.round(this.bottomY() - 8.0F - 254.0F + (1.0F - this.popupOpen) * 12.0F);
         this.popupX = var4;
         this.popupY = var6;
         float var7 = this.alpha;
         this.alpha = var7 * this.popupOpen;
         boolean var8 = this.popupOpen > 0.5F;
         if (var8) {
            this.hit(DropdownScreen.Kind.PANEL, var4, var6, var5, 254.0F, null, 0);
         }

         this.glass(var1, var4, var6, var5, 254, 10, this.panel(PANEL));
         this.rect(var1, var4 + 9, var6 + 9, 22.0F, 22.0F, 7, CARD);
         this.icon(var1, Category.CONFIG, var4 + 13, var6 + 13, 14);
         this.text(var1, "CONFIGS", var4 + 38, var6 + 16, TEXT);
         this.configButton(var1, "+ ADD CONFIG", -1, var4 + var5 - 196, var6 + 8, 106, 24, 6, var2, var3, var8);
         this.configButton(var1, "IMPORT", -1, var4 + var5 - 84, var6 + 8, 76, 24, 5, var2, var3, var8);
         Module var9 = configs();
         int var10 = ConfigSlots.active();
         int var11 = var4 + 9;
         int var12 = var5 - 18;
         int var13 = var6 + 42;
         int var14 = 0;

         for (int var15 = 0; var15 < 5; var15++) {
            if (!ConfigSlots.empty(var15)) {
               var14++;
               boolean var16 = var10 == var15;
               int var17 = var11 + var12 - 8 - 200 - 12;
               int var18 = var17 - 12 - (var11 + 13);
               boolean var19 = var8 && inside(var2, var3, var11, var13, var12, 34.0F);
               float var20 = this.anim("cslot", var15, var19);
               this.rect(var1, var11, var13, var12, 34.0F, 4, lerp(CARD, CARD_HOVER, var20));
               if (var16) {
                  this.rect(var1, var11, var13, var12, 34.0F, 4, withAlpha(ACCENT, 34));
                  this.rect(var1, var11 + 4, var13 + 9, 3.0F, 16.0F, 1, ACCENT);
               }

               if (this.renaming && this.renameSlot == var15) {
                  int var28 = Math.max(60, var18);
                  this.rect(var1, var11 + 9, var13 + 4, var28, 14.0F, 5, VALUE);
                  this.text(var1, this.tail(this.renameBuffer, var28 - 14) + "|", var11 + 13, var13 + 7, TEXT);
               } else {
                  int var21 = this.textWidth("ACTIVE") + 12;
                  String var22 = this.fit(ConfigSlots.name(var15), var18 - (var16 ? var21 + 6 : 0));
                  this.text(var1, var22, var11 + 13, var13 + 7, TEXT);
                  if (var16) {
                     int var23 = var11 + 13 + this.textWidth(var22) + 6;
                     this.rect(var1, var23, var13 + 5, var21, 12.0F, 6, ACCENT);
                     this.text(var1, "ACTIVE", var23 + 6, var13 + 7, -16182498);
                  }
               }

               this.text(var1, this.fit(ConfigSlots.enabledCount(var15) + " modules", var18), var11 + 13, var13 + 21, MUTED);
               if (var8) {
                  this.hit(DropdownScreen.Kind.CONFIG_SLOT, var11, var13, var17 - var11 - 4, 34.0F, null, var15);
               }

               if (var19 && var2 < var17 - 4) {
                  this.hover("cslot" + var15, "Double click the name to rename this config.");
               }

               this.configButton(var1, "LOAD", var15, var17, var13 + 6, 50, 22, 1, var2, var3, var8);
               this.configButton(var1, "SAVE", var15, var17 + 54, var13 + 6, 50, 22, 0, var2, var3, var8);
               this.configButton(var1, "SHARE", var15, var17 + 108, var13 + 6, 50, 22, 2, var2, var3, var8);
               this.configButton(var1, "DELETE", var15, var17 + 162, var13 + 6, 50, 22, 4, var2, var3, var8);
               var13 += 38;
            }
         }

         if (var14 == 0) {
            String var24 = "NO CONFIGS YET";
            this.text(var1, var24, var4 + (var5 - this.textWidth(var24)) / 2, var6 + 110, TEXT);
            String var26 = this.fit("Save your setup with + Add Config, or copy a code like SC-123456 and press Import.", var5 - 24);
            this.text(var1, var26, var4 + (var5 - this.textWidth(var26)) / 2, var6 + 126, MUTED);
         }

         short var25 = 196;
         this.drawSetting(var1, null, var4 + var5 - 9 - var25, var6 + 254 - 22, var25, var2, var3, var6, var6 + 254);
         String var27 = false ? "Connecting..." : "Double click a name to rename it.";
         this.text(var1, this.fit(var27, var5 - 32 - var25), var4 + 12, var6 + 254 - 16, MUTED);
         this.alpha = var7;
      }
   }

   private void configButton(DrawContext var1, String var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, boolean var11) {
      String var12;
      boolean var13;
      float var14;
      boolean var10000;
      label83: {
         var12 = var8 + ":" + var3;
         var13 = var11 && inside(var9, var10, var4, var5, var6, var7);
         var14 = this.anim("caction", var12, var13);
         if (var8 == 4) {
            configs();
            if (false) {
               configs();
               if (0 == var3) {
                  var10000 = true;
                  break label83;
               }
            }
         }

         var10000 = false;
      }

      boolean var15 = var10000;
      boolean var16 = var8 == 6 || var8 == 1 && ConfigSlots.active() != var3;
      int var17 = var15 ? -7721158 : (var16 ? ACCENT : lerp(CARD, CARD_HOVER, var14));
      float var18 = 1.0F - 0.06F * var14;
      dev.sober.compat.Matriz2D var19 = dev.sober.compat.Matriz2D.of(var1);
      var19.pushMatrix();
      var19.translate(var4 + var6 / 2.0F, var5 + var7 / 2.0F);
      var19.scale(var18, var18);
      var19.translate(-(var4 + var6 / 2.0F), -(var5 + var7 / 2.0F));
      this.rect(var1, var4, var5, var6, var7, 4, var17);
      if (var8 == 4 && !var15) {
         Smooth.outline(var1, var4, var5, var6, var7, 6, this.col(-1864346005));
      }

      if ((var15 || var16) && var14 > 0.01F) {
         this.rect(var1, var4, var5, var6, var7, 6, withAlpha(16777215, Math.round(36.0F * var14)));
      }

      float var20;
      if ((var20 = this.press("caction" + var12)) > 0.0F) {
         this.rect(var1, var4, var5, var6, var7, 6, withAlpha(var16 ? 16777215 : ACCENT, Math.round(255.0F * var20 * 0.22F)));
      }

      String var21 = var15 ? "SURE?" : var2;
      this.text(var1, var21, var4 + (var6 - this.textWidth(var21)) / 2, var5 + (var7 - 8) / 2, var16 ? -16182498 : TEXT);
      var19.popMatrix();
      if (var11) {
         this.hit(DropdownScreen.Kind.CONFIG_ACTION, var4, var5, var6, var7, var3, var8);
      }

      if (var13) {
         this.hover("caction" + var12, "");
      }
   }

   private void startRename(int var1) {
      configs();
      this.renaming = true;
      this.renameSlot = var1;
      this.renameBuffer = ConfigSlots.name(var1);
      this.searching = false;
   }

   private void commitRename() {
      this.renaming = false;
      ConfigSlots.rename(this.renameSlot, this.renameBuffer);
   }

   private void configAction(int action, Object target) {
      int slot = target instanceof Integer i ? i : -1;
      if (action == 6) {
         int free = ConfigSlots.firstEmpty();
         if (free < 0) {
            say("Os 5 slots estao cheios.");
         } else {
            ConfigSlots.save(free);
         }
      } else if (action == 5) {
         int free = ConfigSlots.firstEmpty();
         if (free < 0 || !ConfigSlots.importJson(free, this.client.keyboard.getClipboard())) {
            say("Nao importei: copie um codigo SC- e deixe um slot livre.");
         } else {
            say("Importado. Aperte LOAD para usar.");
         }
      } else if (slot >= 0 && action == 0) {
         ConfigSlots.save(slot);
         say("Salvo.");
      } else if (slot >= 0 && action == 1) {
         ConfigSlots.activate(slot);
         say("Carregado.");
      } else if (slot >= 0 && action == 2) {
         this.client.keyboard.setClipboard(ConfigSlots.export(slot));
         say("Codigo copiado.");
      } else if (slot >= 0 && action == 4) {
         if (this.deleteSlot == slot && System.currentTimeMillis() - this.deleteAt < 3000L) {
            ConfigSlots.delete(slot);
            this.deleteSlot = -1;
         } else {
            this.deleteSlot = slot;
            this.deleteAt = System.currentTimeMillis();
            say("Aperte DELETE de novo para apagar.");
         }
      }
   }

   private void say(String text) {
      if (this.client.player != null) {
         this.client.player.sendMessage(net.minecraft.text.Text.literal("[Sober] " + text), false);
      }
   }

   private void hover(Object var1, String var2) {
      if (var1 != this.hoveredKey && (this.hoveredKey == null || !this.hoveredKey.equals(var1))) {
         this.hoveredKey = var1;
         this.hoverStart = System.currentTimeMillis();
         if (var1 instanceof Module || var1 instanceof Category) {
            UiSounds.hover();
         }
      }

      this.tooltip = var2;
   }

   private void drawTooltip(DrawContext var1, int var2, int var3) {
      if (this.tooltip == null) {
         this.hoveredKey = null;
      } else if (!this.tooltip.isEmpty() && this.dragging == null && this.draggingPanel == null && System.currentTimeMillis() - this.hoverStart >= 600L) {
         float var4 = Math.min(1.0F, (float)(System.currentTimeMillis() - this.hoverStart - 600L) / 150.0F);
         float var5 = this.renderScale;
         int var6 = Math.round(var2 / var5);
         int var7 = Math.round(var3 / var5);
         int var8 = Math.round(this.width / var5);
         int var9 = Math.round(this.height / var5);
         List var10 = this.wrap(this.tooltip, 190);
         int var11 = 0;

         for (String var13 : (Iterable<String>)(Iterable)var10) {
            var11 = Math.max(var11, this.textWidth(var13));
         }

         int var19 = var10.size() * 11 + 9;
         int var20 = Math.max(4, Math.min(var6 + 12, var8 - var11 - 18));
         int var14 = Math.max(4, Math.min(var7 + 14, var9 - var19 - 6));
         float var15 = this.alpha;
         this.alpha = var15 * var4;
         dev.sober.compat.Matriz2D.of(var1).pushMatrix();
         dev.sober.compat.Matriz2D.of(var1).scale(var5, var5);
         this.rect(var1, var20, var14, var11 + 14, var19, 6, -266263510);
         int var16 = var14 + 7;

         for (String var18 : (Iterable<String>)(Iterable)var10) {
            this.text(var1, var18, var20 + 7, var16, -2301722);
            var16 += 11;
         }

         dev.sober.compat.Matriz2D.of(var1).popMatrix();
         this.alpha = var15;
      }
   }

   private List<String> wrap(String var1, int var2) {
      ArrayList var3 = new ArrayList();
      StringBuilder var4 = new StringBuilder();

      for (String var8 : var1.split(" ")) {
         String var9 = var4.isEmpty() ? var8 : var4 + " " + var8;
         if (this.textWidth(var9) > var2 && !var4.isEmpty()) {
            var3.add(var4.toString());
            var4 = new StringBuilder(var8);
         } else {
            var4 = new StringBuilder(var9);
         }
      }

      if (!var4.isEmpty()) {
         var3.add(var4.toString());
      }

      return var3;
   }

   private void toggleCollapse(DropdownScreen.Panel var1) {
      var1.collapsed = !var1.collapsed;
      UiSounds.click();
      save();
   }

   private void toggleExpand(Module var1) {
      if (!EXPANDED.remove(var1)) {
         EXPANDED.add(var1);
      }

      if (this.editing != null) {
         this.commitEdit();
      }

      this.binding = null;
      UiSounds.click();
   }

   @Override
   public boolean mouseClicked(double x, double y, int b) {
      return clique_DropdownScreen(dev.sober.compat.CliqueInput.de(x, y, b), dev.sober.compat.CliqueDuplo.checar(this, b));
   }

   public boolean clique_DropdownScreen(dev.sober.compat.CliqueInput var1, boolean var2) {
      if (Custom.enter(this, var1)) {
         return true;
      } else if (!this.closing && !(this.openProgress < 0.8F)) {
         double var3 = this.uiX(var1.comp_4798());
         double var5 = this.uiY(var1.comp_4799());
         int var7 = var1.method_74245();
         DropdownScreen.Hit var8 = this.hitAt(var3, var5);
         if (this.editing != null && (var8 == null || var8.target() != this.editing)) {
            this.commitEdit();
         }

         if (this.binding != null && (var8 == null || var8.kind() != DropdownScreen.Kind.BIND)) {
            this.binding = null;
         }

         if (this.keyBinding != null && (var8 == null || var8.target() != this.keyBinding)) {
            this.keyBinding = null;
         }

         if (var8 == null || var8.kind() != DropdownScreen.Kind.SEARCH) {
            this.searching = false;
         }

         if (this.renaming && (var8 == null || var8.kind() != DropdownScreen.Kind.CONFIG_SLOT)) {
            this.commitRename();
         }

         if (var8 == null) {
            this.configOpen = false;
            return super.mouseClicked(var1.comp_4798(), var1.comp_4799(), var1.method_74245());
         } else {
            switch (var8.kind()) {
               case HEADER:
                  DropdownScreen.Panel var9 = (DropdownScreen.Panel)var8.target();
                  this.front(var9);
                  if (var7 == 0) {
                     this.draggingPanel = var9;
                     this.grabX = (float)(var3 - var9.x);
                     this.grabY = (float)(var5 - var9.y);
                     this.pressX = var3;
                     this.pressY = var5;
                     this.panelMoved = false;
                  } else if (var7 == 1) {
                     this.toggleCollapse(var9);
                  }
                  break;
               case MODULE:
                  Module var10 = (Module)var8.target();
                  this.pressedAt.put(var10, System.nanoTime());
                  if (false && var7 == 0) {
                     this.configOpen = !this.configOpen;
                     UiSounds.click();
                  } else if (var7 == 1 || var10 instanceof MenuOptions) {
                     this.toggleExpand(var10);
                  } else if (var7 == 2) {
                     EXPANDED.add(var10);
                     this.binding = var10;
                     UiSounds.click();
                  } else if (var7 == 0) {
                     var10.toggle();
                     UiSounds.moduleToggle(var10.isActive());
                     SoberClient.CONFIG.save();
                  }
                  break;
               case SETTING:
                  this.clickSetting(var8, var3, var7);
                  break;
               case HEX:
                  ColorSetting var11 = (ColorSetting)var8.target();
                  if (var7 == 1) {
                     var11.reset();
                     this.editing = null;
                     SoberClient.CONFIG.save();
                  } else if (this.editing != var11) {
                     this.editing = var11;
                     this.editBuffer = var11.display();
                  }

                  UiSounds.click();
                  break;
               case PRESET:
                  MenuKit.selectPreset((Module)var8.target(), var8.index());
                  UiSounds.click();
                  SoberClient.CONFIG.save();
                  break;
               case BIND:
                  this.binding = this.binding == var8.target() ? null : (Module)var8.target();
                  UiSounds.click();
                  break;
               case WHEEL:
               case BRIGHTNESS:
               case ALPHA:
                  this.dragging = var8;
                  this.updateDrag(var8, var3, var5);
                  break;
               case SEARCH:
                  this.searching = true;
                  break;
               case LAYOUT:
                  UiSounds.click();
                  Module var12 = SoberClient.MODULES.get(Module.class);
                  boolean var13 = false;
                  this.client.setScreen(new ChatScreen(""));
                  Notifications.push(
                     "HUD",
                     var13
                        ? "Drag your HUD cards to move them, scroll to resize, right click to reset the size."
                        : "Turn on the HUD and Chat Editing in the HUD settings to move your HUD cards.",
                     Notifications.Type.INFO
                  );
                  break;
               case BOTTOM:
                  this.pressedAt.put("pill" + var8.target(), System.nanoTime());
                  if (var8.index() == 0) {
                     this.configOpen = !this.configOpen;
                     UiSounds.click();
                  } else {
                     this.configOpen = false;
                     this.reveal((Module)(var8.index() == 1 ? SoberClient.MODULES.get(Module.class) : options()));
                  }
                  break;
               case MORE:
                  this.pressedAt.put(var8.target(), System.nanoTime());
                  this.toggleExpand((Module)var8.target());
                  break;
               case CONFIGS:
                  this.configOpen = !this.configOpen;
                  UiSounds.click();
                  break;
               case CONFIG_SLOT:
                  if (var2 && !this.renaming) {
                     this.startRename(var8.index());
                     UiSounds.click();
                  }
                  break;
               case CONFIG_ACTION:
                  this.pressedAt.put("caction" + var8.index() + ":" + var8.target(), System.nanoTime());
                  UiSounds.click();
                  this.configAction(var8.index(), var8.target());
                  break;
               case STATUS:
                  this.pressedAt.put("status" + var8.index(), System.nanoTime());
                  UiSounds.click();
                  MenuKit.openLink((String)var8.target());
                  break;
               case PANEL:
                  if (var8.target() instanceof DropdownScreen.Panel var14) {
                     this.front(var14);
                  }
            }

            return true;
         }
      } else {
         return true;
      }
   }

   private void clickSetting(DropdownScreen.Hit var1, double var2, int var4) {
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
            this.client.setScreen(new BlockPickerScreen(this, var12));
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

   private void updateDrag(DropdownScreen.Hit var1, double var2, double var4) {
      if (var1.target() instanceof IntSetting var6) {
         double var14 = var1.x() + 7.0F;
         double var10 = var1.w() - 14.0F;
         double var12 = Math.max(0.0, Math.min(1.0, (var2 - var14 - 4.0) / (var10 - 8.0)));
         var6.set((int)Math.round(var6.min + var12 * (var6.max - var6.min)));
      } else if (var1.target() instanceof ColorSetting var7) {
         if (var1.kind() == DropdownScreen.Kind.WHEEL) {
            float[] var16 = ColorWheel.pick(var2, var4, Math.round(var1.x()), Math.round(var1.y()), Math.round(var1.w()));
            float var9 = var7.hsv()[2];
            var7.setHsv(var16[0], var16[1], var9 < 0.05F ? 1.0F : var9);
         } else {
            double var17 = Math.max(0.0, Math.min(1.0, (var2 - (var1.x() + 4.0F)) / (var1.w() - 8.0F)));
            if (var1.kind() == DropdownScreen.Kind.BRIGHTNESS) {
               float[] var18 = var7.hsv();
               var7.setHsv(var18[0], var18[1], (float)var17);
            } else {
               var7.setAlpha((int)Math.round(var17 * 255.0));
            }
         }
      }
   }

   @Override
   public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
      return arrasto_DropdownScreen(dev.sober.compat.CliqueInput.de(x, y, b), dx, dy);
   }

   public boolean arrasto_DropdownScreen(dev.sober.compat.CliqueInput var1, double var2, double var4) {
      double var6 = this.uiX(var1.comp_4798());
      double var8 = this.uiY(var1.comp_4799());
      if (this.draggingPanel != null) {
         if (!this.panelMoved && Math.hypot(var6 - this.pressX, var8 - this.pressY) < 3.0) {
            return true;
         } else {
            this.panelMoved = true;
            float var10 = (float)(var6 - this.grabX);
            float var11 = (float)(var8 - this.grabY);
            if (!this.client.isFinishedLoading()) {
               for (DropdownScreen.Panel var13 : ORDER) {
                  if (var13 != this.draggingPanel) {
                     if (Math.abs(var11 - var13.y) < 6.0F) {
                        var11 = var13.y;
                     }

                     if (Math.abs(var10 - var13.x) < 6.0F) {
                        var10 = var13.x;
                     }

                     if (Math.abs(var10 - (var13.x + 166.0F + 12.0F)) < 6.0F) {
                        var10 = var13.x + 166.0F + 12.0F;
                     }

                     if (Math.abs(var10 + 166.0F + 12.0F - var13.x) < 6.0F) {
                        var10 = var13.x - 166.0F - 12.0F;
                     }
                  }
               }
            }

            this.draggingPanel.x = var10;
            this.draggingPanel.y = var11;
            this.clampPanel(this.draggingPanel);
            return true;
         }
      } else if (this.dragging != null) {
         this.updateDrag(this.dragging, var6, var8);
         return true;
      } else {
         return super.mouseDragged(var1.comp_4798(), var1.comp_4799(), var1.method_74245(), var2, var4);
      }
   }

   @Override
   public boolean mouseReleased(double x, double y, int b) {
      return soltar_DropdownScreen(dev.sober.compat.CliqueInput.de(x, y, b));
   }

   public boolean soltar_DropdownScreen(dev.sober.compat.CliqueInput var1) {
      if (this.draggingPanel != null) {
         if (!this.panelMoved) {
            this.toggleCollapse(this.draggingPanel);
         }

         this.draggingPanel = null;
         save();
         return true;
      } else if (this.dragging != null) {
         this.dragging = null;
         SoberClient.CONFIG.save();
         return true;
      } else {
         return super.mouseReleased(var1.comp_4798(), var1.comp_4799(), var1.method_74245());
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (this.closing) {
         return true;
      } else {
         double var9 = this.uiX(mouseX);
         double var11 = this.uiY(mouseY);
         int var13 = verticalAmount > 0.0 ? 1 : -1;
         DropdownScreen.Hit var14 = this.hitAt(var9, var11);
         boolean var15 = InputUtil.isKeyPressed(this.client.getWindow().getHandle(), 341);
         boolean var16 = InputUtil.isKeyPressed(this.client.getWindow().getHandle(), 340);
         Object var17;
         if (var15 && var14 != null && (var17 = var14.target()) instanceof IntSetting) {
            IntSetting var19 = (IntSetting)var17;
            var19.set(var19.get() + var13 * (var16 ? 10 : 1));
            return true;
         } else if (this.popupOpen > 0.5F && inside(var9, var11, this.popupX, this.popupY, 436.0F, 254.0F)) {
            return true;
         } else {
            DropdownScreen.Panel var18 = this.topPanel(var9, var11);
            if (var18 != null && !var18.collapsed && var18.content > var18.view) {
               var18.scrollTarget = Math.clamp(var18.scrollTarget - var13 * 21, 0.0F, Math.max(0.0F, var18.content - var18.view));
               UiSounds.key(0.3F);
            }

            return true;
         }
      }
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
      } else {
         Setting var6 = this.editing;
         ColorSetting var4;
         if (var6 instanceof ColorSetting && !(var4 = (ColorSetting)var6).setHex(this.editBuffer)) {
            this.invalidSetting = var4;
            this.invalidUntil = System.currentTimeMillis() + 600L;
         }
      }

      this.editing = null;
      SoberClient.CONFIG.save();
   }

   @Override
   public boolean keyPressed(int k, int s, int m) {
      return tecla_DropdownScreen(new dev.sober.compat.TeclaInput(k, s, m));
   }

   public boolean tecla_DropdownScreen(dev.sober.compat.TeclaInput var1) {
      if (this.closing) {
         return true;
      } else {
         int var2 = var1.comp_4795();
         if (this.binding != null) {
            this.binding.setKey(var2 != 256 && var2 != 259 && var2 != 261 ? var2 : -1);
            UiSounds.keybind(this.binding.getKey() >= 0);
            this.binding = null;
            this.swallowUntil = System.currentTimeMillis() + 150L;
            SoberClient.CONFIG.save();
            return true;
         } else if (this.keyBinding != null) {
            if (var2 != 256) {
               this.keyBinding.bind(var2 != 259 && var2 != 261 ? var2 : -1);
            }

            UiSounds.keybind(this.keyBinding.get() >= 0);
            this.keyBinding = null;
            this.swallowUntil = System.currentTimeMillis() + 150L;
            SoberClient.CONFIG.save();
            return true;
         } else if (this.renaming) {
            switch (var2) {
               case 86:
                  if (var1.method_75377()) {
                     String var3 = this.renameBuffer + this.client.keyboard.getClipboard().replace("\n", "").replace("\r", "");
                     this.renameBuffer = var3.length() > 32 ? var3.substring(0, 32) : var3;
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
         } else if (this.editing != null) {
            switch (var2) {
               case 86:
                  if (var1.method_75377()) {
                     this.editBuffer = this.editBuffer + this.client.keyboard.getClipboard().replace("\n", "").replace("\r", "");
                  }
                  break;
               case 256:
                  this.commitEdit();
                  break;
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
         } else if (var2 == 259 && !this.search.isEmpty()) {
            this.search = this.search.substring(0, this.search.length() - 1);
            this.searching = true;
            UiSounds.key(0.7F);
            return true;
         } else if (var2 != 256) {
            if (var2 == options().getKey() && this.search.isEmpty()) {
               this.close();
               return true;
            } else {
               return super.keyPressed(var1.comp_4795(), var1.comp_4796(), var1.comp_4797());
            }
         } else {
            if (this.searching || !this.search.isEmpty()) {
               this.search = "";
               this.searching = false;
            } else if (this.configOpen) {
               this.configOpen = false;
               UiSounds.close();
            } else {
               this.close();
            }

            return true;
         }
      }
   }

   @Override
   public boolean charTyped(char c, int m) {
      return caractere_DropdownScreen(new dev.sober.compat.CaractereInput(c, m));
   }

   public boolean caractere_DropdownScreen(dev.sober.compat.CaractereInput var1) {
      if (!this.closing && var1.method_74227()) {
         if (System.currentTimeMillis() < this.swallowUntil) {
            this.swallowUntil = 0L;
            return true;
         } else if (this.renaming) {
            if (this.renameBuffer.length() < 32) {
               this.renameBuffer = this.renameBuffer + var1.method_74226();
            }

            return true;
         } else if (this.editing != null) {
            String var5 = var1.method_74226();
            if (this.editing instanceof ColorSetting) {
               if (this.editBuffer.length() < 9 && var5.matches("[#0-9a-fA-FxX]")) {
                  this.editBuffer = this.editBuffer + var5.toUpperCase(Locale.ROOT);
               }
            } else if (this.editBuffer.length() < 100) {
               this.editBuffer = this.editBuffer + var5;
            }

            return true;
         } else {
            String var2 = var1.method_74226();
            if (this.search.isEmpty() && var2.isBlank()) {
               return true;
            } else {
               if (this.search.length() < 40) {
                  this.search = this.search + var2;
                  this.searching = true;
                  UiSounds.key(1.0F);

                  for (DropdownScreen.Panel var4 : ORDER) {
                     var4.scrollTarget = 0.0F;
                  }
               }

               return true;
            }
         }
      } else {
         return true;
      }
   }

   private static void load() {
      if (Files.exists(FILE)) {
         try {
            JsonObject var0 = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!var0.has("version") || var0.get("version").getAsInt() != 8) {
               return;
            }

            for (DropdownScreen.Panel var2 : PANELS.values()) {
               if (var0.has(var2.category.name())) {
                  JsonObject var3 = var0.getAsJsonObject(var2.category.name());
                  var2.x = var3.get("x").getAsFloat();
                  var2.y = var3.get("y").getAsFloat();
                  var2.collapsed = var3.has("collapsed") && var3.get("collapsed").getAsBoolean();
               }
            }
         } catch (Exception var4) {
         }
      }
   }

   private static void save() {
      try {
         JsonObject var0 = new JsonObject();
         var0.addProperty("version", 8);

         for (DropdownScreen.Panel var2 : PANELS.values()) {
            JsonObject var3 = new JsonObject();
            var3.addProperty("x", Math.round(var2.x));
            var3.addProperty("y", Math.round(var2.y));
            var3.addProperty("collapsed", var2.collapsed);
            var0.add(var2.category.name(), var3);
         }

         Files.createDirectories(FILE.getParent());
         Files.writeString(FILE, GSON.toJson(var0), StandardCharsets.UTF_8);
      } catch (Exception var4) {
      }
   }

   static {
      ArrayList var0 = new ArrayList();

      for (Category var4 : Category.values()) {
         if (var4 != Category.CONFIG) {
            var0.add(var4);
         }
      }

      EnumMap var7 = new EnumMap<>(Category.class);

      for (Module var10 : SoberClient.MODULES.all()) {
         ((java.util.Map<Category, Integer>)var7).merge(var10.category, 1, Integer::sum);
      }

      var0.sort(Comparator.<Category>comparingInt(var1 -> -(Integer)var7.getOrDefault(var1, 0)).thenComparing(var0x -> var0x.title));
      var0.add(Category.CONFIG);
      float var9 = layoutLeft(var0.size());
      int var11 = 0;

      for (Category var5 : (Iterable<Category>)(Iterable)var0) {
         DropdownScreen.Panel var6 = new DropdownScreen.Panel(var5, var9 + var11++ * 178, 76.0F);
         PANELS.put(var5, var6);
         ORDER.add(var6);
         HOME.add(var6);
      }

      load();
   }

   private record Hit(DropdownScreen.Kind kind, float x, float y, float w, float h, Object target, int index) {
      boolean contains(double var1, double var3) {
         return var1 >= this.x && var3 >= this.y && var1 < this.x + this.w && var3 < this.y + this.h;
      }
   }

   private record Key(String tag, Object target) {
   }

   private static enum Kind {
      HEADER,
      MODULE,
      SETTING,
      HEX,
      PRESET,
      BIND,
      WHEEL,
      BRIGHTNESS,
      ALPHA,
      SEARCH,
      LAYOUT,
      BOTTOM,
      MORE,
      CONFIGS,
      CONFIG_SLOT,
      CONFIG_ACTION,
      STATUS,
      PANEL;
   }

   private static final class Panel {
      final Category category;
      float x;
      float y;
      boolean collapsed;
      float scroll;
      float scrollTarget;
      float content;
      float view;
      float height;

      Panel(Category var1, float var2, float var3) {
         this.category = var1;
         this.x = var2;
         this.y = var3;
      }
   }

   private static final class Timed {
      float from;
      float target;
      long start;
      long duration;
      boolean eased;

      Timed(float var1) {
         this.from = this.target = var1;
      }

      float at(long var1) {
         long var3 = var1 - this.start;
         if (this.duration > 0L && var3 < this.duration) {
            float var5 = (float)var3 / (float)this.duration;
            float var6 = var5 - 1.0F;
            float var7;
            if (this.eased && this.target > this.from) {
               var7 = 1.0F + 2.0F * var6 * var6 * var6 + 1.0F * var6 * var6;
            } else if (this.eased) {
               var7 = var5 < 0.5F ? 4.0F * var5 * var5 * var5 : 1.0F - (float)Math.pow(-2.0F * var5 + 2.0F, 3.0) / 2.0F;
            } else {
               var7 = 1.0F - var6 * var6 * var6 * var6;
            }

            return this.from + (this.target - this.from) * var7;
         } else {
            return this.target;
         }
      }
   }
}
