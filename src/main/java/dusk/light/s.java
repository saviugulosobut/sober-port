package dusk.light;

import dev.sober.compat.gpu.Sistema;
import dev.sober.compat.gpu.GpuBuffer;
import dev.sober.compat.gpu.Std140Builder;
import dev.sober.compat.gpu.RenderPipeline;
import dev.sober.compat.gpu.CommandEncoder;
import dev.sober.compat.gpu.GpuDevice;
import dev.sober.compat.gpu.GpuQuery;
import dev.sober.compat.gpu.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.sober.compat.gpu.FilterMode;
import dev.sober.compat.gpu.GpuTextureView;
import dusk.ItemGlow;
import dusk.Wave;
import dusk.lighthooks.M1605;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.class_10017;
import net.minecraft.class_11659;
import dev.sober.compat.gpu.Amostrador;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPart.Cuboid;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

public final class s {
   static final int MAX_SLOTS = 128;
   private static final int MAX_RECTS = 16;
   private static final int SLOT_FLOATS = 16;
   private static final int UBO_SIZE = 352;
   private static final int SLOTS_SIZE = 8192;
   private static final int MAX_STEPS = 8;
   private static final int MAX_REACH = 126;
   private static final int ARM = 1;
   private static final int HELD = 2;
   private static final int FIRST_ENTITY = 3;
   private static final int MARKER = 1006632960;
   private static final float FADE_SECONDS = 0.35F;
   private static final float REVEAL_SECONDS = 0.6F;
   private static final float RIPPLE_SECONDS = 0.7F;
   private static final float HAND_GONE_SECONDS = 0.25F;
   private static final long FORGET_NANOS = 2000000000L;
   private static final int ROSE = 16740252;
   private static final int[] RARITY = new int[]{0, 16767354, 8840959, 16746220};
   private static final RenderStateDataKey<s.k> MARK = RenderStateDataKey.create(() -> "sober:radiance");
   private static final q WORLD = new q("Sober world glow");
   private static final q HAND = new q("Sober hand glow");
   private static final Int2ObjectOpenHashMap<s.h> TRACKS = new Int2ObjectOpenHashMap();
   private static final s.h ARM_TRACK = new s.h(0.137F);
   private static final s.h HELD_TRACK = new s.h(0.571F);
   private static long lastNanos;
   private static long frame;
   private static float dt;
   private static float flow;
   private static float fadeLinear;
   private static float fade;
   private static boolean active;
   private static boolean inLevel;
   @Nullable
   private static ClientWorld lastLevel;
   private static final Matrix4f levelViewProjection = new Matrix4f();
   private static final Matrix4f hudProjection = new Matrix4f();
   private static final Matrix4f handMatrix = new Matrix4f();
   private static final Vector4f corner = new Vector4f();
   private static int width = 1;
   private static int height = 1;
   private static float px = 1.0F;
   private static final float[] slots = new float[2048];
   private static int slotCount = 3;
   private static boolean maskStarted;
   private static boolean handDrawn;
   private static long handSeen;
   private static final Item[] heldNow = new Item[2];
   private static final Item[] heldLast = new Item[2];
   private static boolean submittingItem;
   private static final float[] armBounds = new float[4];
   private static final float[] heldBounds = new float[4];
   private static float line;
   private static float halo;
   private static float wisps;
   private static float lineWidth;
   private static float glow;
   private static float fill;
   private static float sparkles;
   private static final float[] palette = new float[9];
   private static final float[] paletteTarget = new float[9];
   private static boolean settled;
   private static final j TARGETS = new j();
   private static GpuBuffer uniforms;
   private static GpuBuffer slotUniforms;
   private static GpuBuffer stepUniforms;
   private static ByteBuffer staging;
   private static ByteBuffer slotStaging;
   private static ByteBuffer stepStaging;
   private static int stepStride;
   private static final float[] rects = new float[64];
   private static int rectCount;
   @Nullable
   private static String lastError;
   private static boolean timing;
   private static GpuQuery pendingQuery;
   private static double timingGpu;
   private static double timingCpu;
   private static int timingFrames;

   private s() {
   }

