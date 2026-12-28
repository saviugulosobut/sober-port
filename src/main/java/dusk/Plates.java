package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class Plates extends Module {
   static final Plates instance = new Plates();
   final Map<String, Setting<?>> opts = new LinkedHashMap<>();
   boolean loading;
   static final Map<Entity, Plates.Sight> sight = new WeakHashMap<>();

   private Plates() {
      super("Custom Name Tags", "Style names, health and nearby item labels.", Category.VISUALS);
      this.put("style", new EnumSetting<>("Style", "Frosted glass, a solid pill or only the name", Plates.Style.Glass));
      this.put("faces", new BoolSetting("Faces", "Their face next to the name (mobs get an icon)", true));
      this.put("health", new EnumSetting<>("Health", "A line along the tag, or hearts as a number", Plates.Health.Bar));
      this.put("below_name", new BoolSetting("Below name", "The line a server shows under names, like a score", true));
      this.put("own", new BoolSetting("Your own tag", "See your own tag in third person", true));
      this.put("mobs", new BoolSetting("Named mobs", "Pets and every other mob with a name", true));
      this.put("items", new EnumSetting<>("Dropped items", "Name and amount above items on the ground", Plates.Items.Nearby));
      this.put("item_range", new IntSetting("Item range", "How far away loaded item tags show, including through walls", 12, 4, 128));
      this.put("piles", new BoolSetting("Group piles", "Items lying together share one card", true));
      this.put("size", new IntSetting("Size (%)", "", 100, 50, 200));
      this.put("shrink", new IntSetting("Shrink with distance (%)", "At 0% every tag keeps the same size", 60, 0, 100));
      this.put("opacity", new IntSetting("Background opacity (%)", "", 80, 0, 100));
      this.put("font", new EnumSetting<>("Font", "Sober or Minecraft lettering", Plates.Font.Sober));
      this.put("team_colours", new BoolSetting("Team colours", "Names in the colours the server gives them", true));
      this.put("walls", new EnumSetting<>("Through walls", "Players, mobs and dropped items behind blocks; sneaking tags stay hidden", Plates.Walls.Dim));
      this.put("entity_range", new IntSetting("Player & mob range", "Maximum distance for player and mob tags", 128, 4, 512));
      this.opts.get("opacity").visible(() -> this.val("style") != Plates.Style.Minimal);

      for (String var2 : List.of("item_range", "piles")) {
         this.opts.get(var2).visible(() -> this.val("items") != Plates.Items.Off);
      }
   }

   <T> void put(String var1, Setting<T> var2) {
      this.opts.put(var1, var2);
      this.add(var2);
      var2.onChanged(var1x -> {
         if (!this.loading) {
            Dusk.save();
         }
      });
   }

   Object val(String var1) {
      return this.opts.get(var1).get();
   }

   int num(String var1) {
      return (Integer)this.val(var1);
   }

   boolean yes(String var1) {
      return (Boolean)this.val(var1);
   }

   public static void add(ModuleManager var0, int var1, Enum<?>[] var2) {
      instance.setEnabledSilently(Dusk.enabled[4]);
      var0.add(instance);
   }

   public static void load(Properties var0) {
      Plates var1 = instance;
      var1.loading = true;

      try {
         var1.opts.forEach((var1x, var2) -> {
            String var3 = var0.getProperty("nametag." + var1x);
            var2.reset();
            if (var3 != null) {
               try {
                  var2.load(JsonParser.parseString(var3));
               } catch (RuntimeException var5) {
               }
            }
         });
      } finally {
         var1.loading = false;
      }
   }

   public static void save(Properties var0) {
      instance.opts.forEach((var1, var2) -> var0.setProperty("nametag." + var1, var2.save().toString()));
   }

   @Override
   public boolean bindable() {
      return false;
   }

   @Override
   public void onEnable() {
      Dusk.enabled[4] = true;
      Dusk.save();
   }

   @Override
   public void onDisable() {
      Dusk.enabled[4] = false;
      Dusk.save();
      sight.clear();
   }

   public static boolean active() {
      return instance.isActive();
   }

   public static boolean handles(Entity var0) {
      if (!active() || !var0.isAlive() || var0.isInvisible()) {
         return false;
      } else if (var0 instanceof AbstractClientPlayerEntity) {
         return true;
      } else {
         return var0 instanceof ItemEntity
            ? instance.val("items") != Plates.Items.Off
            : var0 instanceof LivingEntity && instance.yes("mobs") && var0.getCustomName() != null;
      }
   }

   public static void render(DrawContext var0, RenderTickCounter var1) {
      MinecraftClient var2 = MinecraftClient.getInstance();
      if (active() && var2.player != null && var2.world != null && !var2.options.hudHidden) {
         instance.frame(var0, var1.getTickDelta(false), var2);
      }
   }

   void frame(DrawContext var1, float var2, MinecraftClient var3) {
      Camera var4 = var3.gameRenderer.getCamera();
      Vec3d var5 = var4.getPos();
      int var6 = var1.getScaledWindowWidth();
      int var7 = var1.getScaledWindowHeight();
      long var8 = System.nanoTime();
      ArrayList var10 = new ArrayList();
      int var11 = 16;
      int var12 = 0;
      Iterator var13 = var3.world.getEntities().iterator();

      while (true) {
         Entity var14;
         boolean var16;
         Vec3d var17;
         double var18;
         double var21;
         double var23;
         float var27;
         while (true) {
            if (!var13.hasNext()) {
               var10.sort(Comparator.comparingDouble((Plates.Card var0) -> -var0.dist));

               for (Plates.Card var32 : (Iterable<Plates.Card>)(Iterable)var10) {
                  float var33 = this.num("size") * 0.01F * (1.0F - this.num("shrink") * 0.01F * (float)Math.min(1.0, var32.dist / 80.0));
                  this.paint(var1, var32.entity, var32.name(), var32.x, var32.y, Math.max(0.32F, var33), var32.alpha, false);
               }

               return;
            }

            var14 = (Entity)var13.next();
            if (handles(var14)) {
               boolean var15 = var14 == var3.player;
               var16 = var14 instanceof ItemEntity;
               if ((!var15 || this.yes("own") && !var3.options.getPerspective().isFirstPerson()) && (!var16 || var12 < 96)) {
                  var17 = var14.getLerpedPos(var2).add(0.0, var14.getHeight() + (var16 ? 0.1 : 0.25), 0.0);
                  var18 = var5.distanceTo(var17);
                  if (!(var18 > this.num(var16 ? "item_range" : "entity_range"))) {
                     Vec3d var20 = dev.sober.compat.Projecao.projetar(var17);
                     var21 = var20.getX();
                     var23 = var20.getY();
                     double var25 = var20.getZ();
                     if (var25 >= -1.0
                        && var25 < 1.0
                        && Math.abs(var21) <= 1.0
                        && Math.abs(var23) <= 1.0
                        && (
                           !var16
                              || this.val("items") != Plates.Items.LookingAt
                              || var3.targetedEntity == var14
                              || !(Math.hypot(var21 * var6 / var7, var23) > 0.14)
                        )) {
                        var27 = var14.isSneaking() ? 0.65F : 1.0F;
                        if (var15 || this.val("walls") == Plates.Walls.Show && !var14.isSneaking()) {
                           break;
                        }

                        Plates.Sight var28 = sight.get(var14);
                        if ((var28 == null || var8 - var28.time > 90000000L) && var11 > 0) {
                           var11--;
                           RaycastContext var29 = new RaycastContext(var5, var17, ShapeType.VISUAL, FluidHandling.NONE, var3.player);
                           var28 = new Plates.Sight(var8, var3.world.raycast(var29).getType() == Type.MISS);
                           sight.put(var14, var28);
                        }

                        if (var28 != null && var28.clear) {
                           break;
                        }

                        if (this.val("walls") != Plates.Walls.Hide && !var14.isSneaking()) {
                           var27 = 0.4F;
                           break;
                        }
                     }
                  }
               }
            }
         }

         if (var16) {
            var12++;
            if (this.yes("piles")) {
               Plates.Card var34 = null;

               for (Plates.Card var30 : (Iterable<Plates.Card>)(Iterable)var10) {
                  if (!var30.pile.isEmpty() && var30.pos.squaredDistanceTo(var17) < 1.6 && var30.alpha == var27) {
                     var34 = var30;
                     break;
                  }
               }

               if (var34 != null) {
                  var34.append((ItemEntity)var14);
                  continue;
               }
            }
         }

         Plates.Card var35 = new Plates.Card(var14, var17, var18, (float)((1.0 + var21) * var6 / 2.0), (float)((1.0 - var23) * var7 / 2.0), var27);
         if (var16) {
            var35.append((ItemEntity)var14);
         }

         var10.add(var35);
      }
   }

   public static void preview(DrawContext var0, int var1, int var2, int var3, int var4) {
      MinecraftClient var5 = MinecraftClient.getInstance();
      ClientPlayerEntity var6 = var5.player;
      instance.paint(
         var0,
         var6,
         var6 == null ? "Sober" : var6.getName().getString(),
         var1 + var3 / 2.0F,
         var2 + var4 / 2.0F,
         Math.min(var4 / 34.0F, instance.num("size") * 0.014F),
         1.0F,
         true
      );
   }

   static void pill(DrawContext var0, int var1, int var2, int var3, int var4, int var5) {
      if (var5 >>> 24 != 0) {
         var0.fill(var1 + 3, var2, var1 + var3 - 3, var2 + 1, var5);
         var0.fill(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + 3, var5);
         var0.fill(var1, var2 + 3, var1 + var3, var2 + var4 - 3, var5);
         var0.fill(var1 + 1, var2 + var4 - 3, var1 + var3 - 1, var2 + var4 - 1, var5);
         var0.fill(var1 + 3, var2 + var4 - 1, var1 + var3 - 3, var2 + var4, var5);
      }
   }

   /** Texto "abaixo do nome" do placar, como o jogo 1.21.1 monta. */
   private static Text belowName(AbstractClientPlayerEntity player) {
      var board = player.getScoreboard();
      var objective = board.getObjectiveForSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.BELOW_NAME);
      if (objective == null) {
         return null;
      }

      var score = net.minecraft.scoreboard.ReadableScoreboardScore.getFormattedScore(
         board.getScore(player, objective),
         objective.getNumberFormatOr(net.minecraft.scoreboard.number.StyledNumberFormat.EMPTY));
      return Text.empty().append(score).append(net.minecraft.screen.ScreenTexts.SPACE).append(objective.getDisplayName());
   }

   void paint(DrawContext var1, Entity var2, String var3, float var4, float var5, float var6, float var7, boolean var8) {
      TextRenderer var9 = MinecraftClient.getInstance().textRenderer;
      boolean var10 = var2 instanceof LivingEntity || var8;
      boolean var11 = this.yes("faces") && var10;
      float var12 = var2 instanceof LivingEntity var13 ? var13.getHealth() : 20.0F;
      float var32 = var2 instanceof LivingEntity var14 ? var14.getMaxHealth() : 20.0F;
      boolean var33 = var10 && this.val("health") == Plates.Health.Bar;
      boolean var15 = this.val("style") == Plates.Style.Glass;
      Text var16 = this.yes("below_name") && var2 instanceof AbstractClientPlayerEntity var17 ? belowName(var17) : null;
      String var34 = var16 == null ? "" : var16.getString();
      String var18 = var10 && this.val("health") == Plates.Health.Hearts ? "  " + Math.round(var12 * 5.0F) / 10.0F + " ♥" : "";
      if (var3.length() > 82) {
         var3 = var3.substring(0, 79) + "...";
      }

      MutableText var19 = Text.literal(var3);
      if (this.val("font") == Plates.Font.Sober) {
         var19.setStyle(net.minecraft.text.Style.EMPTY.withFont(Identifier.of("sober", "inter_bold")));
      }

      int var20 = var9.getWidth(var19);
      int var21 = Math.max(var20 + var9.getWidth(var18) + (var11 ? 13 : 0), var9.getWidth(var34)) + 12;
      int var22 = 16 + (var33 ? 3 : 0) + (var34.isEmpty() ? 0 : 10);
      int var23 = (int)(255.0F * var7) << 24;
      var6 = Math.min(var6, (var1.getScaledWindowWidth() - 6.0F) / var21);
      dev.sober.compat.Matriz2D var24 = dev.sober.compat.Matriz2D.of(var1);
      var24.pushMatrix();

      try {
         var24.translate(var4, var5).scale(var6, var6).translate(-var21 / 2.0F, var8 ? -var22 / 2.0F : -var22);
         if (this.val("style") != Plates.Style.Minimal) {
            int var25 = Math.round(var7 * this.num("opacity") * 2.55F);
            pill(var1, 0, 0, var21, var22, var25 << 24 | (var15 ? 2700619 : 1053210));
            if (var15) {
               var1.fill(3, 0, var21 - 3, 1, var25 / 2 << 24 | 14281983);
            }
         }

         if (var11) {
            if (var2 instanceof AbstractClientPlayerEntity var35) {
               var1.setShaderColor(1.0F, 1.0F, 1.0F, (var23 >>> 24) / 255.0F);
               PlayerSkinDrawer.draw(var1, var35.getSkinTextures(), 5, 3, 10);
               var1.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            } else {
               var1.drawText(var9, "◆", 5, 4, var23 | 7461375, false);
            }
         }

         int var36 = var11 ? 18 : 6;
         int var26 = this.yes("team_colours") && var2 != null && var2.getScoreboardTeam() != null ? var2.getTeamColorValue() : 16777215;
         var1.drawText(var9, var19, var36, 4, var23 | var26 & 16777215, true);
         if (!var18.isEmpty()) {
            var1.drawText(var9, var18, var36 + var20, 4, var23 | 16740741, true);
         }

         if (!var34.isEmpty()) {
            var1.drawText(var9, var34, (var21 - var9.getWidth(var34)) / 2, 14, var23 | 14477823, true);
         }

         if (var33) {
            var1.fill(5, var22 - 4, var21 - 5, var22 - 2, var23 | 3423047);
            int var27 = 5 + Math.round((var21 - 10) * Math.clamp(var12 / Math.max(1.0F, var32), 0.0F, 1.0F));
            if (var27 > 5) {
               var1.fill(5, var22 - 4, var27, var22 - 2, var23 | (var12 < var32 * 0.3 ? 16732778 : 5368234));
            }
         }
      } finally {
         var24.popMatrix();
      }
   }

   static final class Card {
      Entity entity;
      Vec3d pos;
      double dist;
      float x;
      float y;
      float alpha;
      final Map<String, Integer> pile = new LinkedHashMap<>();

      Card(Entity var1, Vec3d var2, double var3, float var5, float var6, float var7) {
         this.entity = var1;
         this.pos = var2;
         this.dist = var3;
         this.x = var5;
         this.y = var6;
         this.alpha = var7;
      }

      void append(ItemEntity var1) {
         ItemStack var2 = var1.getStack();
         this.pile.merge(var2.getName().getString(), var2.getCount(), Integer::sum);
      }

      String name() {
         if (this.pile.isEmpty()) {
            return this.entity.getDisplayName().getString();
         } else {
            ArrayList var1 = new ArrayList();
            int var2 = 0;

            for (Entry var4 : this.pile.entrySet()) {
               if (var1.size() < 3) {
                  var1.add((String)var4.getKey() + " x" + var4.getValue());
               } else {
                  var2++;
               }
            }

            return String.join("  /  ", var1) + (var2 > 0 ? "  +" + var2 : "");
         }
      }
   }

   static enum Font {
      Sober,
      Minecraft;
   }

   static enum Health {
      Off,
      Bar,
      Hearts;
   }

   static enum Items {
      Off,
      LookingAt,
      Nearby;

      @Override
      public String toString() {
         return this == LookingAt ? "Looking at" : this.name();
      }
   }

   record Sight(long time, boolean clear) {
   }

   static enum Style {
      Glass,
      Solid,
      Minimal;
   }

   static enum Walls {
      Hide,
      Dim,
      Show;
   }
}
