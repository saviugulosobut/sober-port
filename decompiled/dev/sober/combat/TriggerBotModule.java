package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.ItemSetting;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public final class TriggerBotModule extends SoberModule {
   private final BoolSetting onLeftClick;
   private final BoolSetting checkShield;
   private final BoolSetting onlyCrit;
   private final BoolSetting whileAscending;
   private final BoolSetting allEntities;
   private final BoolSetting samePlayer;
   private final BoolSetting onlyItem;
   private final SoberModule.RangeOption hitDelay;
   private final ItemSetting item;
   private int cooldown;

   public TriggerBotModule() {
      super("Trigger Bot", "Attack a valid target under the crosshair");
      this.group("Options");
      this.onLeftClick = this.flag("On left click", false);
      this.group("Timing");
      this.hitDelay = this.range("Hit delay", 20.0, 1.0, 9.0, 11.0);
      this.group("Options");
      this.checkShield = this.flag("Check shield", false);
      this.onlyCrit = this.flag("Only crit", false);
      this.whileAscending = this.flag("While ascending", false);
      this.allEntities = this.flag("All entities", false);
      this.samePlayer = this.flag("Same player", false);
      this.onlyItem = this.flag("Only item", false);
      this.item = this.item("Item", Items.AIR);
      this.excluded = this.text("Skip players");
   }

   private boolean mousePressed(int button) {
      return GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), button) == 1;
   }

   private static boolean foodOrShield(ItemStack stack) {
      return stack.getItem().getComponents().contains(DataComponentTypes.FOOD) || stack.getItem() instanceof ShieldItem;
   }

   private boolean behindShield(PlayerEntity target) {
      Vec3d towardUs = mc.player.getEntityPos().subtract(target.getEntityPos()).normalize();
      double yaw = Math.toRadians(target.getYaw());
      double pitch = Math.toRadians(target.getPitch());
      Vec3d facing = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)).normalize();
      return facing.dotProduct(towardUs) < 0.0;
   }

   @Override
   public void tick(Action event) {
      if (this.cooldown > 0) {
         this.cooldown--;
      } else if (mc.currentScreen == null && mc.player != null && mc.interactionManager != null) {
         if (!this.onlyItem.get() || mc.player.getMainHandStack().getItem() == this.item.get()) {
            if (!this.onLeftClick.get() || this.mousePressed(0)) {
               if (!foodOrShield(mc.player.getMainHandStack()) && !foodOrShield(mc.player.getOffHandStack()) || !this.mousePressed(1)) {
                  if (!this.whileAscending.get()) {
                     if (!mc.player.isOnGround()
                        && mc.player.getVelocity().y > 0.0
                        && !mc.player.isInFluid()
                        && mc.player.getBlockStateAtPos().getBlock() != Blocks.COBWEB) {
                        return;
                     }

                     if (!mc.player.isOnGround() && mc.player.fallDistance <= 0.0) {
                        return;
                     }
                  }

                  if (mc.crosshairTarget instanceof EntityHitResult hit) {
                     Entity var5 = hit.getEntity();
                     if (mc.player.getAttacking() == null || !this.samePlayer.get() || var5 == mc.player.getAttacking()) {
                        if (var5 instanceof PlayerEntity || var5 instanceof ZombieEntity || this.allEntities.get()) {
                           if (!(var5 instanceof PlayerEntity player && this.skip(player))) {
                              if (!(var5 instanceof PlayerEntity playerx && this.checkShield.get() && playerx.isBlocking() && !this.behindShield(playerx))) {
                                 if (!this.onlyCrit.get() || !(mc.player.fallDistance <= 0.0)) {
                                    mc.interactionManager.attackEntity(mc.player, var5);
                                    mc.player.swingHand(Hand.MAIN_HAND);
                                    this.cooldown = this.hitDelay.sampleInt();
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void attack(Action event) {
      if (!this.mousePressed(0)) {
         event.cancel();
      }
   }
}