   public static void beginFrame(Matrix4f var0, Matrix4f var1) {
      if (false) {
         inLevel = false;
      } else {
         long var2 = System.nanoTime();
         boolean var4 = lastNanos != 0L && var2 - lastNanos < 500000000L;
         dt = var4 ? Math.min((float)(var2 - lastNanos) / 1.0E9F, 0.1F) : 0.0F;
         lastNanos = var2;
         frame++;
         MinecraftClient var5 = MinecraftClient.getInstance();
         ItemGlow var6 = ItemGlow.RADIANCE;
         if (var5.world != lastLevel) {
            lastLevel = var5.world;
            TRACKS.clear();
            ARM_TRACK.restart();
            HELD_TRACK.restart();
            settled = false;
         }

         fadeLinear = var4 ? approach(fadeLinear, var6.enabled() ? 1.0F : 0.0F, dt / 0.35F) : (var6.enabled() ? 1.0F : 0.0F);
         fade = fadeLinear * fadeLinear * (3.0F - 2.0F * fadeLinear);
         WORLD.reset();
         HAND.reset();
         slotCount = 3;
         maskStarted = false;
         handDrawn = false;
         active = fade > 0.0F && var5.world != null && var5.player != null && !var5.gameRenderer.isRenderingPanorama() && ready();
         if (!active) {
            settled = false;
            inLevel = false;
         } else {
            inLevel = true;
            ease(var6);
            flow = flow + dt * var6.speed.floatValue();
            if (flow > 3600.0F) {
               flow -= 3600.0F;
            }

            levelViewProjection.set(var1).mul(var0);
            Framebuffer var7 = var5.getFramebuffer();
            width = var7.textureWidth;
            height = var7.textureHeight;
            px = Math.max(0.75F, height / 1080.0F);
            if (!TRACKS.isEmpty()) {
               TRACKS.values().removeIf(var2x -> var2 - var2x.seen > 2000000000L);
            }
         }
      }
   }

   public static void endLevel() {
      inLevel = false;
   }

   private static void ease(ItemGlow var0) {
      Wave.Palette var1 = Wave.Palette.resolve((String)var0.palette.get(), var0.color.argb());
      set(paletteTarget, 0, var1.first);
      set(paletteTarget, 3, var1.second);
      set(paletteTarget, 6, var1.accent);
      float var2 = settled ? 1.0F - (float)Math.exp(-dt * 6.0) : 1.0F;

      for (int var3 = 0; var3 < palette.length; var3++) {
         palette[var3] = palette[var3] + (paletteTarget[var3] - palette[var3]) * var2;
      }

      String var6 = (String)var0.style.get();
      boolean var4 = var6.equals("Aura");
      boolean var5 = var6.equals("Outline");
      line = line + ((var4 ? 0.5F : 1.0F) - line) * var2;
      halo = halo + ((var4 ? 0.3F : (var5 ? 0.14F : 1.0F)) - halo) * var2;
      wisps = wisps + ((var4 ? 1.0F : 0.0F) - wisps) * var2;
      lineWidth = lineWidth + (var0.width.floatValue() - lineWidth) * var2;
      glow = glow + (var0.glow.floatValue() - glow) * var2;
      fill = fill + (var0.fill.floatValue() - fill) * var2;
      sparkles = sparkles + ((var0.sparkles.enabled() ? 1.0F : 0.0F) - sparkles) * var2;
      settled = true;
   }

   public static void extract(Entity var0, class_10017 var1) {
      if (active && inLevel && !var1.field_53333) {
         try {
            ItemGlow var2 = ItemGlow.RADIANCE;
            MinecraftClient var3 = MinecraftClient.getInstance();
            if (!radiates(var0, var2, var3) || slotCount >= 128) {
               return;
            }

            double var4 = Math.sqrt(var1.field_53332);
            float var6 = var2.range.floatValue();
            if (var4 > var6) {
               return;
            }

            s.h var7 = (s.h)TRACKS.get(var0.getId());
            long var8 = System.nanoTime();
            if (var7 == null) {
               var7 = new s.h(hash(var0.getId()));
               TRACKS.put(var0.getId(), var7);
            }

            var7.seen = var8;
            float var10 = 1.0F - smoothstep(var6 * 0.8F, var6, (float)var4);
            var10 *= visibility(var3, (float)var4);
            if (var0 instanceof LivingEntity var11 && var11.isDead()) {
               var10 *= 1.0F - Math.min(1.0F, var11.deathTime / 10.0F);
            }

            int var22 = 0;
            float var12 = 0.0F;
            if (var2.health.enabled() && var0 instanceof LivingEntity var13 && var13.getMaxHealth() > 0.0F) {
               float var14 = Math.clamp(var13.getHealth() / var13.getMaxHealth(), 0.0F, 1.0F);
               var22 = 16740252;
               var12 = 0.9F * (1.0F - smoothstep(0.3F, 0.95F, var14));
            }

            if (var2.rarity.enabled() && var0 instanceof ItemEntity var23) {
               int var25 = RARITY[var23.getStack().getRarity().ordinal()];
               if (var25 != 0) {
                  var22 = var25;
                  var12 = 0.8F;
               }
            }

            step(var7, var10, var0 == var3.targetedEntity, var22, var12);
            int var24 = slotCount++;
            int var26 = var24 * 16;
            float var15 = Math.max(0.6F, 0.35F * Math.max(var1.field_53329, var1.field_53330));
            float var16 = var1.field_53329 * 0.5F + var15;
            Vec3d var17 = var3.gameRenderer.getCamera().getPos();
            project(
               levelViewProjection,
               (float)(var1.field_53325 - var17.x),
               (float)(var1.field_53326 - var17.y),
               (float)(var1.field_53327 - var17.z),
               var16,
               -var15,
               var1.field_53330 + var15,
               var26
            );
            float var18 = slots[var26 + 3] - slots[var26 + 1];
            float var19 = Math.clamp(var18 / (150.0F * px), var0 instanceof ItemEntity ? 0.6F : 0.5F, 1.0F);
            clampToScreen(var26);
            fillSlot(var26, var7, var19, (float)var4);
            var1.setData(MARK, new s.k(frame, var24));
         } catch (Throwable var20) {
            fail(var20);
         }
      }
   }

