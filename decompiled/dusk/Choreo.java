package dusk;

import dev.sober.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

final class Choreo {
   static final Dance[] moves = new Dance[]{
      new Dance("Citrus Rush", "Quick knee drops, wide arm sweeps and a high double punch."),
      new Dance("Ribbon Swing", "Swing both hands past the hips and switch the leading shoulder."),
      new Dance("Neon Shuffle", "Heel switches with a double cross-step."),
      new Dance("Clockwork", "Sharp mechanical stops and alternating arm locks."),
      new Dance("Comet Hop", "Spring up with a star jump and alternate knee lifts."),
      new Dance("Velvet Roll", "Slow shoulder rolls over a shifting two-step."),
      new Dance("Laser Point", "Diagonal overhead points with a toe tap."),
      new Dance("Wave Rider", "Lean into a surf stance and carve to the rhythm."),
      new Dance("Box Beat", "Quick alternating jabs and a low duck."),
      new Dance("Windmill Pop", "Opposing arm circles and skipping feet.")
   };
   static final int[] bpm = new int[]{132, 116, 124, 108, 140, 98, 126, 120, 112, 134};
   static int wait;
   static long start;

   static void register(ModuleManager var0) {
      for (Dance var4 : moves) {
         var0.add(var4);
      }
   }

   static int index(Dance var0) {
      for (int var1 = 0; var1 < moves.length; var1++) {
         if (moves[var1] == var0) {
            return var1;
         }
      }

      return -1;
   }

   static String song(Dance var0) {
      int var1 = index(var0);
      if (var1 >= 0) {
         return "beat" + var1;
      } else {
         return var0 == Dance.kick ? "switch_step" : (var0 == Dance.bounce ? "switch_up" : (var0 == Dance.wave ? "side_by_side" : "duo_dance"));
      }
   }

   static void tick(MinecraftClient var0) {
      Dance var1 = Dance.live;
      if (var1 != null && var0.player == null) {
         var1.setEnabled(false);
         var1 = null;
      }

      if (var1 != null && !var1.isActive()) {
         var1 = null;
      }

      if (var1 != null || StreamHud.last != null || StreamHud.sound != null) {
         SoundManager var2 = var0.getSoundManager();
         if (var1 != StreamHud.last || var1 == null || start != var1.start || StreamHud.sound == null || wait-- <= 0 && !var2.isPlaying(StreamHud.sound)) {
            if (StreamHud.sound != null) {
               var2.stop(StreamHud.sound);
            }

            StreamHud.sound = null;
            StreamHud.last = var1;
            if (var1 != null) {
               start = var1.start;
               wait = 60;
               StreamHud.sound = new PositionedSoundInstance(
                  Identifier.of("soberbeats", song(var1)),
                  SoundCategory.RECORDS,
                  0.68F,
                  1.0F,
                  Random.create(),
                  true,
                  0,
                  AttenuationType.NONE,
                  0.0,
                  0.0,
                  0.0,
                  true
               );
               var2.play(StreamHud.sound);
            }
         }
      }
   }

   static float s(double var0) {
      return (float)Math.sin(var0);
   }

   static float lock(double var0) {
      return (float)Math.tanh(5.0 * Math.sin(var0));
   }

   static void animate(PlayerEntityModel var0, boolean var1, double var2) {
      int var4 = index(Dance.live);
      if (var4 < 0) {
         Dance.animate(var0, var1, var2);
      } else {
         perform(var0, var4, var2);
      }
   }

