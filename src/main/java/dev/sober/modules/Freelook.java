package dev.sober.modules;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.Cameras;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;

public class Freelook extends Module {
   private static final double ENTER = 0.28;
   private static final double EXIT = 0.22;
   private static final double HEAD = 0.7;
   private static final double VANILLA_DISTANCE = 4.0;
   private final Setting<Integer> distance = this.add(
      new IntSetting("Distance", "Camera distance in blocks. Use the mouse wheel to change it while active.", 4, 1, 50)
   );
   private final Setting<Boolean> throughWalls = this.add(
      new BoolSetting("Through Walls", "The camera goes through blocks instead of getting pushed in front of them.", true)
   );
   private final Setting<Integer> smoothness = this.add(new IntSetting("Smoothness", "How smooth the zoom with the mouse wheel feels.", 6, 0, 10));
   private final Setting<Boolean> animation = this.add(
      new BoolSetting("Animation", "The camera glides smoothly out of your head when Freelook turns on, and back when it turns off.", true)
   );
   private float yaw;
   private float pitch;
   private double shownDistance;
   private long lastFrame;
   private Perspective previous;
   private long enterAt;
   private double enterFrom;
   private boolean exiting;
   private long exitAt;
   private float exitYaw;
   private float exitPitch;
   private double exitFrom;

   public Freelook() {
      super("Freelook", "Look around your player without turning. The camera goes through walls and zooms with the mouse wheel.", Category.BASE_FINDING);
   }

   @Override
   public void onEnable() {
      Cameras.exclusive(this);
      if (mc.player == null) {
         this.setEnabledSilently(false);
      } else {
         if (this.exiting) {
            this.exiting = false;
            this.enterFrom = this.shownDistance;
         } else {
            this.yaw = mc.player.getYaw();
            this.pitch = mc.player.getPitch();
            this.previous = mc.options.getPerspective();
            this.enterFrom = this.previous == Perspective.FIRST_PERSON ? 0.0 : 4.0;
         }

         this.enterAt = System.nanoTime();
         this.lastFrame = 0L;
         if (!this.animation.get()) {
            this.shownDistance = this.distance.get().intValue();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
         } else {
            this.shownDistance = this.enterFrom;
            if (this.enterFrom >= 0.7) {
               mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.animation.get() && mc.player != null && mc.world != null && this.previous != null) {
         this.exiting = true;
         this.exitAt = System.nanoTime();
         this.exitYaw = this.yaw;
         this.exitPitch = this.pitch;
         this.exitFrom = this.shownDistance;
      } else {
         this.finishExit();
      }
   }

   private void finishExit() {
      this.exiting = false;
      if (this.previous != null) {
         mc.options.setPerspective(this.previous);
      }

      this.previous = null;
   }

   @Override
   public void onGameLeft() {
      this.setEnabled(false);
      if (this.exiting) {
         this.finishExit();
      }
   }

   public boolean exiting() {
      if (this.exiting && (mc.player == null || mc.world == null)) {
         this.finishExit();
      }

      return this.exiting;
   }

   public void turn(double var1, double var3) {
      this.yaw += (float)var1 * 0.15F;
      this.pitch = MathHelper.clamp(this.pitch + (float)var3 * 0.15F, -90.0F, 90.0F);
   }

   public void scroll(double var1) {
      this.distance.set(this.distance.get() - (int)Math.signum(var1));
   }

   private static double easeOut(double var0) {
      double var2 = 1.0 - Math.max(0.0, Math.min(1.0, var0));
      return 1.0 - var2 * var2 * var2;
   }

   private static double easeInOut(double var0) {
      var0 = Math.max(0.0, Math.min(1.0, var0));
      return var0 < 0.5 ? 4.0 * var0 * var0 * var0 : 1.0 - Math.pow(-2.0 * var0 + 2.0, 3.0) / 2.0;
   }

   private double exitProgress() {
      return easeInOut((System.nanoTime() - this.exitAt) / 1.0E9 / 0.22);
   }

   public double distance() {
      long var1 = System.nanoTime();
      double var3 = this.lastFrame == 0L ? 0.0 : Math.min(0.1, (var1 - this.lastFrame) / 1.0E9);
      this.lastFrame = var1;
      if (this.exiting) {
         double var9 = this.exitProgress();
         double var10 = this.previous == Perspective.FIRST_PERSON ? 0.0 : 4.0;
         this.shownDistance = MathHelper.lerp(var9, this.exitFrom, var10);
         if (this.previous == Perspective.FIRST_PERSON && this.shownDistance < 0.7) {
            mc.options.setPerspective(Perspective.FIRST_PERSON);
         }

         if (var9 >= 1.0) {
            this.finishExit();
         }

         return this.shownDistance;
      } else {
         double var5 = this.distance.get().intValue();
         double var7 = (var1 - this.enterAt) / 1.0E9;
         if (this.animation.get() && var7 < 0.28) {
            this.shownDistance = MathHelper.lerp(easeOut(var7 / 0.28), this.enterFrom, var5);
         } else if (this.smoothness.get() == 0) {
            this.shownDistance = var5;
         } else {
            this.shownDistance = this.shownDistance + (var5 - this.shownDistance) * (1.0 - Math.exp(-var3 * (22.0 - this.smoothness.get().intValue() * 2.0)));
         }

         if (this.shownDistance >= 0.7 && mc.options.getPerspective() == Perspective.FIRST_PERSON) {
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
         }

         return this.shownDistance;
      }
   }

   public boolean throughWalls() {
      return this.throughWalls.get();
   }

   public float yaw() {
      return this.exiting && mc.player != null ? MathHelper.lerpAngleDegrees((float)this.exitProgress(), this.exitYaw, mc.player.getYaw()) : this.yaw;
   }

   public float pitch() {
      return this.exiting && mc.player != null ? MathHelper.lerp((float)this.exitProgress(), this.exitPitch, mc.player.getPitch()) : this.pitch;
   }

   public float hint() {
      if (!this.exiting && this.isActive()) {
         double var1 = (System.nanoTime() - this.enterAt) / 1.0E9;
         return var1 < 0.2 ? (float)easeOut(var1 / 0.2) : 1.0F;
      } else {
         return 0.0F;
      }
   }

   @Override
   public String getInfoString() {
      return this.distance.get() + "m";
   }
}