   private static boolean radiates(Entity var0, ItemGlow var1, MinecraftClient var2) {
      if (!(var0 instanceof PlayerEntity)) {
         if (var0 instanceof ItemEntity) {
            return var1.drops.enabled();
         } else if (!(var0 instanceof ArmorStandEntity) && var0 instanceof LivingEntity) {
            String var3 = (String)var1.mobs.get();

            return switch (var3) {
               case "Monsters" -> var0 instanceof Monster;
               case "All" -> true;
               default -> false;
            };
         } else {
            return false;
         }
      } else {
         return var1.players.enabled() && (var0 != var2.player || !var2.options.getPerspective().isFirstPerson());
      }
   }

   public static class_11659 collector(class_10017 var0, class_11659 var1) {
      if (false) {
         return var1;
      } else {
         s.k var2 = (s.k)var0.getData(MARK);
         if (var2 != null && var2.frame == frame && active && true) {
            int var3 = 1006632960 | var2.slot;
            return new w(var1, var1, () -> var3);
         } else {
            return var1;
         }
      }
   }

   public static void onDamage(@Nullable Entity var0, int var1, int var2) {
      if (var0 != null && (var1 >= 0 || var2 >= 0) && ItemGlow.RADIANCE.enabled() && ItemGlow.RADIANCE.hits.enabled()) {
         MinecraftClient var3 = MinecraftClient.getInstance();
         if (var0 == var3.player) {
            hit(ARM_TRACK);
            hit(HELD_TRACK);
         }

         s.h var4 = (s.h)TRACKS.get(var0.getId());
         if (var4 != null) {
            hit(var4);
         }
      }
   }

   private static void hit(s.h var0) {
      var0.flash = 1.0F;
      var0.ripple = 0.0F;
   }

   @Nullable
   public static VertexConsumer maskBuffer(int var0, RenderLayer var1) {
      if ((var0 & 0xFF000000) != 1006632960) {
         return null;
      } else {
         int var2 = var0 & 0xFF;
         RenderLayer var3 = var1.isOutline() ? var1 : var1.getAffectedOutline().orElse(null);
         return (VertexConsumer)(active && var3 != null && var2 > 0 && var2 < 128 ? (var2 < 3 ? HAND : WORLD).consumer(var2, var3) : s.n.INSTANCE);
      }
   }

   public static void drawWorldMask() {
      if (true) {
         if (active) {
            try {
               if (WORLD.isEmpty()) {
                  return;
               }

               Framebuffer var0 = MinecraftClient.getInstance().getFramebuffer();
               GpuTextureView var1 = dev.sober.compat.gpu.Alvo.profundidade(var0);
               if (var1 == null) {
                  WORLD.reset();
                  return;
               }

               TARGETS.ensure(var0.textureWidth, var0.textureHeight);
               WORLD.draw(TARGETS.maskView, var1, !maskStarted);
               maskStarted = true;
            } catch (Throwable var2) {
               WORLD.reset();
               fail(var2);
            }
         }
      }
   }

   public static void hudProjection(int var0, int var1, float var2) {
      hudProjection.setPerspective(var2 * (float) (Math.PI / 180.0), (float)var0 / var1, 0.05F, 100.0F);
   }

   public static float handLight(float[] var0) {
      System.arraycopy(palette, 0, var0, 0, palette.length);
      ItemGlow var1 = ItemGlow.RADIANCE;
      return !active || !var1.hand.enabled() && !var1.items.enabled() ? 0.0F : fade;
   }

   public static class_11659 handCollector(class_11659 var0) {
      if (!active) {
         return var0;
      } else {
         ItemGlow var1 = ItemGlow.RADIANCE;
         boolean var2 = var1.hand.enabled();
         boolean var3 = var1.items.enabled();
         if (!var2 && !var3) {
            return var0;
         } else {
            handMatrix.set(hudProjection).mul(RenderSystem.getModelViewMatrix());
            reset(armBounds);
            reset(heldBounds);
            submittingItem = false;
            heldNow[0] = heldNow[1] = null;
            return new w(var0, var0, new s.i(var2, var3));
         }
      }
   }

   public static void submittingItem(@Nullable ItemStack var0) {
      submittingItem = var0 != null;
      if (var0 != null && !var0.isEmpty()) {
         heldNow[heldNow[0] == null ? 0 : 1] = var0.getItem();
      }
   }

