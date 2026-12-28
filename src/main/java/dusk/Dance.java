package dusk;

import dev.sober.module.Category;
import dev.sober.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;

public final class Dance extends Module {
   static final Dance kick = new Dance("L-Step", "Side kicks with a raised arm and a shoulder swing.");
   static final Dance bounce = new Dance("Billy Bounce Remix", "Double bounce with heel lifts and swinging arms.");
   static final Dance wave = new Dance("Sky Wave", "Reach overhead with alternating arm waves.");
   static final Dance slide = new Dance("Side Glide", "Glide sideways with a heel sweep.");
   static Dance live;
   long start;

   Dance(String var1, String var2) {
      super(var1, var2, Category.EMODES);
   }

   @Override
   public void onEnable() {
      if (live != null && live != this) {
         live.setEnabled(false);
      }

      live = this;
      this.start = System.nanoTime();
   }

   @Override
   public void onDisable() {
      if (live == this) {
         live = null;
      }
   }

   @Override
   public void onGameLeft() {
      this.setEnabled(false);
   }

   public static void pose(PlayerEntityModel var0, LivingEntity var1) {
      Dance var2 = live;
      if (var2 != null && var2.isActive()) {
         ClientPlayerEntity var3 = MinecraftClient.getInstance().player;
         if (var3 != null && var1 == var3 && !var3.hasVehicle() && var3.getVehicle() == null && var3.isAlive()) {
            Choreo.animate(var0, var2 == kick, (System.nanoTime() - var2.start) * 1.0E-9);
            // na 1.21.1 as camadas da skin sao pecas separadas
            var0.hat.copyTransform(var0.head);
            var0.jacket.copyTransform(var0.body);
            var0.rightSleeve.copyTransform(var0.rightArm);
            var0.leftSleeve.copyTransform(var0.leftArm);
            var0.rightPants.copyTransform(var0.rightLeg);
            var0.leftPants.copyTransform(var0.leftLeg);
         }
      }
   }

   static float smooth(double var0) {
      float var2 = (float)Math.max(0.0, Math.min(1.0, var0));
      return var2 * var2 * (3.0F - 2.0F * var2);
   }

   static void turn(ModelPart var0, float var1, float var2, float var3, float var4) {
      var0.pitch = var0.pitch + (var1 - var0.pitch) * var4;
      var0.yaw = var0.yaw + (var2 - var0.yaw) * var4;
      var0.roll = var0.roll + (var3 - var0.roll) * var4;
   }

   static void lStep(PlayerEntityModel var0, double var1) {
      double var3 = var1 * 2.35;
      double var5 = var3 - Math.floor(var3);
      int var7 = ((long)var3 & 1L) == 0L ? -1 : 1;
      float var8 = smooth(var1 / 0.19);
      float var9 = smooth((var5 - 0.09) / 0.34) * (1.0F - smooth((var5 - 0.53) / 0.41));
      float var10 = (float)Math.max(0.0, 1.0 - Math.pow((var5 - 0.48) / 0.42, 2.0));
      float var11 = (float)Math.sin(var3 * Math.PI);
      float var12 = (float)Math.cos((Math.PI * 2) * var5);
      float var13 = 1.36F * var11;
      float var14 = -1.52F * var10;

      for (ModelPart var18 : new ModelPart[]{var0.head, var0.body, var0.rightArm, var0.leftArm, var0.rightLeg, var0.leftLeg}) {
         var18.pivotX += var13 * var8;
         var18.pivotY += var14 * var8;
      }

      turn(var0.head, 0.05F + 0.085F * var12, 0.09F * var11, -0.082F * var11, var8);
      turn(var0.body, -0.055F * var10, 0.16F * var11, 0.052F * var11, var8);
      ModelPart var19 = var0.rightArm;
      var19.pivotX -= 1.1F * var8;
      var19.pivotZ -= 1.7F * var8;
      turn(var19, -2.39F + 0.045F * var12, -0.13F + 0.065F * var11, 0.56F - 0.052F * var11, var8);
      turn(var0.leftArm, -0.21F + 0.26F * var11, 0.12F, -0.27F - 0.24F * var10 + 0.09F * var11, var8);

      for (byte var20 = -1; var20 <= 1; var20 += 2) {
         ModelPart var21 = var20 < 0 ? var0.rightLeg : var0.leftLeg;
         float var22 = var20 == var7 ? var9 : 0.0F;
         turn(var21, 0.11F * var10 - 1.31F * var22, -var20 * 0.78F * var22, -var20 * (0.07F + 0.36F * var22) + 0.085F * var11, var8);
      }
   }

   static void animate(PlayerEntityModel var0, boolean var1, double var2) {
      if (var1) {
         lStep(var0, var2);
      } else {
         double var4 = var2 * Math.PI * 2.08;
         float var6 = (float)Math.sin(var4);
         float var7 = (float)Math.cos(var4);
         float var8 = var6 * var6;
         boolean var9 = live == wave;
         boolean var10 = live == slide;
         float var11 = Math.min(1.0F, (float)var2 * 6.0F);
         float var12 = 1.55F * (1.0F - var8) - 0.26F * var8;
         if (var10) {
            var12 = 0.7F * var8;
         }

         for (ModelPart var16 : new ModelPart[]{var0.head, var0.body, var0.rightArm, var0.leftArm, var0.rightLeg, var0.leftLeg}) {
            var16.pivotY += var12 * var11;
            var16.pivotX += var6 * var11 * (var10 ? 3.0F : 1.3F);
         }

         var0.head.pitch += var11 * (0.23F * (1.0F - var8));
         var0.head.roll += var11 * 0.15F * var6;
         var0.body.yaw += var11 * var6 * 0.23F;

         for (int var25 : new int[]{-1, 1}) {
            ModelPart var17 = var25 < 0 ? var0.rightLeg : var0.leftLeg;
            ModelPart var18 = var25 < 0 ? var0.rightArm : var0.leftArm;
            float var19 = Math.max(0.0F, var25 * var6);
            var19 *= var19;
            var17.pitch = var17.pitch + var11 * (0.46F * var19 - 0.31F * var25 * var7 - var17.pitch);
            var17.roll = var17.roll + var11 * (-var25 * (0.06F + 0.24F * var19) - var17.roll);
            var17.pivotY -= var11 * (1.35F * var19);
            float var20 = -0.45F + 0.83F * var7 * var25;
            float var21 = -var25 * (0.22F + 0.45F * var8);
            if (var9) {
               var20 = -2.77F + 0.32F * var25 * var7;
               var21 = 0.69F * var6 - var25 * 0.34F;
            }

            if (var10) {
               var21 = -var25 * 1.16F + 0.23F * var6;
               var20 = -0.21F;
               var17.roll = var11 * (var6 * 0.46F - var25 * 0.13F);
               var17.pitch = var11 * var25 * 0.17F * var7;
            }

            var18.pitch = var18.pitch + var11 * (var20 - var18.pitch);
            var18.roll = var18.roll + var11 * (var21 - var18.roll);
            var18.yaw += var11 * (0.38F * var6);
         }
      }
   }
}