   static void perform(PlayerEntityModel var0, int var1, double var2) {
      double var4 = Math.PI * var2 * bpm[var1] / 60.0;
      float var6 = Dance.smooth(var2 * 6.0);
      float var7 = s(var4);
      float var8 = s(var4 + (Math.PI / 2));
      float var9 = s(2.0 * var4);
      float var10 = 0.5F + 0.5F * s(2.0 * var4 - (Math.PI / 2));
      float var11 = s(0.5 * var4);
      float var12 = Math.max(0.0F, var7);
      float var13 = Math.max(0.0F, -var7);
      float var14 = pow4(Math.max(0.0F, s(var4 * 0.5 - (Math.PI / 4))));
      float var15 = var7 * 0.52F;
      float var16 = 0.0F;
      float var17 = 0.07F;
      float var18 = 0.2F * var8;
      float var19 = -0.075F * var7;
      float var20 = 0.1F * var9;
      float var21 = -0.3F;
      float var22 = -0.3F;
      float var23 = 0.2F;
      float var24 = -0.2F;
      float var25 = 0.0F;
      float var26 = 0.0F;
      float var27 = -0.28F * var12;
      float var28 = -0.28F * var13;
      float var29 = 0.1F;
      float var30 = -0.1F;
      switch (var1) {
         case 0:
            float var45 = lock(var4 + 0.28);
            var15 = 1.04F * var7;
            var17 = 0.04F + 0.29F * var10;
            var18 = 0.34F * var45;
            var21 = -0.66F - 0.73F * var8 - 1.55F * var14;
            var22 = -0.66F + 0.73F * var8 - 1.55F * var14;
            var23 = 0.69F + 0.78F * var9;
            var24 = -var23;
            var29 = 0.22F + 0.27F * var10;
            var30 = -var29;
            var27 -= 0.31F * var10;
            var28 -= 0.31F * var10;
            break;
         case 1:
            float var44 = s(var4 * 2.0 + 0.3);
            var15 = -1.18F * var44;
            var18 = 0.42F * var8;
            var19 = 0.14F * var44;
            var23 = 0.18F + 0.94F * var44;
            var24 = -0.18F + 0.94F * var44;
            var21 = -0.29F - 0.63F * var8;
            var22 = -0.29F + 0.63F * var8;
            var27 = -0.22F * var10;
            var28 = -0.22F * (1.0F - var10);
            var29 = 0.21F;
            var30 = -var29;
            break;
         case 2:
            var15 = 1.25F * var11;
            var18 = 0.36F * var9;
            var21 = -0.65F + 0.54F * var7;
            var22 = -0.65F - 0.54F * var7;
            var25 = 0.67F * var12;
            var26 = -0.67F * var13;
            var27 = -0.88F * var12 + 0.26F * var13;
            var28 = -0.88F * var13 + 0.26F * var12;
            var29 = 0.06F + 0.33F * var8;
            var30 = -0.06F + 0.33F * var8;
            var16 = -0.65F * Math.abs(var9);
            break;
         case 3:
            float var43 = lock(var4);
            float var48 = lock(var4 * 2.0);
            var15 = 0.72F * var43;
            var18 = 0.35F * var48;
            var19 = 0.16F * var43;
            var20 = 0.18F * lock(0.5 * var4);
            var21 = -1.38F - 0.85F * var43;
            var22 = -1.38F + 0.85F * var43;
            var23 = 0.68F + 0.53F * var48;
            var24 = -0.68F + 0.53F * var48;
            var27 = -0.42F * Math.max(0.0F, var43);
            var28 = -0.42F * Math.max(0.0F, -var43);
            break;
         case 4:
            float var42 = Math.max(0.0F, (var10 - 0.18F) / 0.82F);
            var16 = -3.6F * var42;
            var15 = 0.38F * var7;
            var17 = 0.22F * (1.0F - var42);
            var23 = 0.34F + 2.08F * var42;
            var24 = -var23;
            var29 = 0.1F + 0.58F * var42;
            var30 = -var29;
            var27 = -0.64F * var12;
            var28 = -0.64F * var13;
            var20 = -0.22F * var42;
            break;
         case 5:
            var15 = 1.2F * var11;
            var19 = 0.26F * var7;
            var18 = 0.48F * var8;
            var17 = 0.14F + 0.16F * s(var4 + 0.8);
            var21 = -0.94F - 0.86F * s(var4 - 0.4);
            var22 = -0.94F - 0.86F * s(var4 + 1.65);
            var23 = 0.83F + 0.6F * var8;
            var24 = -0.83F - 0.6F * var7;
            var25 = 0.4F * var11;
            var26 = -var25;
            break;
         case 6:
            float var41 = lock(var4 * 0.5);
            float var47 = 0.5F + 0.5F * var41;
            var15 = 0.86F * var41;
            var19 = 0.21F * var41;
            var18 = 0.27F * var8;
            var21 = -0.48F - 1.98F * var47;
            var22 = -0.48F - 1.98F * (1.0F - var47);
            var23 = 0.38F + 0.48F * var47;
            var24 = -0.86F + 0.48F * var47;
            var29 += 0.42F * var13;
            var30 -= 0.42F * var12;
            var20 = -0.24F * var10;
            break;
         case 7:
            var15 = 1.46F * var11;
            var17 = 0.28F + 0.14F * var9;
            var18 = 0.55F + 0.23F * var7;
            var19 = 0.26F * var11;
            var23 = 1.35F + 0.41F * var11;
            var24 = -1.35F + 0.41F * var11;
            var21 = -0.33F - 0.29F * var8;
            var22 = 0.23F + 0.27F * var7;
            var29 = 0.41F;
            var30 = -0.41F;
            var27 = -0.23F - 0.24F * var10;
            var28 = 0.22F;
            var20 = 0.1F * var8;
            break;
         case 8:
            float var40 = pow4(var12);
            float var32 = pow4(var13);
            var15 = 0.87F * var8;
            var17 = 0.1F + 0.42F * var14;
            var18 = 0.59F * (var40 - var32);
            var21 = -1.05F - 0.64F * var40;
            var22 = -1.05F - 0.64F * var32;
            var25 = -0.42F + 0.33F * var40;
            var26 = 0.42F - 0.33F * var32;
            var23 = 0.12F;
            var24 = -0.12F;
            var27 = -0.35F;
            var28 = 0.25F;
            var19 = 0.17F * var8;
            break;
         case 9:
            float var31 = s(var4 + 0.4);
            var23 = 1.5F + 1.29F * var31;
            var24 = -1.5F + 1.29F * var31;
            var21 = -0.6F - 0.9F * var8;
            var22 = -0.6F + 0.9F * var8;
            var18 = 0.35F * var7;
            var19 = 0.17F * var8;
            var16 = -1.48F * var10;
            var27 = -0.8F * var13;
            var28 = -0.8F * var12;
            var29 += var12 * 0.32F;
            var30 -= var13 * 0.32F;
      }

      ModelPart var46 = var0.head;
      ModelPart var49 = var0.body;
      ModelPart var33 = var0.rightArm;
      ModelPart var34 = var0.leftArm;
      ModelPart var35 = var0.rightLeg;
      ModelPart var36 = var0.leftLeg;
      Dance.turn(var46, var20, -var18 * 0.55F, var19 * 0.6F, var6);
      Dance.turn(var49, var17, var18, var19, var6);
      Dance.turn(var33, var21, var25 + var18, var23, var6);
      Dance.turn(var34, var22, var26 + var18, var24, var6);
      Dance.turn(var35, var27, var18 * 0.26F, var29, var6);
      Dance.turn(var36, var28, var18 * 0.26F, var30, var6);
      float var37 = var16 - 0.54F * var10;
      var46.originX += var15 * var6;
      var46.originY += var37 * var6;
      var49.originX += var15 * var6;
      var49.originY += var37 * var6;
      float var38 = 5.0F * (1.0F - (float)Math.cos(var18));
      float var39 = 5.0F * s(var18);
      var33.originX += (var15 + var38) * var6;
      var34.originX += (var15 - var38) * var6;
      var33.originZ += var39 * var6;
      var34.originZ -= var39 * var6;
      var33.originY += (var37 - 5.0F * var19) * var6;
      var34.originY += (var37 + 5.0F * var19) * var6;
      var35.originX += var15 * var6;
      var36.originX += var15 * var6;
      var35.originY += var16 * var6;
      var36.originY += var16 * var6;
   }

   static float pow4(float var0) {
      return var0 * var0 * var0 * var0;
   }
}