   public static void drawHandMask() {
      if (active) {
         try {
            if (HAND.isEmpty()) {
               return;
            }

            MinecraftClient var0 = MinecraftClient.getInstance();
            ClientPlayerEntity var1 = var0.player;
            long var2 = System.nanoTime();
            if ((float)(var2 - handSeen) > 2.5E8F) {
               ARM_TRACK.restart();
               HELD_TRACK.restart();
            }

            handSeen = var2;
            if (heldNow[0] != heldLast[0] || heldNow[1] != heldLast[1]) {
               HELD_TRACK.reveal = 0.0F;
            }

            heldLast[0] = heldNow[0];
            heldLast[1] = heldNow[1];
            ItemGlow var4 = ItemGlow.RADIANCE;
            float var5 = var1 == null ? 1.0F : Math.clamp(var1.getHealth() / Math.max(var1.getMaxHealth(), 1.0F), 0.0F, 1.0F);
            int var6 = var4.health.enabled() ? 16740252 : 0;
            float var7 = var4.health.enabled() ? 0.9F * (1.0F - smoothstep(0.3F, 0.95F, var5)) : 0.0F;
            step(ARM_TRACK, 1.0F, false, var6, var7);
            int var8 = var6;
            float var9 = var7;
            if (var4.rarity.enabled() && var1 != null) {
               int var10 = RARITY[Math.max(var1.getMainHandStack().getRarity().ordinal(), var1.getOffHandStack().getRarity().ordinal())];
               if (var10 != 0 && var7 < 0.5F) {
                  var8 = var10;
                  var9 = 0.8F;
               }
            }

            step(HELD_TRACK, 1.0F, false, var8, var9);
            handSlot(1, ARM_TRACK, armBounds);
            handSlot(2, HELD_TRACK, heldBounds);
            Framebuffer var13 = var0.getFramebuffer();
            GpuTextureView var11 = dev.sober.compat.gpu.Alvo.profundidade(var13);
            if (var11 == null) {
               HAND.reset();
               return;
            }

            TARGETS.ensure(var13.textureWidth, var13.textureHeight);
            HAND.draw(TARGETS.maskView, var11, !maskStarted);
            maskStarted = true;
            handDrawn = true;
         } catch (Throwable var12) {
            HAND.reset();
            fail(var12);
         }
      }
   }

   private static void handSlot(int var0, s.h var1, float[] var2) {
      int var3 = var0 * 16;
      System.arraycopy(var2, 0, slots, var3, 4);
      clampToScreen(var3);
      if (slots[var3] >= slots[var3 + 2] || slots[var3 + 1] >= slots[var3 + 3]) {
         slots[var3] = slots[var3 + 1] = 0.0F;
         slots[var3 + 2] = slots[var3 + 3] = -1.0F;
      }

      fillSlot(var3, var1, 1.0F, 0.0F);
   }

   private static void measure(ModelPart var0, MatrixStack var1, float[] var2) {
      M1605 var3 = (M1605)(Object)var0;
      if (var0.visible) {
         var1.push();
         var0.rotate(var1);
         if (!var0.hidden) {
            Matrix4f var4 = var1.peek().getPositionMatrix();

            for (Cuboid var6 : var3.soberGlow$cubes()) {
               for (int var7 = 0; var7 < 8; var7++) {
                  include(
                     var4,
                     ((var7 & 1) == 0 ? var6.minX : var6.maxX) / 16.0F,
                     ((var7 & 2) == 0 ? var6.minY : var6.maxY) / 16.0F,
                     ((var7 & 4) == 0 ? var6.minZ : var6.maxZ) / 16.0F,
                     var2
                  );
               }
            }
         }

         for (ModelPart var9 : var3.soberGlow$children().values()) {
            measure(var9, var1, var2);
         }

         var1.pop();
      }
   }

   private static void include(Matrix4f var0, float var1, float var2, float var3, float[] var4) {
      var0.transform(corner.set(var1, var2, var3, 1.0F));
      handMatrix.transform(corner);
      if (!(corner.w <= 1.0E-4F)) {
         float var5 = (corner.x / corner.w * 0.5F + 0.5F) * width;
         float var6 = (corner.y / corner.w * 0.5F + 0.5F) * height;
         var4[0] = Math.min(var4[0], var5);
         var4[1] = Math.min(var4[1], var6);
         var4[2] = Math.max(var4[2], var5);
         var4[3] = Math.max(var4[3], var6);
      }
   }

