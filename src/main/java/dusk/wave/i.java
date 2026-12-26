package dusk.wave;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import dusk.Wave;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

public final class i {
   static final int MAX_WAVES = 48;
   static final int GRID = 64;
   private static final double FALL_LEAST = 0.6;
   private static final double FALL_MOST = 6.0;
   private static final double STEP_DISTANCE = 1.6666666666666667;
   private static final double OTHERS_RANGE = 48.0;
   static final List<d.h> waves = new ArrayList<>();
   private static final v GROUND = new v();
   private static final Int2ObjectMap<i.f> footings = new Int2ObjectOpenHashMap();
   @Nullable
   private static ClientWorld lastLevel;
   static double clock;
   private static long lastFrame;
   private static boolean framed;
   static final Matrix4f viewProj = new Matrix4f();
   static final Matrix4f inverse = new Matrix4f();
   static float focal;
   static double camX;
   static double camY;
   static double camZ;
   @Nullable
   static GpuBufferSlice fog;
   static boolean shaders;
   static int originX;
   static int originZ;
   static int baseY;
   static final float[] tops = new float[4096];
   static final float[] sinks = new float[4096];
   static final float[] shines = new float[4096];
   static final float[] hues = new float[4096];
   private static final float[] weights = new float[4096];
   static int boxX0 = 64;
   static int boxZ0 = 64;
   static int boxX1 = -1;
   static int boxZ1 = -1;
   static float deepest;
   static float highest;
   static boolean moving;
   private static double frozenAge = -1.0;
   private static boolean demo;
   private static double lastDemo;
   private static float demoFall = 3.0F;
   private static boolean watchAll;
   private static String lastError;

   private i() {
   }

   public static void onLand(Entity var0, double var1) {
      MinecraftClient var3 = MinecraftClient.getInstance();
      if (var0 == var3.player && Wave.SHOCKWAVE.enabled() && !var0.isSpectator()) {
         land(var0.getX(), var0.getY(), var0.getZ(), var1);
      }
   }

   public static void onStep(Entity var0) {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (var0 == var1.player && var0.isOnGround() && Wave.SHOCKWAVE.enabled() && Wave.SHOCKWAVE.steps.enabled() && !var0.isSpectator()) {
         step(var0.getX(), var0.getY(), var0.getZ());
      }
   }

   public static void onBlast(Vec3d var0, float var1) {
      MinecraftClient var2 = MinecraftClient.getInstance();
      Wave var3 = Wave.SHOCKWAVE;
      if (var3.enabled()
         && var3.blasts.enabled()
         && var2.world != null
         && var2.player != null
         && !(var2.player.method_73189().squaredDistanceTo(var0) > 2304.0)) {
         double var4 = ground(var2.world, var0, var1 + 2.0);
         if (!Double.isNaN(var4)) {
            float var6 = Math.clamp(var1 / 4.0F, 0.5F, 1.6F);
            spawn(
               new d.h(var0.x, var0.z, var4, clock, var3.size.floatValue() * (5.0F + 5.0F * var6), var3.strength.floatValue() * (0.2F + 0.09F * var6), hue(), 2)
            );
         }
      }
   }

   static void land(double var0, double var2, double var4, double var6) {
      if (!(var6 < 0.6)) {
         Wave var8 = Wave.SHOCKWAVE;
         float var9 = (float)Math.clamp((var6 - 0.6) / 5.4, 0.0, 1.0);
         float var10 = var8.size.floatValue() * (3.4F + 7.0F * var9);
         float var11 = var8.strength.floatValue() * (0.16F + 0.14F * var9);
         spawn(new d.h(var0, var4, var2, clock, var10, var11, hue(), 0));
      }
   }

   static void step(double var0, double var2, double var4) {
      spawn(new d.h(var0, var4, var2, clock, 1.25F, Wave.SHOCKWAVE.strength.floatValue() * 0.07F, hue(), 1));
   }

   public static void previewLand(LivingEntity var0, double var1) {
      land(var0.getX(), var0.getY(), var0.getZ(), var1);
   }

   public static void previewStep(LivingEntity var0, double var1, double var3) {
      step(var0.getX() + var1, var0.getY(), var0.getZ() + var3);
   }

   public static void previewBlast(LivingEntity var0, double var1, double var3) {
      Wave var5 = Wave.SHOCKWAVE;
      spawn(new d.h(var0.getX() + var1, var0.getZ() + var3, var0.getY(), clock, var5.size.floatValue() * 10.0F, var5.strength.floatValue() * 0.29F, hue(), 2));
   }

   private static void spawn(d.h var0) {
      if (waves.size() >= 48) {
         waves.removeFirst();
      }

      waves.add(var0);
   }

