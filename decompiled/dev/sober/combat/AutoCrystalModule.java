package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.KeySetting;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class AutoCrystalModule extends SoberModule {
   private final KeySetting activateKey;
   private final BoolSetting stopOnKill;
   private final SoberModule.NumberOption placeDelay;
   private final SoberModule.NumberOption breakDelay;
   private int placeCooldown;
   private int breakCooldown;

   public AutoCrystalModule() {
      super("Auto Crystal", "Place or break crystals under the crosshair");
      this.group("Controls");
      this.activateKey = this.key("Action key", 1);
      this.group("Options");
      this.stopOnKill = this.flag("Stop on kill", false);
      this.group("Timing");
      this.placeDelay = this.number("Place delay", 0.0, 20.0, 0.0, 1.0);
      this.breakDelay = this.number("Break delay", 0.0, 20.0, 0.0, 1.0);
   }

   private void resetCooldowns() {
      this.placeCooldown = 0;
      this.breakCooldown = 0;
   }

   @Override
   public void onEnable() {
      this.resetCooldowns();
      super.onEnable();
   }

   private boolean nearbyPlayerDied() {
      return mc.world
         .getPlayers()
         .parallelStream()
         .filter(player -> player != mc.player)
         .filter(player -> player.squaredDistanceTo(mc.player) <= 36.0)
         .anyMatch(player -> player.isDead());
   }

   private boolean crystalBase(BlockPos position) {
      Block block = mc.world.getBlockState(position).getBlock();
      return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK;
   }

   private boolean placeable(BlockPos base) {
      BlockPos position = base.up();
      if (!mc.world.isAir(position)) {
         return false;
      } else {
         double x = position.getX();
         double y = position.getY();
         double z = position.getZ();
         return mc.world.getOtherEntities(null, new Box(x, y, z, x + 1.0, y + 2.0, z + 1.0)).isEmpty();
      }
   }

   @Override
   public void tick(Action event) {
      if (mc.currentScreen == null && mc.player != null && mc.world != null && mc.interactionManager != null) {
         if (!this.stopOnKill.get() || !this.nearbyPlayerDied()) {
            if (this.placeCooldown > 0) {
               this.placeCooldown--;
            }

            if (this.breakCooldown > 0) {
               this.breakCooldown--;
            }

            if (!mc.player.isUsingItem()) {
               int key = this.activateKey.get();
               if (key != -1 && !Combat.pressed(key)) {
                  this.resetCooldowns();
               } else if (mc.player.getMainHandStack().getItem() == Items.END_CRYSTAL) {
                  if (mc.crosshairTarget instanceof BlockHitResult hit) {
                     this.placeCrystal(hit);
                  } else if (mc.crosshairTarget instanceof EntityHitResult hit) {
                     this.breakCrystal(hit);
                  }
               }
            }
         }
      }
   }

   private void placeCrystal(BlockHitResult hit) {
      if (hit.getType() == Type.BLOCK && this.placeCooldown <= 0) {
         BlockPos base = hit.getBlockPos();
         if (this.crystalBase(base) && this.placeable(base)) {
            if (mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit).isAccepted()) {
               mc.player.swingHand(Hand.MAIN_HAND);
            }

            this.placeCooldown = this.placeDelay.getIntValue();
         }
      }
   }

   private void breakCrystal(EntityHitResult hit) {
      if (this.breakCooldown <= 0) {
         Entity target = hit.getEntity();
         if (target instanceof EndCrystalEntity || target instanceof SlimeEntity) {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
            this.breakCooldown = this.breakDelay.getIntValue();
         }
      }
   }

   @Override
   public void use(Action event) {
      if (mc.player != null && mc.world != null && mc.player.getMainHandStack().getItem() == Items.END_CRYSTAL) {
         if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == Type.BLOCK && this.crystalBase(hit.getBlockPos())) {
            event.cancel();
         }
      }
   }
}
