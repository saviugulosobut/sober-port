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
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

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

      for (Entry<String, IntSetting> var3 : sliders.entrySet()) {
         if (var1.containsKey(var3.getKey())) {
            try {
               IntSetting var4 = var3.getValue();
               var4.set(Math.clamp((long)Integer.parseInt(var1.getProperty(var3.getKey())), var4.min, var4.max));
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

   public static BakedModel fireModel(BakedModel var0, BlockState var1) {
      VisualTrio.Shape var2 = shape;
      if (var2 != null && var0 != null) {
         Block var3 = var1.getBlock();
         return var3 != Blocks.FIRE && var3 != Blocks.SOUL_FIRE ? var0 : new VisualTrio.Flame(var0, var2);
      } else {
         return var0;
      }
   }

   public static int color() {
      VisualTrio.Shape var0 = shape;
      return var0 == null ? -1 : var0.argb | 0xFF000000;
   }

   record Flame(BakedModel base, VisualTrio.Shape shape) implements BakedModel {
      @Override
      public List<BakedQuad> getQuads(BlockState state, Direction face, Random random) {
         List<BakedQuad> quads = this.base.getQuads(state, face, random);
         List<BakedQuad> shaped = new ArrayList<>(quads.size());

         for (BakedQuad quad : quads) {
            shaped.add(this.shape.quad(quad));
         }

         return shaped;
      }

      @Override
      public boolean useAmbientOcclusion() {
         return this.base.useAmbientOcclusion();
      }

      @Override
      public boolean hasDepth() {
         return this.base.hasDepth();
      }

      @Override
      public boolean isSideLit() {
         return this.base.isSideLit();
      }

      @Override
      public boolean isBuiltin() {
         return this.base.isBuiltin();
      }

      @Override
      public Sprite getParticleSprite() {
         return this.base.getParticleSprite();
      }

      @Override
      public ModelTransformation getTransformation() {
         return this.base.getTransformation();
      }

      @Override
      public ModelOverrideList getOverrides() {
         return this.base.getOverrides();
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

   record Shape(float width, float height, float lift, int argb) {
      // vertice da 1.21.1: 8 ints (x, y, z, cor, u, v, luz, normal)
      private static final int PASSO = 8;

      BakedQuad quad(BakedQuad original) {
         int[] dados = original.getVertexData().clone();
         Sprite antigo = original.getSprite();
         Sprite novo = antigo;
         int cor = original.getColorIndex();
         if (this.argb >>> 24 > 0) {
            SpriteAtlasTexture atlas = MinecraftClient.getInstance()
               .getBakedModelManager()
               .getAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
            Sprite brasa = atlas.getSprite(antigo.getContents().getId().toString().endsWith("_1") ? VisualTrio.Sprites.B : VisualTrio.Sprites.A);
            if (brasa != atlas.getSprite(MissingSprite.getMissingSpriteId())) {
               novo = brasa;
               cor = 0;
            }
         }

         for (int i = 0; i + PASSO <= dados.length; i += PASSO) {
            float x = Float.intBitsToFloat(dados[i]);
            float y = Float.intBitsToFloat(dados[i + 1]);
            float z = Float.intBitsToFloat(dados[i + 2]);
            dados[i] = Float.floatToRawIntBits(0.5F + (x - 0.5F) * this.width);
            dados[i + 1] = Float.floatToRawIntBits(y * this.height + this.lift);
            dados[i + 2] = Float.floatToRawIntBits(0.5F + (z - 0.5F) * this.width);
            if (novo != antigo) {
               float u = (Float.intBitsToFloat(dados[i + 4]) - antigo.getMinU()) / (antigo.getMaxU() - antigo.getMinU());
               float v = (Float.intBitsToFloat(dados[i + 5]) - antigo.getMinV()) / (antigo.getMaxV() - antigo.getMinV());
               dados[i + 4] = Float.floatToRawIntBits(novo.getFrameU(u));
               dados[i + 5] = Float.floatToRawIntBits(novo.getFrameV(v));
            }
         }

         return new BakedQuad(dados, cor, original.getFace(), novo, original.hasShade());
      }
   }

   static final class Sprites {
      static final Identifier A = Identifier.of("sober", "block/ember_a");
      static final Identifier B = Identifier.of("sober", "block/ember_b");
   }
}
