package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.ItemSetting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.lwjgl.glfw.GLFW;

public final class AimAssistModule extends SoberModule {
   private final BoolSetting onlySlot;
   private final BoolSetting onlyItem;
   private final BoolSetting onLeftClick;
   private final BoolSetting stopVertical;
   private final BoolSetting stopHorizontal;
   private final BoolSetting filterFov;
   private final BoolSetting visibleOnly;
   private final BoolSetting horizontal;
   private final BoolSetting vertical;
   private final SoberModule.NumberOption slot;
   private final SoberModule.NumberOption radius;
   private final SoberModule.NumberOption fov;
   private final ItemSetting item;
   private final EnumSetting aimAt;
   private final SoberModule.RangeOption verticalSpeed;
   private final SoberModule.RangeOption horizontalSpeed;
   private float sampledVertical;
   private float sampledHorizontal;

   public AimAssistModule() {
      super("Aim Assist", "Track a nearby player with separate yaw and pitch speeds");
      this.group("Options");
      this.onlySlot = this.flag("Only slot", false);
      this.slot = this.number("Slot", 1.0, 9.0, 1.0, 1.0);
      this.onlyItem = this.flag("Only item", false);
      this.item = this.item("Item", Items.DIAMOND_SWORD);
      this.onLeftClick = this.flag("On left click", false);
      this.aimAt = this.choice("Aim at", AimAssistModule.AimAt.Chest);
      this.stopVertical = this.flag("Stop vertical", true);
      this.stopHorizontal = this.flag("Stop horizontal", false);
      this.radius = this.number("Radius", 0.1, 64.0, 32.0, 0.1);
      this.fov = this.number("Fov", 5.0, 360.0, 180.0, 1.0);
      this.group("Timing");
      this.verticalSpeed = this.range("Vertical speed", 10.0, 0.1, 2.0, 4.0);
      this.horizontalSpeed = this.range("Horizontal speed", 10.0, 0.1, 2.0, 4.0);
      this.group("Options");
      this.filterFov = this.flag("Filter FOV", false);
      this.visibleOnly = this.flag("Visible only", false);
      this.horizontal = this.flag("Horizontal", true);
      this.vertical = this.flag("Vertical", true);
   }

   @Override
   public void onEnable() {
      this.sampledVertical = (float)this.verticalSpeed.sampleDouble();
      this.sampledHorizontal = (float)this.horizontalSpeed.sampleDouble();
   }

   @Override
   public void frame(Action event) {
      if (mc.player != null && mc.world != null && mc.currentScreen == null) {
         if (!this.onlySlot.get() || mc.player.getInventory().getSelectedSlot() == this.slot.getIntValue() - 1) {
            if (!this.onlyItem.get() || mc.player.getMainHandStack().getItem() == this.item.get()) {
               if (!this.onLeftClick.get() || GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) == 1) {
                  PlayerEntity target = this.findTarget();
                  if (target != null) {
                     double height = this.aimAt.get() == AimAssistModule.AimAt.Head ? 1.62 : (this.aimAt.get() == AimAssistModule.AimAt.Chest ? 1.0 : 0.5);
                     float[] angles = this.anglesTo(target.getEntityPos().add(0.0, height, 0.0));
                     if (!(this.angleDistance(angles) > this.fov.getIntValue() / 2.0)) {
                        boolean looking = mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() == target;
                        if (this.horizontal.get() && (!this.stopHorizontal.get() || !looking)) {
                           mc.player.setYaw(interpolateAngle(mc.player.getYaw(), angles[0], this.sampledHorizontal / 50.0F));
                        }

                        if (this.vertical.get() && (!this.stopVertical.get() || !looking)) {
                           mc.player.setPitch(interpolateAngle(mc.player.getPitch(), angles[1], this.sampledVertical / 50.0F));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private PlayerEntity findTarget() {
      PlayerEntity result = null;
      double nearest = this.radius.getDoubleValue();

      for (PlayerEntity candidate : mc.world.getPlayers()) {
         if (candidate != mc.player && !candidate.isDead() && !(candidate.getHealth() <= 0.0F)) {
            double distance = mc.player.distanceTo(candidate);
            if (!(distance > this.radius.getDoubleValue())
               && (!this.filterFov.get() || !(this.angleDistance(this.anglesTo(candidate.getEntityPos().add(0.0, 1.0, 0.0))) > this.fov.getIntValue() / 2.0))
               && (!this.visibleOnly.get() || this.visible(candidate))
               && distance < nearest) {
               nearest = distance;
               result = candidate;
            }
         }
      }

      return result;
   }

   private boolean visible(PlayerEntity target) {
      return this.clearRay(target.getEyePos()) || this.clearRay(target.getEntityPos().add(0.0, 1.0, 0.0)) || this.clearRay(target.getEntityPos());
   }

   private boolean clearRay(Vec3d to) {
      return mc.world.raycast(new RaycastContext(mc.player.getEyePos(), to, ShapeType.COLLIDER, FluidHandling.NONE, mc.player)).getType() == Type.MISS;
   }

   private float[] anglesTo(Vec3d to) {
      Vec3d delta = to.subtract(mc.player.getEyePos());
      return new float[]{
         (float)Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0F,
         (float)(-Math.toDegrees(Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z))))
      };
   }

   private double angleDistance(float[] angles) {
      float yaw = MathHelper.wrapDegrees(angles[0] - mc.player.getYaw());
      float pitch = angles[1] - mc.player.getPitch();
      return Math.sqrt(yaw * yaw + pitch * pitch);
   }

   private static float interpolateAngle(float from, float to, float fraction) {
      return from + MathHelper.wrapDegrees(to - from) * fraction;
   }

   public static enum AimAt {
      Head,
      Chest,
      Legs;
   }
}
