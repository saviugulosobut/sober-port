package dusk.optics;

import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.IntSetting;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Map.Entry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Atlases;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class VisualTrio implements ClientModInitializer {
   static final Map<String, IntSetting> sliders = new LinkedHashMap<>();
   static final VisualTrio.Option tiny = new VisualTrio.Option("tiny", "Tiny Totem", "Shrink only the totem pop animation.");
   static final VisualTrio.Option fire = new VisualTrio.Option("fire", "Custom Fire", "Shape regular and soul fire in the world. Changes apply after dragging.");
   static final VisualTrio.Option aspect = new VisualTrio.Option("aspect", "Aspect", "Set the base field of view while keeping movement and zoom effects.");
   static final VisualTrio.Option particles = new VisualTrio.Option(
      "particles", "Particles", "Hide crystal and anchor blasts, explosion debris, anchor sparks and flame particles."
   );
   static final ColorSetting tint = fire.tint();
   static final IntSetting pop = tiny.slider("pop", "Pop size (%)", "100 is normal size.", 28, 5, 100);
   static final IntSetting lift = fire.slider("lift", "Floor offset (%)", "Vertical offset in percent of a block. Zero rests on the ground.", 0, -50, 100);
   static final IntSetting height = fire.slider("height", "Flame height (%)", "Scale flame height from the base.", 58, 10, 175);
   static final IntSetting width = fire.slider("width", "Flame width (%)", "Scale flame width around the center of the block.", 90, 20, 150);
   static final BoolSetting smoke = fire.smoke();
   static final IntSetting fov = aspect.slider("fov", "FOV", "Base field of view in degrees.", 90, 30, 140);
   static final List<VisualTrio.Option> all = List.of(tiny, fire, aspect, particles);
   static Path file;
   static boolean ready;
   static long refresh;
   static long save;
   static volatile VisualTrio.Shape shape;

   public static boolean clear() {
      return ready && particles.isActive();
   }

   public static boolean noSmoke() {
      return ready && fire.isActive() && smoke.get();
   }

   public void onInitializeClient() {
      file = FabricLoader.getInstance().getConfigDir().resolve("sober-optics.properties");
      Properties var1 = new Properties();
      if (Files.exists(file)) {
         try (InputStream var2 = Files.newInputStream(file)) {
            var1.load(var2);
         } catch (Exception var9) {
            System.err.println(var9);
         }
      }

      for (Entry var3 : sliders.entrySet()) {
         if (var1.containsKey(var3.getKey())) {
            try {
               IntSetting var4 = (IntSetting)var3.getValue();
               var4.set(Math.clamp((long)Integer.parseInt(var1.getProperty((String)var3.getKey())), var4.min, var4.max));
            } catch (NumberFormatException var6) {
            }
         }
      }

      smoke.set(Boolean.parseBoolean(var1.getProperty("noSmoke")));
      if (var1.containsKey("tint")) {
         try {
            tint.set(Color.fromPacked(Integer.parseInt(var1.getProperty("tint"))));
         } catch (NumberFormatException var5) {
         }
      }

      for (VisualTrio.Option var12 : all) {
         SoberClient.MODULES.add(var12);
         var12.setEnabledSilently(Boolean.parseBoolean(var1.getProperty(var12.key)));
      }

      updateShape();
      ready = true;
   }

   static void changed(VisualTrio.Option var0) {
      if (ready) {
         save = System.nanoTime() + 200000000L;
         if (var0 == fire) {
            refresh = System.nanoTime() + 350000000L;
         }
      }
   }

   static void updateShape() {
      shape = fire.isActive()
         ? new VisualTrio.Shape(width.get().intValue() * 0.01F, height.get().intValue() * 0.01F, lift.get().intValue() * 0.01F, tint.get().packed())
         : null;
   }

   public static void tick(MinecraftClient var0) {
      long var1 = System.nanoTime();
      if (refresh != 0L && var1 >= refresh) {
         refresh = 0L;
         VisualTrio.Shape var3 = shape;
         updateShape();
         if (!Objects.equals(var3, shape) && var0.world != null) {
            var0.worldRenderer.reload();
         }
      }

      if (save != 0L && var1 >= save) {
         save = 0L;
         Properties var10 = new Properties();

         for (VisualTrio.Option var5 : all) {
            var10.setProperty(var5.key, var5.isActive() + "");
         }

         var10.setProperty("noSmoke", smoke.get().toString());
         var10.setProperty("tint", String.valueOf(tint.get().packed()));
         sliders.forEach((var1x, var2) -> var10.setProperty(var1x, var2.get() + ""));

         try (OutputStream var11 = Files.newOutputStream(file)) {
            var10.store(var11, "Sober visuals");
         } catch (Exception var9) {
            System.err.println(var9);
         }
      }
   }

   public static int baseFov(int var0) {
      return aspect.isActive() ? fov.get() : var0;
   }

   public static float size(ItemStack var0) {
      return tiny.isActive() && var0 != null && var0.isOf(Items.TOTEM_OF_UNDYING) ? pop.get().intValue() * 0.01F : 1.0F;
   }

   public static BlockStateModel fireModel(BlockStateModel var0, BlockState var1) {
      VisualTrio.Shape var2 = shape;
      if (var2 != null && var0 != null) {
         Block var3 = var1.getBlock();
         return (BlockStateModel)(var3 != Blocks.FIRE && var3 != Blocks.SOUL_FIRE ? var0 : new VisualTrio.Flame(var0, var2));
      } else {
         return var0;
      }
   }

   public static int color() {
      VisualTrio.Shape var0 = shape;
      return var0 == null ? -1 : var0.argb | 0xFF000000;
   }

   static long map(long var0, Sprite var2, Sprite var3) {
      float var4 = (Vector2f.getX(var0) - var2.getMinU()) / (var2.getMaxU() - var2.getMinU());
      float var5 = (Vector2f.getY(var0) - var2.getMinV()) / (var2.getMaxV() - var2.getMinV());
      return Vector2f.toLong(var3.getFrameU(var4), var3.getFrameV(var5));
   }

   record Flame(BlockStateModel base, VisualTrio.Shape shape) implements BlockStateModel {
      @Override
      public Sprite particleSprite() {
         return this.base.particleSprite();
      }

      @Override
      public void addParts(Random random, List<BlockModelPart> parts) {
         int var3 = parts.size();
         this.base.addParts(random, parts);

         for (int var4 = var3; var4 < parts.size(); var4++) {
            parts.set(var4, new VisualTrio.Part((BlockModelPart)parts.get(var4), this.shape));
         }
      }
   }

   static final class Option extends Module {
      final String key;

      Option(String var1, String var2, String var3) {
         super(var2, var3, Category.VISUALS);
         this.key = var1;
      }

      BoolSetting smoke() {
         BoolSetting var1 = new BoolSetting("No Smoke", "Hide smoke from fire and soul fire blocks.", false);
         this.add(var1);
         var1.onChanged(var0 -> VisualTrio.changed(null));
         return var1;
      }

      ColorSetting tint() {
         ColorSetting var1 = new ColorSetting(
            "Flame color", "Recolor regular and soul fire. Set alpha to zero for vanilla textures.", new Color(255, 139, 48, 255)
         );
         this.add(var1);
         var1.onChanged(var1x -> VisualTrio.changed(this));
         return var1;
      }

      IntSetting slider(String var1, String var2, String var3, int var4, int var5, int var6) {
         IntSetting var7 = new IntSetting(var2, var3, var4, var5, var6);
         this.add(var7);
         VisualTrio.sliders.put(var1, var7);
         var7.onChanged(var1x -> VisualTrio.changed(this));
         return var7;
      }

      @Override
      public void onEnable() {
         VisualTrio.changed(this);
      }

      @Override
      public void onDisable() {
         VisualTrio.changed(this);
      }
   }

   record Part(BlockModelPart base, VisualTrio.Shape shape) implements BlockModelPart {
      @Override
      public Sprite particleSprite() {
         return this.base.particleSprite();
      }

      @Override
      public boolean useAmbientOcclusion() {
         return this.base.useAmbientOcclusion();
      }

      @Override
      public List<BakedQuad> getQuads(Direction side) {
         List var2 = this.base.getQuads(side);
         if (var2.isEmpty()) {
            return var2;
         } else {
            ArrayList var3 = new ArrayList(var2.size());

            for (BakedQuad var5 : var2) {
               var3.add(this.shape.quad(var5));
            }

            return var3;
         }
      }
   }

   record Shape(float width, float height, float lift, int argb) {
      Vector3fc point(Vector3fc var1) {
         return new Vector3f(0.5F + (var1.x() - 0.5F) * this.width, var1.y() * this.height + this.lift, 0.5F + (var1.z() - 0.5F) * this.width);
      }

      BakedQuad quad(BakedQuad var1) {
         Sprite var2 = var1.sprite();
         if (this.argb >>> 24 > 0) {
            SpriteAtlasTexture var3 = MinecraftClient.getInstance().getAtlasManager().getAtlasTexture(Atlases.BLOCKS);
            Sprite var4 = var3.getSprite(var2.getContents().getId().toString().endsWith("_1") ? VisualTrio.Sprites.B : VisualTrio.Sprites.A);
            if (var4 != var3.getMissingSprite()) {
               return new BakedQuad(
                  this.point(var1.position0()),
                  this.point(var1.position1()),
                  this.point(var1.position2()),
                  this.point(var1.position3()),
                  VisualTrio.map(var1.packedUV0(), var2, var4),
                  VisualTrio.map(var1.packedUV1(), var2, var4),
                  VisualTrio.map(var1.packedUV2(), var2, var4),
                  VisualTrio.map(var1.packedUV3(), var2, var4),
                  0,
                  var1.face(),
                  var4,
                  var1.shade(),
                  var1.lightEmission()
               );
            }
         }

         return new BakedQuad(
            this.point(var1.position0()),
            this.point(var1.position1()),
            this.point(var1.position2()),
            this.point(var1.position3()),
            var1.packedUV0(),
            var1.packedUV1(),
            var1.packedUV2(),
            var1.packedUV3(),
            var1.tintIndex(),
            var1.face(),
            var1.sprite(),
            var1.shade(),
            var1.lightEmission()
         );
      }
   }

   static final class Sprites {
      static final Identifier A = Identifier.of("sober", "block/ember_a");
      static final Identifier B = Identifier.of("sober", "block/ember_b");
   }
}
