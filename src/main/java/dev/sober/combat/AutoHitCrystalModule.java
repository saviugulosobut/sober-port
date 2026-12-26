package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.KeySetting;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class AutoHitCrystalModule extends SoberModule {
   private final KeySetting activateKey;
   private final BoolSetting checkPlace;
   private final BoolSetting workWithTotem;
   private final BoolSetting workWithCrystal;
   private final BoolSetting swordSwap;
   private final SoberModule.NumberOption switchDelay;
   private final SoberModule.NumberOption placeDelay;
   private int placeCooldown;
   private int switchCooldown;
   private boolean active;
   private boolean baseReady;
   private boolean selectedCrystal;

   public AutoHitCrystalModule() {
      super("Auto Hit Crystal", "Switch from a weapon to obsidian and crystals");
      this.group("Controls");
      this.activateKey = this.key("Action key", 1);
      this.group("Options");
      this.checkPlace = this.flag("Check place", false);
      this.group("Timing");
      this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
      this.placeDelay = this.number("Place delay", 0.0, 20.0, 0.0, 1.0);
      this.group("Options");
      this.workWithTotem = this.flag("Work with totem", false);
      this.workWithCrystal = this.flag("Work with crystal", false);
      this.swordSwap = this.flag("Sword swap", true);
   }

   private boolean clearAbove(BlockPos base) {
      BlockPos above = base.up();
      if (!mc.world.isAir(above)) {
         return false;
      } else {
         List<Entity> occupants = mc.world
            .getOtherEntities(null, new Box(above.getX(), above.getY(), above.getZ(), above.getX() + 1, above.getY() + 1, above.getZ() + 1));
         occupants.removeIf(entity -> entity instanceof ItemEntity);
         return occupants.isEmpty();
      }
   }

   private void reset() {
      this.placeCooldown = this.placeDelay.getIntValue();
      this.switchCooldown = this.switchDelay.getIntValue();
      this.active = false;
      this.baseReady = false;
      this.selectedCrystal = false;
   }

   @Override
   public void tick(Action event) {
      if (mc.currentScreen == null && mc.player != null && mc.world != null && mc.interactionManager != null) {
         if (!Combat.pressed(this.activateKey.get())) {
            this.reset();
         } else if (!(
            mc.crosshairTarget instanceof BlockHitResult hit
               && hit.getType() == Type.BLOCK
               && !this.active
               && !this.clearAbove(hit.getBlockPos())
               && this.checkPlace.get()
         )) {
            ItemStack main = mc.player.getMainHandStack();
            if (main.isIn(ItemTags.SWORDS)
               || this.workWithTotem.get() && main.isOf(Items.TOTEM_OF_UNDYING)
               || this.workWithCrystal.get() && main.isOf(Items.END_CRYSTAL)
               || this.active) {
               if (mc.crosshairTarget instanceof BlockHitResult hitx && !this.active && this.swordSwap.get() && hitx.getType() == Type.BLOCK) {
                  Block block = mc.world.getBlockState(hitx.getBlockPos()).getBlock();
                  this.baseReady = block == Blocks.OBSIDIAN || block == Blocks.BEDROCK;
               }

               this.active = true;
               if (!this.baseReady && mc.crosshairTarget instanceof BlockHitResult hitx) {
                  if (hitx.getType() == Type.MISS) {
                     return;
                  }

                  BlockState state = mc.world.getBlockState(hitx.getBlockPos());
                  if (state.getBlock() == Blocks.OBSIDIAN) {
                     this.baseReady = true;
                  } else {
                     if (state.getBlock() == Blocks.RESPAWN_ANCHOR && state.get(RespawnAnchorBlock.CHARGES) != 0) {
                        return;
                     }

                     if (!mc.player.isHolding(Items.OBSIDIAN)) {
                        if (this.switchCooldown > 0) {
                           this.switchCooldown--;
                           return;
                        }

                        this.switchCooldown = this.switchDelay.getIntValue();
                        Inventory.selectHotbarItem(mc, Items.OBSIDIAN);
                        return;
                     }

                     if (this.placeCooldown > 0) {
                        this.placeCooldown--;
                        return;
                     }

                     if (mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitx).isAccepted()) {
                        mc.player.swingHand(Hand.MAIN_HAND);
                     }

                     this.placeCooldown = this.placeDelay.getIntValue();
                     this.baseReady = true;
                  }
               }

               if (this.baseReady) {
                  if (!mc.player.isHolding(Items.END_CRYSTAL) && !this.selectedCrystal) {
                     if (this.switchCooldown > 0) {
                        this.switchCooldown--;
                     } else {
                        this.selectedCrystal = Inventory.selectHotbarItem(mc, Items.END_CRYSTAL);
                        this.switchCooldown = this.switchDelay.getIntValue();
                     }
                  } else {
                     if (mc.player.isHolding(Items.END_CRYSTAL)) {
                        AutoCrystalModule crystal = Combat.find(AutoCrystalModule.class);
                        if (crystal != null && !crystal.isActive()) {
                           crystal.tick(null);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void use(Action event) {
      if (this.active && mc.player != null) {
         ItemStack main = mc.player.getMainHandStack();
         if ((main.isOf(Items.END_CRYSTAL) || main.isOf(Items.OBSIDIAN)) && !Combat.pressed(this.activateKey.get())) {
            event.cancel();
         }
      }
   }

   @Override
   public void attack(Action event) {
      if (this.active && mc.player != null && mc.player.getMainHandStack().isOf(Items.END_CRYSTAL) && !Combat.pressed(this.activateKey.get())) {
         event.cancel();
      }
   }
}