   private static void step(s.h var0, float var1, boolean var2, int var3, float var4) {
      float var5 = 1.0F - (float)Math.exp(-dt * 9.0);
      var0.presence = var0.presence + (var1 - var0.presence) * var5;
      var0.focus = var0.focus + ((var2 ? 1.0F : 0.0F) - var0.focus) * (1.0F - (float)Math.exp(-dt * 8.0));
      var0.reveal = Math.min(1.0F, var0.reveal + dt / 0.6F);
      var0.flash = var0.flash * (float)Math.exp(-dt * 5.0);
      var0.ripple = Math.min(1.0F, var0.ripple + dt / 0.7F);
      float var6 = var0.tint <= 0.001F && var4 > 0.0F ? 1.0F : 1.0F - (float)Math.exp(-dt * 4.0);
      if (var4 > 0.0F) {
         var0.tintR = var0.tintR + ((var3 >> 16 & 0xFF) / 255.0F - var0.tintR) * var6;
         var0.tintG = var0.tintG + ((var3 >> 8 & 0xFF) / 255.0F - var0.tintG) * var6;
         var0.tintB = var0.tintB + ((var3 & 0xFF) / 255.0F - var0.tintB) * var6;
      }

      var0.tint = var0.tint + (var4 - var0.tint) * (1.0F - (float)Math.exp(-dt * 4.0));
   }

   private static void fillSlot(int var0, s.h var1, float var2, float var3) {
      slots[var0 + 4] = var1.tintR;
      slots[var0 + 5] = var1.tintG;
      slots[var0 + 6] = var1.tintB;
      slots[var0 + 7] = var1.tint;
      slots[var0 + 8] = var1.presence;
      slots[var0 + 9] = var1.focus;
      slots[var0 + 10] = var1.flash;
      slots[var0 + 11] = var1.ripple;
      slots[var0 + 12] = smoothstep(0.0F, 1.0F, var1.reveal);
      slots[var0 + 13] = var2;
      slots[var0 + 14] = var1.seed;
      slots[var0 + 15] = var3;
   }

   private static void project(Matrix4f var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      float var8 = Float.POSITIVE_INFINITY;
      float var9 = Float.POSITIVE_INFINITY;
      float var10 = Float.NEGATIVE_INFINITY;
      float var11 = Float.NEGATIVE_INFINITY;

      for (int var12 = 0; var12 < 8; var12++) {
         var0.transform(
            corner.set(var1 + ((var12 & 1) == 0 ? -var4 : var4), var2 + ((var12 & 2) == 0 ? var5 : var6), var3 + ((var12 & 4) == 0 ? -var4 : var4), 1.0F)
         );
         if (corner.w <= 0.05F) {
            var9 = 0.0F;
            var8 = 0.0F;
            var10 = width;
            var11 = height;
            break;
         }

         float var13 = (corner.x / corner.w * 0.5F + 0.5F) * width;
         float var14 = (corner.y / corner.w * 0.5F + 0.5F) * height;
         var8 = Math.min(var8, var13);
         var9 = Math.min(var9, var14);
         var10 = Math.max(var10, var13);
         var11 = Math.max(var11, var14);
      }

      slots[var7] = var8;
      slots[var7 + 1] = var9;
      slots[var7 + 2] = var10;
      slots[var7 + 3] = var11;
   }

   private static void clampToScreen(int var0) {
      slots[var0] = Math.max(0.0F, slots[var0]);
      slots[var0 + 1] = Math.max(0.0F, slots[var0 + 1]);
      slots[var0 + 2] = Math.min((float)width, slots[var0 + 2]);
      slots[var0 + 3] = Math.min((float)height, slots[var0 + 3]);
   }

   private static float visibility(MinecraftClient var0, float var1) {
      CameraSubmersionType var2 = var0.gameRenderer.getCamera().getSubmersionType();

      float var3 = switch (var2) {
         case WATER -> 30.0F;
         case LAVA, POWDER_SNOW -> 3.0F;
         default -> Float.MAX_VALUE;
      };
      ClientPlayerEntity var4 = var0.player;
      if (var4 != null && (var4.hasStatusEffect(StatusEffects.BLINDNESS) || var4.hasStatusEffect(StatusEffects.DARKNESS))) {
         var3 = Math.min(var3, 8.0F);
      }

      return var3 == Float.MAX_VALUE ? 1.0F : 1.0F - smoothstep(var3 * 0.45F, var3, var1);
   }

