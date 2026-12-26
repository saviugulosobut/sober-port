package dev.sober.modules;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.Cameras;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Freecam extends Module {
   private static final PlayerInput SNEAKING = new PlayerInput(false, false, false, false, false, true, false);
   private final Setting<Integer> speed = this.add(
      new IntSetting("Speed", "Flying speed in blocks per second. Use the mouse wheel to change it while active.", 20, 1, 200)
   );
   private final Setting<Boolean> scrollSpeed = this.add(new BoolSetting("Scroll Speed", "Change the speed with the mouse wheel while flying.", true));
   private final Setting<Boolean> lookDirection = this.add(new BoolSetting("Fly Where You Look", "Moving forward also goes up or down with your view.", false));
   private final Setting<Integer> smoothness = this.add(new IntSetting("Smoothness", "0 stops instantly, higher values glide a little.", 0, 0, 10));
   private final Setting<Boolean> showAll = this.add(
      new BoolSetting("Show All Chunks", "Renders every loaded chunk, also behind walls, so nothing pops in while flying.", true)
   );
   private final Setting<Boolean> sneak = this.add(new BoolSetting("Sneak", "Your player sneaks while the camera flies around.", true));
   private final Setting<Boolean> hands = this.add(
      new BoolSetting("Show Hands", "Keeps your hands and what you hold, like totems, on screen while the camera flies.", true)
   );
   private Vec3d pos = Vec3d.ZERO;
   private Vec3d velocity = Vec3d.ZERO;
   private float yaw;
   private float pitch;
   private long lastFrame;
   private long enabledAt;
   private Perspective previous;
   private boolean previousCulling = true;

   public Freecam() {
      super("Freecam", "Fly the camera freely while your player stays where it is.", Category.BASE_FINDING);
   }

   @Override
   public void onEnable() {
      Cameras.exclusive(this);
      if (mc.player == null) {
         this.setEnabledSilently(false);
      } else {
         this.pos = mc.player.getEyePos();
         this.velocity = Vec3d.ZERO;
         this.lastFrame = 0L;
         this.enabledAt = System.nanoTime();
         this.yaw = mc.player.getYaw();
         this.pitch = mc.player.getPitch();
         this.previous = mc.options.getPerspective();
         mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
         if (this.showAll.get()) {
            this.previousCulling = mc.chunkCullingEnabled;
            mc.chunkCullingEnabled = false;
         }

         if (mc.worldRenderer != null) {
            mc.worldRenderer.scheduleTerrainUpdate();
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.previous != null) {
         mc.options.setPerspective(this.previous);
      }

      this.previous = null;
      if (this.showAll.get()) {
         mc.chunkCullingEnabled = this.previousCulling;
      }

      if (mc.worldRenderer != null) {
         mc.worldRenderer.scheduleTerrainUpdate();
      }
   }

   @Override
   public void onGameLeft() {
      this.setEnabled(false);
   }

   public Vec3d update() {
      long var1 = System.nanoTime();
      double var3 = this.lastFrame == 0L ? 0.0 : Math.min(0.1, (var1 - this.lastFrame) / 1.0E9);
      this.lastFrame = var1;
      Vec3d var5 = Vec3d.ZERO;
      if (mc.currentScreen == null) {
         double var6 = axis(mc.options.forwardKey.isPressed(), mc.options.backKey.isPressed());
         double var8 = axis(mc.options.leftKey.isPressed(), mc.options.rightKey.isPressed());
         double var10 = axis(mc.options.jumpKey.isPressed(), mc.options.sneakKey.isPressed());
         double var12 = Math.toRadians(this.yaw);
         double var14 = Math.sin(var12);
         double var16 = Math.cos(var12);
         Vec3d var18;
         if (this.lookDirection.get()) {
            double var19 = Math.toRadians(this.pitch);
            double var21 = Math.cos(var19);
            var18 = new Vec3d(-var14 * var21 * var6 + var16 * var8, -Math.sin(var19) * var6 + var10, var16 * var21 * var6 + var14 * var8);
         } else {
            var18 = new Vec3d(-var14 * var6 + var16 * var8, var10, var16 * var6 + var14 * var8);
         }

         if (var18.lengthSquared() > 1.0) {
            var18 = var18.normalize();
         }

         double var24 = this.speed.get().intValue();
         if (mc.options.sprintKey.isPressed()) {
            var24 *= 2.0;
         }

         var5 = var18.multiply(var24);
      }

      if (this.smoothness.get() == 0) {
         this.velocity = var5;
      } else {
         double var23 = 30.0 / this.smoothness.get().intValue();
         this.velocity = this.velocity.add(var5.subtract(this.velocity).multiply(1.0 - Math.exp(-var23 * var3)));
         if (var5.lengthSquared() == 0.0 && this.velocity.lengthSquared() < 1.0E-4) {
            this.velocity = Vec3d.ZERO;
         }
      }

      this.pos = this.pos.add(this.velocity.multiply(var3));
      return this.pos;
   }

   private static double axis(boolean var0, boolean var1) {
      return var0 == var1 ? 0.0 : (var0 ? 1.0 : -1.0);
   }

   public void turn(double var1, double var3) {
      this.yaw += (float)var1 * 0.15F;
      this.pitch = MathHelper.clamp(this.pitch + (float)var3 * 0.15F, -90.0F, 90.0F);
   }

   public boolean scroll(double var1) {
      if (!this.scrollSpeed.get()) {
         return false;
      } else {
         int var3 = this.speed.get() >= 40 ? 5 : (this.speed.get() >= 10 ? 2 : 1);
         this.speed.set(this.speed.get() + (int)Math.signum(var1) * var3);
         return true;
      }
   }

   public float hint() {
      if (!this.isActive()) {
         return 0.0F;
      } else {
         float var1 = Math.min(1.0F, (float)(System.nanoTime() - this.enabledAt) / 1.0E9F / 0.2F);
         float var2 = 1.0F - var1;
         return 1.0F - var2 * var2 * var2;
      }
   }

   public PlayerInput frozenInput() {
      return this.sneak.get() ? SNEAKING : PlayerInput.DEFAULT;
   }

   public boolean showsHands() {
      return this.isActive() && this.hands.get();
   }

   public float yaw() {
      return this.yaw;
   }

   public float pitch() {
      return this.pitch;
   }

   @Override
   public String getInfoString() {
      return this.speed.get() + " b/s";
   }
}