   private static float hue() {
      return ThreadLocalRandom.current().nextFloat();
   }

   private static double ground(ClientWorld var0, Vec3d var1, double var2) {
      BlockHitResult var4 = var0.raycast(new RaycastContext(var1, var1.add(0.0, -var2, 0.0), ShapeType.COLLIDER, FluidHandling.ANY, ShapeContext.absent()));
      return var4.getType() == Type.BLOCK && var4.getSide() == Direction.UP ? var4.getPos().y : Double.NaN;
   }

   private static void watchOthers(MinecraftClient var0, ClientWorld var1) {
      Wave var2 = Wave.SHOCKWAVE;
      if ((var2.others.enabled() || watchAll) && var0.player != null) {
         int var3 = 0;
         if (watchAll) {
            for (Entity var5 : var1.getEntities()) {
               if (var5 instanceof LivingEntity var6 && var5 != var0.player) {
                  watch(var0.player, var6, var2.steps.enabled());
                  var3++;
               }
            }
         } else {
            for (AbstractClientPlayerEntity var9 : var1.getPlayers()) {
               if (var9 != var0.player) {
                  watch(var0.player, var9, var2.steps.enabled());
                  var3++;
               }
            }
         }

         if (footings.size() > var3) {
            footings.values().removeIf(var0x -> !var0x.seen);
         }

         ObjectIterator var8 = footings.values().iterator();

         while (var8.hasNext()) {
            i.f var10 = (i.f)var8.next();
            var10.seen = false;
         }
      } else {
         footings.clear();
      }
   }

   private static void watch(ClientPlayerEntity var0, LivingEntity var1, boolean var2) {
      i.f var3 = (i.f)footings.get(var1.getId());
      if (var3 == null) {
         footings.put(var1.getId(), new i.f(var1));
      } else {
         var3.seen = true;
         if (var1.age != var3.tick) {
            var3.tick = var1.age;
            double var4 = var1.getX();
            double var6 = var1.getY();
            double var8 = var1.getZ();
            boolean var10 = var1.isOnGround();
            boolean var11 = var1.isInvisibleTo(var0)
               || var1.isSpectator()
               || var1.hasVehicle()
               || var1.isTouchingWater()
               || var1.isFallFlying()
               || var1.squaredDistanceTo(var0) > 2304.0;
            if (!var10) {
               var3.peak = var3.grounded ? var6 : Math.max(var3.peak, var6);
               var3.walked = 0.0;
            } else if (!var3.grounded) {
               if (!var11) {
                  land(var4, var6, var8, var3.peak - var6);
               }

               var3.walked = 0.0;
            } else {
               double var12 = var4 - var3.x;
               double var14 = var8 - var3.z;
               var3.walked = var3.walked + Math.sqrt(var12 * var12 + var14 * var14);
               if (var3.walked > 1.6666666666666667) {
                  var3.walked--;
                  if (var2 && !var11) {
                     step(var4, var6, var8);
                  }
               }
            }

            var3.grounded = var10;
            var3.x = var4;
            var3.z = var8;
         }
      }
   }

   public static void clear() {
      waves.clear();
      footings.clear();
      GROUND.clear();
      moving = false;
   }

   public static void beginFrame(Camera var0, Matrix4fc var1, Matrix4fc var2, GpuBufferSlice var3) {
      framed = Wave.SHOCKWAVE.enabled();
      if (framed) {
         viewProj.set(var2).mul(var1);
         viewProj.invert(inverse);
         focal = var2.m11();
         Vec3d var4 = var0.method_71156();
         camX = var4.x;
         camY = var4.y;
         camZ = var4.z;
         fog = var3;
         shaders = false;
         if (shaders && !waves.isEmpty()) {
         }
      }
   }

   public static void render(boolean var0) {
      if (var0 == cyberspace() && true) {
         boolean var1 = framed;
         framed = false;
         MinecraftClient var2 = MinecraftClient.getInstance();
         ClientWorld var3 = var2.world;
         if (var3 != lastLevel) {
            lastLevel = var3;
            clear();
         }

         if (var1 && var3 != null) {
            long var4 = System.nanoTime();
            float var6 = lastFrame == 0L ? 0.0F : Math.min((float)(var4 - lastFrame) / 1.0E9F, 0.1F);
            lastFrame = var4;
            if (frozenAge < 0.0 && !var2.isPaused()) {
               clock += var6;
            }

            watchOthers(var2, var3);
            if (demo && var2.player != null && frozenAge < 0.0 && clock - lastDemo > 2.4) {
               lastDemo = clock;
               land(var2.player.getX(), var2.player.getY(), var2.player.getZ(), demoFall);
            }

            double var7 = clock;
            waves.removeIf(var2x -> !var2x.alive(var7));
            if (waves.isEmpty()) {
               moving = false;
            } else {
               GROUND.tick(var4);

               try {
                  build(var3, var7);
                  if (moving) {
                     dusk.wave.f.draw(var2);
                  }
               } catch (Throwable var11) {
                  String var10 = var11.toString();
                  if (!var10.equals(lastError)) {
                     lastError = var10;
                     Wave.LOGGER.error("Sober shockwave failed", var11);
                  }
               }
            }
         } else {
            if (!waves.isEmpty() || !footings.isEmpty()) {
               clear();
            }

            lastFrame = 0L;
         }
      }
   }