   public static void composite() {
      boolean var0 = maskStarted;
      maskStarted = false;
      if (active && var0) {
         long var1 = System.nanoTime();

         try {
            MinecraftClient var3 = MinecraftClient.getInstance();
            Framebuffer var4 = var3.getFramebuffer();
            GpuTextureView var5 = dev.sober.compat.gpu.Alvo.cor(var4);
            if (var5 == null || !TARGETS.fits(var4.textureWidth, var4.textureHeight)) {
               return;
            }

            int var6 = reach();
            if (!rects(var6)) {
               return;
            }

            GpuDevice var7 = Sistema.getDevice();
            CommandEncoder var8 = var7.createCommandEncoder();
            ensureUniforms(var7);
            writeUniforms(var8, var6);
            int var9 = writeSteps(var8, var6);
            Amostrador var10 = Sistema.getSamplerCache().method_75294(FilterMode.NEAREST);
            GpuQuery var11 = timing ? beginTiming(var8) : null;

            try {
               int var12 = rectCount * 6;
               pass(
                  var8,
                  "coarse field",
                  TARGETS.coarseAView,
                  true,
                  Pipelines.RADIANCE_SEED,
                  var12,
                  var1x -> var1x.bindTexture("MaskSampler", TARGETS.maskView, var10)
               );
               GpuTextureView var13 = TARGETS.coarseAView;
               GpuTextureView var14 = TARGETS.coarseBView;

               for (int var15 = 0; var15 < var9; var15++) {
                  GpuTextureView var16 = var13;
                  long var17 = (long)var15 * stepStride;
                  pass(var8, "flood " + var15, var14, var15 == 0, Pipelines.RADIANCE_FLOOD, var12, var4x -> {
                     var4x.setUniform("RadianceStep", stepUniforms.slice(var17, 16L));
                     var4x.bindTexture("FloodSampler", var16, var10);
                  });
                  var13 = var14;
                  var14 = var16;
               }

               GpuTextureView var24 = var13;
               pass(var8, "field", TARGETS.fieldView, true, Pipelines.RADIANCE_REFINE, var12, var2 -> {
                  var2.bindTexture("MaskSampler", TARGETS.maskView, var10);
                  var2.bindTexture("FloodSampler", var24, var10);
               });
               pass(var8, "light", var5, false, Pipelines.RADIANCE, var12, var1x -> {
                  var1x.bindTexture("MaskSampler", TARGETS.maskView, var10);
                  var1x.bindTexture("FieldSampler", TARGETS.fieldView, var10);
               });
            } finally {
               if (var11 != null) {
                  var8.timerQueryEnd(var11);
                  pendingQuery = var11;
               }
            }

            if (timing) {
               timingCpu = timingCpu + (System.nanoTime() - var1) / 1000000.0;
            }
         } catch (Throwable var23) {
            fail(var23);
         }
      }
   }

   private static void pass(CommandEncoder var0, String var1, GpuTextureView var2, boolean var3, RenderPipeline var4, int var5, Consumer<RenderPass> var6) {
      RenderPass var7 = var0.createRenderPass(() -> "Sober Item Glow " + var1, var2, var3 ? OptionalInt.of(0) : OptionalInt.empty());

      try {
         var7.setPipeline(var4);
         var7.setUniform("SoberRadiance", uniforms);
         var7.setUniform("SoberRadianceSlots", slotUniforms);
         var6.accept(var7);
         var7.draw(0, var5);
      } catch (Throwable var11) {
         if (var7 != null) {
            try {
               var7.close();
            } catch (Throwable var10) {
               var11.addSuppressed(var10);
            }
         }

         throw var11;
      }

      if (var7 != null) {
         var7.close();
      }
   }

   private static int reach() {
      float var0 = haloReach() * halo;
      float var1 = auraReach() * 2.05F * wisps;
      float var2 = Math.max(var0, var1);

      for (int var3 = 1; var3 < slotCount; var3++) {
         if (slots[var3 * 16 + 11] < 1.0F) {
            var2 = Math.max(var2, 52.0F);
            break;
         }
      }

      if (sparkles > 0.01F) {
         var2 = Math.max(var2, 12.0F);
      }

      return Math.min(126, (int)Math.ceil((lineWidth + var2) * px + 3.0F));
   }

   private static boolean rects(int var0) {
      rectCount = 0;
      float[] var1 = new float[slotCount * 4];
      int var2 = 0;

      for (int var3 = 1; var3 < slotCount; var3++) {
         int var4 = var3 * 16;
         if (!(slots[var4 + 2] < slots[var4]) && !(slots[var4 + 8] <= 0.002F) && (var3 >= 3 || handDrawn)) {
            float var5 = Math.max(0.0F, slots[var4] - var0);
            float var6 = Math.max(0.0F, slots[var4 + 1] - var0);
            float var7 = Math.min((float)width, slots[var4 + 2] + var0);
            float var8 = Math.min((float)height, slots[var4 + 3] + var0);
            if (!(var5 >= var7) && !(var6 >= var8)) {
               var1[var2 * 4] = var5;
               var1[var2 * 4 + 1] = var6;
               var1[var2 * 4 + 2] = var7;
               var1[var2 * 4 + 3] = var8;
               var2++;
            }
         }
      }

      if (var2 == 0) {
         return false;
      } else {
         boolean var9 = true;

         while (var9) {
            var9 = false;

            for (int var10 = 0; var10 < var2 && !var9; var10++) {
               for (int var13 = var10 + 1; var13 < var2; var13++) {
                  if (var1[var10 * 4] <= var1[var13 * 4 + 2]
                     && var1[var13 * 4] <= var1[var10 * 4 + 2]
                     && var1[var10 * 4 + 1] <= var1[var13 * 4 + 3]
                     && var1[var13 * 4 + 1] <= var1[var10 * 4 + 3]) {
                     var1[var10 * 4] = Math.min(var1[var10 * 4], var1[var13 * 4]);
                     var1[var10 * 4 + 1] = Math.min(var1[var10 * 4 + 1], var1[var13 * 4 + 1]);
                     var1[var10 * 4 + 2] = Math.max(var1[var10 * 4 + 2], var1[var13 * 4 + 2]);
                     var1[var10 * 4 + 3] = Math.max(var1[var10 * 4 + 3], var1[var13 * 4 + 3]);
                     System.arraycopy(var1, --var2 * 4, var1, var13 * 4, 4);
                     var9 = true;
                     break;
                  }
               }
            }
         }

         if (var2 > 16) {
            for (int var11 = 1; var11 < var2; var11++) {
               var1[0] = Math.min(var1[0], var1[var11 * 4]);
               var1[1] = Math.min(var1[1], var1[var11 * 4 + 1]);
               var1[2] = Math.max(var1[2], var1[var11 * 4 + 2]);
               var1[3] = Math.max(var1[3], var1[var11 * 4 + 3]);
            }

            var2 = 1;
         }

         for (int var12 = 0; var12 < var2; var12++) {
            rects[var12 * 4] = (float)Math.floor(var1[var12 * 4]) / width * 2.0F - 1.0F;
            rects[var12 * 4 + 1] = (float)Math.floor(var1[var12 * 4 + 1]) / height * 2.0F - 1.0F;
            rects[var12 * 4 + 2] = (float)Math.ceil(var1[var12 * 4 + 2]) / width * 2.0F - 1.0F;
            rects[var12 * 4 + 3] = (float)Math.ceil(var1[var12 * 4 + 3]) / height * 2.0F - 1.0F;
         }

         rectCount = var2;
         return true;
      }
   }

