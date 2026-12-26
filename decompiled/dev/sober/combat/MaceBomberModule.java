package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.StringSetting;
import java.util.Comparator;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class MaceBomberModule extends SoberModule {
   private final EnumSetting priority;
   private final StringSetting targetName;
   private final BoolSetting ignoreFriends;
   private MaceBomberModule.Phase phase = MaceBomberModule.Phase.IDLE;
   private PlayerEntity target;
   private Vec3d lastTargetPosition;
   private Vec3d targetVelocity = Vec3d.ZERO;
   private int ticks;
   private float desiredYaw;
   private float desiredPitch;
   private float smoothing = 0.5F;
   private boolean rotating;

   public MaceBomberModule() {
      super("Mace Bomber", "Track a target in flight and switch for a mace strike");
      this.group("Options");
      this.priority = this.choice("Priority", MaceBomberModule.TargetPriority.Nearest);
      this.targetName = this.text("Target name");
      this.ignoreFriends = this.flag("Ignore friends", true);
      this.excluded = this.text("Skip players");
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.reset();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.reset();
   }

   private void reset() {
      this.phase = MaceBomberModule.Phase.IDLE;
      this.target = null;
      this.lastTargetPosition = null;
      this.targetVelocity = Vec3d.ZERO;
      this.ticks = 0;
      this.rotating = false;
   }

   private void transition(MaceBomberModule.Phase next) {
      this.phase = next;
      this.ticks = 0;
   }

   @Override
   public void tick(Action event) {
      if (mc.player != null && mc.world != null && mc.currentScreen == null) {
         this.ticks++;
         switch (this.phase) {
            case IDLE:
               this.idle();
               break;
            case CIRCLING:
               this.circle();
               break;
            case STRIKING:
               this.strike();
         }
      }
   }

   @Override
   public void frame(Action event) {
      if (mc.player != null && mc.world != null && this.rotating) {
         mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(this.desiredYaw - mc.player.getYaw()) * this.smoothing);
         mc.player.setPitch(mc.player.getPitch() + MathHelper.wrapDegrees(this.desiredPitch - mc.player.getPitch()) * this.smoothing);
      }
   }

   private void idle() {
      this.rotating = false;
      if (!mc.player.isOnGround() && mc.player.isGliding()) {
         this.target = this.findTarget();
         if (this.target != null) {
            this.transition(MaceBomberModule.Phase.CIRCLING);
         }
      }
   }

   private void circle() {
      if (mc.player.isOnGround()) {
         this.reset();
      } else if (!mc.player.isGliding()) {
         this.transition(MaceBomberModule.Phase.STRIKING);
      } else {
         this.target = this.findTarget();
         if (this.target == null) {
            this.transition(MaceBomberModule.Phase.IDLE);
         } else {
            this.trackTarget();
            Vec3d playerPosition = mc.player.getEntityPos();
            Vec3d targetPosition = this.target.getEntityPos();
            Vec3d velocity = mc.player.getVelocity();
            double height = playerPosition.y - targetPosition.y;
            double distance = horizontalDistance(playerPosition, targetPosition);
            double speed = velocity.horizontalLength();
            double fallTicks = Math.sqrt(2.0 * Math.max(height, 1.0) / 0.08);
            Vec3d landing = new Vec3d(playerPosition.x + velocity.x * fallTicks * 0.7, targetPosition.y, playerPosition.z + velocity.z * fallTicks * 0.7);
            Vec3d targetLanding = targetPosition.add(this.targetVelocity.x * fallTicks, 0.0, this.targetVelocity.z * fallTicks);
            double landingDistance = horizontalDistance(landing, targetLanding);
            if (landingDistance < 2.5 && height > 5.0 && height < 14.0) {
               this.swapToChestArmor();
               this.selectMace();
               this.transition(MaceBomberModule.Phase.STRIKING);
            } else {
               float yaw;
               float pitch;
               if (distance > 15.0 || distance > 8.0 && speed < 0.5) {
                  double lead = Math.min(speed > 0.2 ? distance / speed : 40.0, 50.0);
                  Vec3d ahead = targetPosition.add(this.targetVelocity.x * lead, 0.0, this.targetVelocity.z * lead);
                  yaw = (float)Math.toDegrees(Math.atan2(ahead.z - playerPosition.z, ahead.x - playerPosition.x)) - 90.0F;
                  double leadDistance = horizontalDistance(playerPosition, ahead);
                  pitch = leadDistance > 40.0 ? 20.0F : (leadDistance > 25.0 ? 30.0F : (leadDistance > 15.0 ? 40.0F : 50.0F));
               } else {
                  yaw = (float)Math.toDegrees(Math.atan2(targetLanding.z - landing.z, targetLanding.x - landing.x)) - 90.0F;
                  pitch = speed > 1.0 ? 75.0F : (speed > 0.6 ? 65.0F : (speed > 0.3 ? 55.0F : 45.0F));
                  if (landingDistance > 8.0 && speed < 0.4) {
                     pitch = 35.0F;
                  }
               }

               this.smoothing = (float)MathHelper.clamp(0.3 + speed * 0.2, 0.3, 0.6);
               this.desiredYaw = yaw;
               this.desiredPitch = pitch;
               this.rotating = true;
               if (this.ticks > 400) {
                  this.swapToChestArmor();
                  this.transition(MaceBomberModule.Phase.STRIKING);
               }
            }
         }
      }
   }

   private void strike() {
      if (mc.player.isGliding()) {
         this.swapToChestArmor();
      }

      this.target = this.findTarget();
      this.selectMace();
      this.trackTarget();
      if (this.target != null && !this.target.isDead() && !this.target.isRemoved()) {
         Vec3d position = mc.player.getEntityPos();
         Vec3d destination = this.target.getEntityPos();
         double time = Math.min((position.y - destination.y) / Math.max(Math.abs(mc.player.getVelocity().y), 0.5), 20.0);
         this.aim(destination.add(this.targetVelocity.x * time, this.target.getHeight() / 2.0F, this.targetVelocity.z * time));
      }

      KeyBinding.onKeyPressed(Type.MOUSE.createFromCode(0));
      if (mc.player.isOnGround()) {
         this.reset();
      }
   }

   private void aim(Vec3d position) {
      Vec3d delta = position.subtract(mc.player.getEyePos());
      this.desiredYaw = (float)Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0F;
      this.desiredPitch = MathHelper.clamp((float)(-Math.toDegrees(Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z)))), -90.0F, 90.0F);
      this.smoothing = delta.length() < 5.0 ? 0.7F : 0.5F;
      this.rotating = true;
   }

   private void swapToChestArmor() {
      if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA) && mc.interactionManager != null) {
         int armor = -1;

         for (int slot = 0; slot < 9; slot++) {
            if (ItemUtils.isChestArmor(mc.player.getInventory().getStack(slot).getItem())) {
               armor = slot;
               break;
            }
         }

         if (armor != -1) {
            int selected = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(armor);

            try {
               mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            } finally {
               mc.player.getInventory().setSelectedSlot(selected);
            }
         }
      }
   }

   private boolean selectMace() {
      return mc.player.getMainHandStack().isOf(Items.MACE) || InventoryUtils.selectHotbarItem(Items.MACE);
   }

   private void trackTarget() {
      if (this.target != null) {
         Vec3d position = this.target.getEntityPos();
         if (this.lastTargetPosition != null) {
            this.targetVelocity = position.subtract(this.lastTargetPosition);
         }

         this.lastTargetPosition = position;
      }
   }

   private boolean eligible(PlayerEntity candidate) {
      return candidate == mc.player || candidate.isDead() || candidate.isRemoved() ? false : !this.ignoreFriends.get() || !this.skip(candidate);
   }

   private PlayerEntity findTarget() {
      if (this.priority.get() == MaceBomberModule.TargetPriority.Named) {
         String name = this.targetName.get();
         return name != null && !name.isEmpty()
            ? mc.world
               .getPlayers()
               .stream()
               .filter(this::eligible)
               .filter(player -> player.getName().getString().equalsIgnoreCase(name))
               .findFirst()
               .orElse(null)
            : null;
      } else {
         return mc.world.getPlayers().stream().filter(this::eligible).min(Comparator.comparingDouble(mc.player::distanceTo)).orElse(null);
      }
   }

   private static double horizontalDistance(Vec3d from, Vec3d to) {
      double x = from.x - to.x;
      double z = from.z - to.z;
      return Math.sqrt(x * x + z * z);
   }

   public static enum Phase {
      IDLE,
      CIRCLING,
      STRIKING;
   }

   public static enum TargetPriority {
      Nearest,
      Named;
   }
}
