package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.KeySetting;
import java.util.function.Predicate;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public final class ShieldBreakerModule extends SoberModule {
   private final EnumSetting mode;
   private final KeySetting activateKey;
   private final BoolSetting switchBack;
   private final SoberModule.NumberOption switchDelay;
   private int previousSlot = -1;
   private int ticks;
   private boolean restoring;

   public ShieldBreakerModule() {
      super("Shield Breaker", "Switch to an axe against a blocking player");
      this.group("Options");
      this.mode = this.choice("Mode", ShieldBreakerModule.Mode.Automatic);
      this.group("Controls");
      this.activateKey = this.key("Action key", -1);
      this.group("Options");
      this.switchBack = this.flag("Switch back", true);
      this.group("Timing");
      this.switchDelay = this.number("Switch delay", 0.0, 3.0, 0.0, 1.0);
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   private void reset() {
      this.previousSlot = -1;
      this.ticks = 0;
      this.restoring = false;
   }

   @Override
   public void tick(Action event) {
      if (mc.player != null && mc.interactionManager != null) {
         if (this.restoring && this.switchBack.get()) {
            if (this.ticks < this.switchDelay.getIntValue()) {
               this.ticks++;
            } else {
               if (this.previousSlot != -1) {
                  InventoryUtils.selectHotbarSlot(this.previousSlot);
               }

               this.reset();
            }
         } else if (this.mode.get() == ShieldBreakerModule.Mode.Automatic || Combat.pressed(this.activateKey.get())) {
            if (mc.targetedEntity instanceof PlayerEntity player && player.isBlocking() && !this.behindShield(player)) {
               if (this.switchBack.get() && this.previousSlot == -1) {
                  this.previousSlot = mc.player.getInventory().getSelectedSlot();
               }

               if (InventoryUtils.selectItem(new Object[]{(Predicate<Item>)item -> item instanceof AxeItem, 0L})) {
                  mc.interactionManager.attackEntity(mc.player, player);
                  mc.player.swingHand(Hand.MAIN_HAND);
                  if (this.switchBack.get() && this.previousSlot != -1) {
                     this.restoring = true;
                     this.ticks = 0;
                  }
               }
            }
         }
      }
   }

   private boolean behindShield(PlayerEntity player) {
      Vec3d towardUs = mc.player.getEntityPos().subtract(player.getEntityPos()).normalize();
      double yaw = Math.toRadians(player.getYaw());
      double pitch = Math.toRadians(player.getPitch());
      Vec3d facing = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)).normalize();
      return facing.dotProduct(towardUs) < 0.0;
   }

   public static enum Mode {
      Automatic,
      Manual;
   }
}