   private static boolean cyberspace() {
      return false;
   }

   static void build(ClientWorld var0, double var1) {
      int var3 = (int)Math.floor(camX);
      int var4 = (int)Math.floor(camZ);
      originX = var3 - 32;
      originZ = var4 - 32;
      baseY = (int)Math.floor(camY);

      for (int var5 = boxZ0; var5 <= boxZ1; var5++) {
         int var6 = var5 * 64;
         Arrays.fill(tops, var6 + boxX0, var6 + boxX1 + 1, Float.NaN);
         Arrays.fill(sinks, var6 + boxX0, var6 + boxX1 + 1, 0.0F);
         Arrays.fill(shines, var6 + boxX0, var6 + boxX1 + 1, 0.0F);
         Arrays.fill(hues, var6 + boxX0, var6 + boxX1 + 1, 0.0F);
         Arrays.fill(weights, var6 + boxX0, var6 + boxX1 + 1, 0.0F);
      }

      boxZ0 = 64;
      boxX0 = 64;
      boxZ1 = -1;
      boxX1 = -1;

      for (d.h var27 : waves) {
         float var7 = var27.extent() + 1.0F;
         int var8 = Math.max((int)Math.floor(var27.x - var7) - originX, 0);
         int var9 = Math.min((int)Math.floor(var27.x + var7) - originX, 63);
         int var10 = Math.max((int)Math.floor(var27.z - var7) - originZ, 0);
         int var11 = Math.min((int)Math.floor(var27.z + var7) - originZ, 63);
         if (var8 <= var9 && var10 <= var11) {
            boxX0 = Math.min(boxX0, var8);
            boxZ0 = Math.min(boxZ0, var10);
            boxX1 = Math.max(boxX1, var9);
            boxZ1 = Math.max(boxZ1, var11);

            for (int var12 = var10; var12 <= var11; var12++) {
               int var13 = originZ + var12;

               for (int var14 = var8; var14 <= var9; var14++) {
                  int var15 = originX + var14;
                  int var16 = var12 * 64 + var14;
                  float var17 = tops[var16];
                  if (Float.isNaN(var17)) {
                     var17 = GROUND.top(var0, var15, var13, var27.floor);
                     if (Float.isNaN(var17)) {
                        continue;
                     }

                     tops[var16] = var17;
                  }

                  double var18 = var15 + 0.5;
                  double var20 = var13 + 0.5;
                  float var22 = d.sink(var27, var18, var20, var17, var1);
                  float var23 = d.shine(var27, var18, var20, var17, var1);
                  sinks[var16] = sinks[var16] + var22;
                  shines[var16] = shines[var16] + var23;
                  float var24 = Math.abs(var22) + var23 * 0.05F;
                  if (var24 > weights[var16]) {
                     weights[var16] = var24;
                     hues[var16] = d.turn(var27, var18, var20);
                  }
               }
            }
         }
      }

      deepest = 0.0F;
      highest = 0.0F;
      moving = false;
      if (boxX1 >= boxX0) {
         for (int var26 = boxZ0; var26 <= boxZ1; var26++) {
            for (int var28 = boxX0; var28 <= boxX1; var28++) {
               int var29 = var26 * 64 + var28;
               float var30 = Math.clamp(sinks[var29], -0.25F, 0.45F);
               sinks[var29] = var30;
               shines[var29] = Math.min(shines[var29], 1.0F);
               deepest = Math.max(deepest, var30);
               highest = Math.max(highest, -var30);
               if (Math.abs(var30) > 0.0015F || shines[var29] > 0.01F) {
                  moving = true;
               }
            }
         }
      }
   }

   static {
      Arrays.fill(tops, Float.NaN);
   }

   private static final class f {
      double x;
      double z;
      double peak;
      double walked;
      boolean grounded;
      int tick;
      boolean seen = true;

      f(LivingEntity var1) {
         this.x = var1.getX();
         this.z = var1.getZ();
         this.peak = var1.getY();
         this.grounded = var1.isOnGround();
         this.tick = var1.age;
      }
   }
}