   private static void writeUniforms(CommandEncoder var0, int var1) {
      float var2 = haloReach() * px;
      float var3 = auraReach() * px;
      Std140Builder var4 = Std140Builder.intoBuffer(staging.clear())
         .putVec4(width, height, px, flow)
         .putVec4(lineWidth * px, line, halo, wisps)
         .putVec4(var2, var3, 0.4F + 0.8F * glow, fill)
         .putVec4(palette[0], palette[1], palette[2], fade)
         .putVec4(palette[3], palette[4], palette[5], var1)
         .putVec4(palette[6], palette[7], palette[8], sparkles);

      for (int var5 = 0; var5 < 16; var5++) {
         var4.putVec4(rects[var5 * 4], rects[var5 * 4 + 1], rects[var5 * 4 + 2], rects[var5 * 4 + 3]);
      }

      var0.writeToBuffer(uniforms.slice(), var4.get());
      Std140Builder var7 = Std140Builder.intoBuffer(slotStaging.clear());

      for (byte var6 = 0; var6 < slotCount * 16; var6 += 4) {
         var7.putVec4(slots[var6], slots[var6 + 1], slots[var6 + 2], slots[var6 + 3]);
      }

      var0.writeToBuffer(slotUniforms.slice(0L, slotCount * 16L * 4L), var7.get());
   }

   private static float haloReach() {
      return 12.0F + 36.0F * glow;
   }

   private static float auraReach() {
      return 14.0F + 34.0F * glow;
   }

   private static int writeSteps(CommandEncoder var0, int var1) {
      int var2 = Integer.highestOneBit(Math.max(1, (var1 + 1) / 2));
      int var3 = 0;
      stepStaging.clear();

      for (int var4 = var2; var4 >= 1 && var3 < 8; var4 >>= 1) {
         stepStaging.putFloat(var3++ * stepStride, var4);
      }

      stepStaging.limit(var3 * stepStride);
      var0.writeToBuffer(stepUniforms.slice(0L, (long)var3 * stepStride), stepStaging);
      return var3;
   }

   private static boolean ready() {
      GpuDevice var0 = Sistema.getDevice();
      return true
         && valid(var0, Pipelines.RADIANCE_MASK)
         && valid(var0, Pipelines.RADIANCE_SEED)
         && valid(var0, Pipelines.RADIANCE_FLOOD)
         && valid(var0, Pipelines.RADIANCE_REFINE)
         && valid(var0, Pipelines.RADIANCE);
   }

   private static boolean valid(GpuDevice var0, RenderPipeline var1) {
      return var0.precompilePipeline(var1).isValid();
   }

   private static void ensureUniforms(GpuDevice var0) {
      if (uniforms == null) {
         uniforms = var0.createBuffer(() -> "Sober Item Glow uniforms", 136, 352L);
         staging = MemoryUtil.memAlloc(352);
         slotUniforms = var0.createBuffer(() -> "Sober Item Glow slots", 136, 8192L);
         slotStaging = MemoryUtil.memAlloc(8192);
         stepStride = Math.max(16, var0.getUniformOffsetAlignment());
         stepUniforms = var0.createBuffer(() -> "Sober Item Glow flood steps", 136, stepStride * 8L);
         stepStaging = MemoryUtil.memCalloc(stepStride * 8);
      }
   }

   private static void fail(Throwable var0) {
      String var1 = var0.toString();
      if (!var1.equals(lastError)) {
         lastError = var1;
         Wave.LOGGER.error("Sober Item Glow failed", var0);
      }
   }

