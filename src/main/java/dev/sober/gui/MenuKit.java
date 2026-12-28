package dev.sober.gui;

import dev.sober.compat.gpu.BlendFunction;
import dev.sober.compat.gpu.RenderPipeline;
import dev.sober.compat.gpu.RenderPipeline.Snippet;
import dev.sober.compat.gpu.DepthTestFunction;
import net.minecraft.client.render.VertexFormat.DrawMode;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.Presets;
import dev.sober.render.Color;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import dev.sober.compat.gpu.UniformType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public final class MenuKit {
   public static final Identifier BRAND = Identifier.of("sober", "textures/gui/brand.png");
   static final RenderPipeline ICON_PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.of("sober", "icon_sdf"))
      .withVertexShader(Identifier.ofVanilla("core/position_tex_color"))
      .withFragmentShader(Identifier.of("sober", "icon_sdf"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withSampler("Sampler0")
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
      .build();
   static final int DARK = -15069650;
   static final int TEXT = -855051;
   static final int MUTED = -4012338;
   static final int FAINT = -6906969;
   private static final Object[][] THEMES = new Object[][]{
      {"Mono", new Color(255, 255, 255, 255), new Color(8, 8, 10, 255)},
      {"Graphite", new Color(205, 210, 220, 255), new Color(22, 23, 27, 255)},
      {"Midnight", new Color(120, 150, 255, 255), new Color(10, 12, 26, 255)},
      {"Ice", new Color(150, 215, 255, 255), new Color(9, 14, 20, 255)},
      {"Mint", new Color(110, 245, 190, 255), new Color(8, 16, 14, 255)},
      {"Gold", new Color(255, 200, 70, 255), new Color(16, 13, 8, 255)},
      {"Rose", new Color(255, 130, 160, 255), new Color(18, 10, 14, 255)},
      {"Ember", new Color(255, 96, 64, 255), new Color(18, 9, 8, 255)},
      {"Lavender", new Color(176, 140, 240, 255)},
      {"Blossom", new Color(255, 111, 181, 255)},
      {"Amethyst", new Color(167, 121, 255, 255)},
      {"Ocean", new Color(79, 163, 255, 255)},
      {"Crimson", new Color(232, 58, 74, 255)},
      {"Jade", new Color(63, 214, 155, 255)},
      {"Sunset", new Color(255, 150, 60, 255)},
      {"Rainbow", MenuOptions.AccentMode.Rainbow},
      {"Galaxy", MenuOptions.AccentMode.Galaxy}
   };
   private static final Deque<Module> RECENT = new ArrayDeque<>();
   private static final Map<String, Float> WIDTHS = lru(6000);
   private static final Map<String, String> FITS = lru(2000);
   private static final Map<String, List<String>> WRAPS = lru(600);
   private static Identifier pendingImage;

   private static <V> Map<String, V> lru(final int var0) {
      return new LinkedHashMap<String, V>(256, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, V> var1) {
            return this.size() > var0;
         }
      };
   }

   private MenuKit() {
   }

   static MenuOptions options() {
      return SoberClient.MODULES.get(MenuOptions.class);
   }

   static int accent() {
      return 0xFF000000 | Theme.accent();
   }

   static int alpha(int var0, float var1) {
      int var2 = Math.round((var0 >>> 24) * Math.max(0.0F, Math.min(1.0F, var1)));
      return var2 << 24 | var0 & 16777215;
   }

   static int withAlpha(int var0, int var1) {
      return (Math.max(0, Math.min(255, var1)) & 0xFF) << 24 | var0 & 16777215;
   }

   static int lerp(int var0, int var1, float var2) {
      var2 = Math.max(0.0F, Math.min(1.0F, var2));
      int var3 = var0 >>> 24;
      int var4 = var0 >> 16 & 0xFF;
      int var5 = var0 >> 8 & 0xFF;
      int var6 = var0 & 0xFF;
      int var7 = var1 >>> 24;
      int var8 = var1 >> 16 & 0xFF;
      int var9 = var1 >> 8 & 0xFF;
      int var10 = var1 & 0xFF;
      return Math.round(var3 + (var7 - var3) * var2) << 24
         | Math.round(var4 + (var8 - var4) * var2) << 16
         | Math.round(var5 + (var9 - var5) * var2) << 8
         | Math.round(var6 + (var10 - var6) * var2);
   }

   static float quint(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1 * var1 * var1;
   }

   static float approach(float var0, float var1, float var2, float var3) {
      float var4 = var0 + (var1 - var0) * (1.0F - (float)Math.exp(-var3 * var2 * Theme.animationSpeed()));
      return Math.abs(var4 - var1) < 0.002F ? var1 : var4;
   }

   static void text(DrawContext var0, String var1, float var2, float var3, float var4, int var5, boolean var6) {
      ScreenStyle.crisp(var0, var1, var2, var3, var4, var5, var6);
   }

   static float width(String var0, float var1, boolean var2) {
      if (var0 != null && !var0.isEmpty()) {
         String var3 = Theme.crispFile(var2) + "|" + var1 + "|" + var0;
         Float var4 = WIDTHS.get(var3);
         if (var4 != null) {
            return var4;
         } else {
            float var5 = ScreenStyle.crispWidth(var0, var1, var2);
            WIDTHS.put(var3, var5);
            return var5;
         }
      } else {
         return 0.0F;
      }
   }

   static void centered(DrawContext var0, String var1, float var2, float var3, float var4, int var5, boolean var6) {
      text(var0, var1, var2 - width(var1, var4, var6) / 2.0F, var3, var4, var5, var6);
   }

   static String fit(String var0, float var1, float var2, boolean var3) {
      if (var0 == null) {
         return "";
      } else if (var1 < 8.0F) {
         return "";
      } else if (width(var0, var2, var3) <= var1) {
         return var0;
      } else {
         String var4 = Theme.crispFile(var3) + "|" + var2 + "|" + Math.round(var1 * 2.0F) + "|" + var0;
         String var5 = FITS.get(var4);
         if (var5 != null) {
            return var5;
         } else {
            int var6 = 0;
            int var7 = var0.length();

            while (var6 < var7) {
               int var8 = (var6 + var7 + 1) / 2;
               if (width(var0.substring(0, var8).trim() + "...", var2, var3) <= var1) {
                  var6 = var8;
               } else {
                  var7 = var8 - 1;
               }
            }

            String var9 = var0.substring(0, var6).trim() + "...";
            FITS.put(var4, var9);
            return var9;
         }
      }
   }

   static String tail(String var0, float var1, float var2, boolean var3) {
      if (width(var0, var2, var3) <= var1) {
         return var0;
      } else {
         int var4 = 0;
         int var5 = var0.length();

         while (var4 < var5) {
            int var6 = (var4 + var5) / 2;
            if (width(var0.substring(var6), var2, var3) <= var1) {
               var5 = var6;
            } else {
               var4 = var6 + 1;
            }
         }

         return var0.substring(var4);
      }
   }

   static List<String> wrap(String var0, float var1, float var2, boolean var3) {
      if (var0 != null && !var0.isEmpty()) {
         String var4 = Theme.crispFile(var3) + "|" + var2 + "|" + Math.round(var1 * 2.0F) + "|" + var0;
         List var5 = WRAPS.get(var4);
         if (var5 != null) {
            return var5;
         } else {
            List var6 = wrapUncached(var0, var1, var2, var3);
            WRAPS.put(var4, var6);
            return var6;
         }
      } else {
         return new ArrayList<>();
      }
   }

   private static List<String> wrapUncached(String var0, float var1, float var2, boolean var3) {
      ArrayList var4 = new ArrayList();
      StringBuilder var5 = new StringBuilder();

      for (String var9 : var0.split(" ")) {
         String var10 = var5.isEmpty() ? var9 : var5 + " " + var9;
         if (width(var10, var2, var3) > var1 && !var5.isEmpty()) {
            var4.add(var5.toString());
            var5 = new StringBuilder(var9);
         } else {
            var5 = new StringBuilder(var10);
         }
      }

      if (!var5.isEmpty()) {
         var4.add(var5.toString());
      }

      return var4;
   }

   static String label(String var0) {
      return var0.toUpperCase(Locale.ROOT);
   }

   static void panel(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6) {
      if (var3 > 0 && var4 > 0 && !(var6 <= 0.01F)) {
         if (Theme.liquidGlass()) {
            Smooth.frost(var0, var1, var2, var3, var4, var5, var6, -1508567784);
         } else {
            int var7 = Theme.fill(-484893920);
            var7 = withAlpha(var7, Math.round((var7 >>> 24) * options().glassOpacity.get() / 100.0F));
            Smooth.rect(var0, var1, var2 + 2, var3, var4 + 2, var5, alpha(805306368, var6));
            Smooth.rect(var0, var1, var2, var3, var4, var5, alpha(var7, var6));
            Smooth.sheen(var0, var1, var2, var3, var4, var5, alpha(318767103, var6));
            Smooth.outline(var0, var1, var2, var3, var4, var5, alpha(620756991, var6));
         }
      }
   }

   static void shadow(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6) {
      ScreenStyle.shadow(var0, var1, var2, var3, var4, var5, var6);
   }

   static void well(DrawContext var0, int var1, int var2, int var3, int var4, int var5, float var6, float var7) {
      Smooth.rect(var0, var1, var2, var3, var4, var5, alpha(lerp(318767103, 553648127, var6), var7));
      Smooth.outline(var0, var1, var2, var3, var4, var5, alpha(lerp(486539263, 889192447, var6), var7));
   }

   static void toggle(DrawContext var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      int var7 = Math.round(var1);
      int var8 = Math.round(var2);
      int var9 = Math.round(var3);
      int var10 = Math.round(var4);
      int var11 = accent();
      if (var5 > 0.01F) {
         Smooth.glow(var0, var7 + var9 / 2, var8 + var10 / 2, Math.round(var9 * 0.75F), alpha(withAlpha(var11, 85), var5 * var6));
      }

      Smooth.rect(var0, var7, var8, var9, var10, var10 / 2, alpha(lerp(1023410175, var11, var5), var6));
      if (var5 < 0.99F) {
         Smooth.outline(var0, var7, var8, var9, var10, var10 / 2, alpha(587202559, (1.0F - var5) * var6));
      }

      int var12 = var10 - 4;
      int var13 = Math.round(var7 + 2 + (var9 - var12 - 4) * var5);
      Smooth.rect(var0, var13, var8 + 3, var12, var12, var12 / 2, alpha(939524096, var6));
      Smooth.rect(var0, var13, var8 + 2, var12, var12, var12 / 2, alpha(-855051, var6));
   }

   static void chip(DrawContext var0, String var1, float var2, float var3, float var4, float var5) {
      float var6 = width(var1, var4, true) + 10.0F;
      float var7 = 8.4F * var4 + 6.0F;
      Smooth.rect(var0, Math.round(var2), Math.round(var3), Math.round(var6), Math.round(var7), 4, alpha(1510606354, var5));
      Smooth.outline(var0, Math.round(var2), Math.round(var3), Math.round(var6), Math.round(var7), 4, alpha(822083583, var5));
      text(var0, var1, var2 + 5.0F, var3 + 3.0F, var4, alpha(-420285451, var5), true);
   }

   static float chipWidth(String var0, float var1) {
      return width(var0, var1, true) + 10.0F;
   }

   static void hint(DrawContext var0, float var1, float var2, String var3, String var4, float var5) {
      chip(var0, var3, var1, var2, 0.62F, var5);
      text(var0, var4, var1 + chipWidth(var3, 0.62F) + 4.0F, var2 + 3.0F, 0.66F, alpha(-4012338, var5), false);
   }

   static float hintWidth(String var0, String var1) {
      return chipWidth(var0, 0.62F) + 4.0F + width(var1, 0.66F, false);
   }

   static void brand(DrawContext var0, float var1, float var2, float var3, float var4) {
      Smooth.glow(var0, Math.round(var1 + var3 / 2.0F), Math.round(var2 + var3 / 2.0F), Math.round(var3 * 0.85F), alpha(777384181, var4));
      Smooth.brandCrisp(var0, var1, var2, var3, alpha(-1, var4));
   }

   static void tooltip(DrawContext var0, String var1, int var2, int var3, int var4, int var5, float var6) {
      tooltip(var0, var1, var2, var3, var4, var5, var6, false);
   }

   static void tooltip(DrawContext var0, String var1, int var2, int var3, int var4, int var5, float var6, boolean var7) {
      if (var1 != null && !var1.isEmpty() && !(var6 <= 0.01F)) {
         List var8 = wrap(var1, 190.0F, 0.72F, false);
         float var9 = 0.0F;

         for (String var11 : (Iterable<String>)(Iterable)var8) {
            var9 = Math.max(var9, width(var11, 0.72F, false));
         }

         int var17 = Math.round(var9 + 14.0F);
         int var18 = var8.size() * 10 + 9;
         int var12 = Math.max(4, Math.min(var2 + 12, var4 - var17 - 4));
         int var13 = Math.max(4, Math.min(var3 + 14, var5 - var18 - 4));
         Smooth.rect(var0, var12, var13 + 2, var17, var18, 9, alpha(var7 ? 402653184 : 1342177280, var6));
         Smooth.rect(var0, var12, var13, var17, var18, 9, alpha(var7 ? -50331649 : -267382766, var6));
         Smooth.rim(var0, var12, var13, var17, var18, 9, var6);
         float var14 = var13 + 5;

         for (String var16 : (Iterable<String>)(Iterable)var8) {
            text(var0, var16, var12 + 7, var14, 0.72F, alpha(var7 ? -14935010 : -1644308, var6), false);
            var14 += 10.0F;
         }
      }
   }

   static void background(DrawContext var0, MinecraftClient var1, int var2, int var3, float var4, boolean var5) {
      MenuOptions var6 = options();
      if (var5 && var6.blur.get()) {
         net.minecraft.client.MinecraftClient.getInstance().gameRenderer.renderBlur(net.minecraft.client.MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false)); net.minecraft.client.MinecraftClient.getInstance().getFramebuffer().beginWrite(false);
      }

      boolean var7 = Theme.liquidGlass();
      int var8 = Math.round(255 * var6.backgroundDim.get() / 100.0F * var4 * (var7 ? 0.45F : 1.0F));
      var0.fill(0, 0, var2, var3, withAlpha(526861, var8));
      if (var7) {
         float var9 = var6.glassTint.get().intValue() / 100.0F * var4;
         var0.fillGradient(0, 0, var2, var3, withAlpha(Theme.glassTint(), Math.round(80.0F * var9)), withAlpha(656912, Math.round(112.0F * var9)));
      }
   }

   static Icons.Icon icon(Category var0) {
      return switch (var0) {
         case BASE_FINDING -> Icons.Icon.SEARCH;
         case DONUT -> Icons.Icon.DONUT;
         case COMBAT -> Icons.Icon.SWORD;
         case VISUALS -> Icons.Icon.EYE;
         case MOVEMENT -> Icons.Icon.SPEED;
         case CLIENT -> Icons.Icon.GEAR;
         case CONFIG -> Icons.Icon.COLUMNS;
         default -> Icons.Icon.PERSON;
      };
   }

   static Icons.Icon icon(Module var0) {
      String var1 = var0.name.toLowerCase(Locale.ROOT);
      if (var1.equals("sky")) {
         return Icons.Icon.MOON;
      } else if (var1.contains("glint")) {
         return Icons.Icon.SPARKLE;
      } else if (var1.contains("accessories") || var1.contains("crown")) {
         return Icons.Icon.CROWN;
      } else if (var1.contains("crosshair")) {
         return Icons.Icon.CROSSHAIR;
      } else if (var1.contains("freecam")) {
         return Icons.Icon.CAMERA;
      } else if (var1.contains("jump circle")) {
         return Icons.Icon.RINGS;
      } else if (var1.contains("name tag")) {
         return Icons.Icon.TAG;
      } else if (var1.contains("skin")) {
         return Icons.Icon.PERSON;
      } else if (var1.contains("swing")) {
         return Icons.Icon.SWING;
      } else if (var1.contains("weather")) {
         return Icons.Icon.CLOUD;
      } else if (var1.contains("key") || var1.contains("typing")) {
         return Icons.Icon.KEY;
      } else if (var1.contains("blur") || var1.contains("speed") || var1.contains("fly") || var1.contains("sprint")) {
         return Icons.Icon.SPEED;
      } else if (var1.contains("look") || var1.contains("esp") || var1.contains("inspector") || var1.contains("hider")) {
         return Icons.Icon.EYE;
      } else if (var1.contains("overlay") || var1.contains("model") || var1.contains("chunk")) {
         return Icons.Icon.CUBE;
      } else if (var1.contains("tool") || var1.contains("mine")) {
         return Icons.Icon.PICKAXE;
      } else if (var1.contains("sell") || var1.contains("shop") || var1.contains("auction") || var1.contains("inventory")) {
         return Icons.Icon.CHEST;
      } else if (var1.contains("beam") || var1.contains("live") || var1.contains("notifier")) {
         return Icons.Icon.PULSE;
      } else if (var1.contains("hud") || var1.contains("menu") || var1.contains("spotify") || var1.contains("map")) {
         return Icons.Icon.WINDOW;
      } else if (var1.contains("click gui") || var1.contains("ribbon")) {
         return Icons.Icon.GRID;
      } else if (var1.contains("config")) {
         return Icons.Icon.COLUMNS;
      } else if (!var1.contains("totem") && !var1.contains("crystal") && !var1.contains("anchor")) {
         return !var1.contains("rtp") && !var1.contains("relog") ? icon(var0.category) : Icons.Icon.CHEVRONS;
      } else {
         return Icons.Icon.SPARKLE;
      }
   }

   static void iconBox(DrawContext var0, Module var1, float var2, float var3, float var4, float var5, float var6) {
      int var7 = Math.round(var2);
      int var8 = Math.round(var3);
      int var9 = Math.round(var4);
      int var10 = Math.max(3, Math.round(var4 * 0.3F));
      int var11 = accent();
      if (var5 > 0.01F) {
         Smooth.glow(var0, var7 + var9 / 2, var8 + var9 / 2, Math.round(var4 * 0.95F), alpha(withAlpha(var11, 80), var5 * var6));
      }

      Smooth.rect(var0, var7, var8, var9, var9, var10, alpha(lerp(318767103, withAlpha(var11, 68), var5), var6));
      Smooth.outline(var0, var7, var8, var9, var9, var10, alpha(lerp(587202559, withAlpha(var11, 144), var5), var6));
      int var12 = Math.round(var4 * 0.52F);
      Icons.draw(var0, icon(var1), var7 + (var9 - var12) / 2, var8 + (var9 - var12) / 2, var12, alpha(lerp(-420285451, lerp(var11, -1, 0.55F), var5), var6));
   }

   static void touch(Module var0) {
      if (var0 != null) {
         RECENT.remove(var0);
         RECENT.addFirst(var0);

         while (RECENT.size() > 4) {
            RECENT.removeLast();
         }
      }
   }

   static List<Module> recent() {
      return new ArrayList<>(RECENT);
   }

   static int count(Category var0) {
      int var1 = 0;

      for (Module var3 : SoberClient.MODULES.all()) {
         if (var3.category == var0) {
            var1++;
         }
      }

      return var1;
   }

   static boolean opensMenu(Module var0) {
      return var0 instanceof MenuOptions || false || false;
   }

   public static Screen menu() {
      return new PanelScreen();
   }

   static int presetCount(Module var0) {
      if (var0 instanceof Presets var1) {
         return var1.presetCount();
      } else {
         return var0 instanceof MenuOptions ? THEMES.length : 0;
      }
   }

   static int themeCount() {
      return THEMES.length;
   }

   static int themeColor(int var0) {
      int var1;
      if (THEMES[var0][1] instanceof Color var2) {
         var1 = var2.packed() & 16777215;
      } else {
         var1 = -1;
      }

      return var1;
   }

   static String themeName(int var0) {
      return (String)THEMES[var0][0];
   }

   static String presetName(Module var0, int var1) {
      return var0 instanceof Presets var2 ? var2.presetName(var1) : (String)THEMES[var1][0];
   }

   static boolean presetActive(Module var0, int var1) {
      if (var0 instanceof Presets var2) {
         return var2.presetActive(var1);
      } else {
         MenuOptions var3 = options();
         Object var4 = THEMES[var1][1];
         return var4 instanceof MenuOptions.AccentMode var5
            ? var3.accentMode.get() == var5
            : var3.accentMode.get() == MenuOptions.AccentMode.Static && var3.accent.get().equals(var4);
      }
   }

   static String presetDescription(Module var0) {
      return var0 instanceof Presets var1 ? var1.presetDescription() : "Applies this accent color to the menus and the HUD.";
   }

   static ItemStack presetIcon(Module var0, int var1) {
      pendingImage = null;
      ItemStack var2;
      if (var0 instanceof Presets var3) {
         pendingImage = var3.presetImage(var1);
         var2 = var3.presetIcon(var1);
      } else {
         if (var0 instanceof MenuOptions) {
            pendingImage = Identifier.of("sober", "textures/thumbs/theme_" + ((String)THEMES[var1][0]).toLowerCase(Locale.ROOT) + ".png");
         }

         var2 = ItemStack.EMPTY;
      }

      return var2;
   }

   static boolean presetIcons(Module var0) {
      Presets var1;
      return var0 instanceof MenuOptions
         ? true
         : var0 instanceof Presets && (var1 = (Presets)var0).presetCount() > 1 && (!var1.presetIcon(1).isEmpty() || var1.presetImage(1) != null);
   }

   static void presetItem(DrawContext var0, ItemStack var1, float var2, float var3, float var4) {
      Identifier var5 = pendingImage;
      pendingImage = null;
      if (var5 != null) {
         dev.sober.compat.Matriz2D var6 = dev.sober.compat.Matriz2D.of(var0);
         var6.pushMatrix();
         var6.translate(var2 - var4 / 2.0F, var3 - var4 / 2.0F);
         var6.scale(var4 / 64.0F, var4 / 64.0F);
         dev.sober.compat.Gui2D.textura(var0, var5, 0, 0, 0.0F, 0.0F, 64, 64, 64, 64, 64, 64, -1);
         var6.popMatrix();
      } else if (!var1.isEmpty()) {
         dev.sober.compat.Matriz2D var7 = dev.sober.compat.Matriz2D.of(var0);
         var7.pushMatrix();
         var7.translate(var2 - var4 / 2.0F, var3 - var4 / 2.0F);
         var7.scale(var4 / 16.0F, var4 / 16.0F);
         var0.drawItem(var1, 0, 0);
         var7.popMatrix();
      }
   }

   static void selectPreset(Module var0, int var1) {
      if (var0 instanceof Presets var2) {
         var2.selectPreset(var1);
      } else {
         MenuOptions var3 = options();
         Object var4 = THEMES[var1][1];
         if (var4 instanceof MenuOptions.AccentMode var5) {
            var3.accentMode.set(var5);
         } else {
            var3.accentMode.set(MenuOptions.AccentMode.Static);
            var3.accent.set((Color)var4);
            if (THEMES[var1].length > 2) {
               var3.panelColor.set((Color)THEMES[var1][2]);
            }
         }
      }

      LivePalette.choose(var0, var1);
   }

   public static String keyName(int var0) {
      return var0 < 0 ? "None" : Type.KEYSYM.createFromCode(var0).getLocalizedText().getString();
   }

   static void openLink(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            Util.getOperatingSystem().open(URI.create(var0));
         } catch (RuntimeException var2) {
            SoberClient.LOG.warn("Could not open {}", var0, var2);
         }
      }
   }
}