   public static void setTiming(boolean var0) {
      timing = var0;
      timingGpu = 0.0;
      timingCpu = 0.0;
      timingFrames = 0;
   }

   @Nullable
   private static GpuQuery beginTiming(CommandEncoder var0) {
      if (pendingQuery != null) {
         OptionalLong var1 = pendingQuery.getValue();
         if (var1.isEmpty()) {
            return null;
         }

         pendingQuery.close();
         pendingQuery = null;
         timingGpu = timingGpu + var1.getAsLong() / 1000000.0;
         if (++timingFrames == 240) {
            Wave.LOGGER
               .info(
                  "Sober Item Glow: {} ms CPU, {} ms GPU per frame ({} slots, {} rects, {}x{}, {})",
                  new Object[]{
                     String.format(Locale.ROOT, "%.3f", timingCpu / timingFrames),
                     String.format(Locale.ROOT, "%.3f", timingGpu / timingFrames),
                     slotCount - 3 + (handDrawn ? 2 : 0),
                     rectCount,
                     width,
                     height,
                     ItemGlow.RADIANCE.style.get()
                  }
               );
            timingGpu = 0.0;
            timingCpu = 0.0;
            timingFrames = 0;
         }
      }

      return var0.timerQueryBegin();
   }

   private static void reset(float[] var0) {
      var0[0] = var0[1] = Float.POSITIVE_INFINITY;
      var0[2] = var0[3] = Float.NEGATIVE_INFINITY;
   }

   private static float hash(int var0) {
      int var1 = var0 * -1640531527;
      var1 ^= var1 >>> 15;
      var1 *= -2048144789;
      var1 ^= var1 >>> 13;
      return (var1 & 65535) / 65536.0F;
   }

   private static float smoothstep(float var0, float var1, float var2) {
      float var3 = Math.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
      return var3 * var3 * (3.0F - 2.0F * var3);
   }

   private static float approach(float var0, float var1, float var2) {
      return var0 < var1 ? Math.min(var1, var0 + var2) : Math.max(var1, var0 - var2);
   }

   private static void set(float[] var0, int var1, int var2) {
      var0[var1] = (var2 >> 16 & 0xFF) / 255.0F;
      var0[var1 + 1] = (var2 >> 8 & 0xFF) / 255.0F;
      var0[var1 + 2] = (var2 & 0xFF) / 255.0F;
   }

   private static final class h {
      final float seed;
      float presence;
      float focus;
      float flash;
      float ripple = 1.0F;
      float reveal;
      float tintR;
      float tintG;
      float tintB;
      float tint;
      long seen;

      h(float var1) {
         this.seed = var1;
      }

      void restart() {
         this.presence = 0.0F;
         this.reveal = 0.0F;
         this.flash = 0.0F;
         this.ripple = 1.0F;
      }
   }

   private record i(boolean arm, boolean held) implements w.a {
      @Override
      public int marker() {
         if (s.submittingItem) {
            return this.held ? 1006632962 : 0;
         } else {
            return this.arm ? 1006632961 : 0;
         }
      }

      private float[] bounds() {
         return s.submittingItem ? s.heldBounds : s.armBounds;
      }

      @Override
      public void model(Model<?> var1, MatrixStack var2) {
         s.measure(var1.method_63512(), var2, this.bounds());
      }

      @Override
      public void part(ModelPart var1, MatrixStack var2) {
         s.measure(var1, var2, this.bounds());
      }

      @Override
      public void quads(List<BakedQuad> var1, MatrixStack var2) {
         Matrix4f var3 = var2.peek().getPositionMatrix();
         float[] var4 = this.bounds();

         for (BakedQuad var6 : var1) {
            for (int var7 = 0; var7 < 4; var7++) {
               Vector3fc var8 = var6.method_76648(var7);
               s.include(var3, var8.x(), var8.y(), var8.z(), var4);
            }
         }
      }

      @Override
      public void block(MatrixStack var1) {
         Matrix4f var2 = var1.peek().getPositionMatrix();
         float[] var3 = this.bounds();

         for (int var4 = 0; var4 < 8; var4++) {
            s.include(var2, (float)(var4 & 1), (float)(var4 >> 1 & 1), (float)(var4 >> 2 & 1), var3);
         }
      }
   }

   private record k(long frame, int slot) {
   }

   private static final class n implements VertexConsumer {
      static final s.n INSTANCE = new s.n();

      @Override
      public VertexConsumer vertex(float x, float y, float z) {
         return this;
      }

      @Override
      public VertexConsumer color(int red, int green, int blue, int alpha) {
         return this;
      }

      @Override
      public VertexConsumer color(int argb) {
         return this;
      }

      @Override
      public VertexConsumer texture(float u, float v) {
         return this;
      }

      @Override
      public VertexConsumer overlay(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer light(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer normal(float x, float y, float z) {
         return this;
      }

      public VertexConsumer method_75298(float var1) {
         return this;
      }
   }
}
