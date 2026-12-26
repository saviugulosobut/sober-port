package dev.sober.combat;

import dev.sober.setting.KeySetting;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;

public final class DoubleAnchorModule extends SoberModule {
   private final KeySetting activateKey;
   private final SoberModule.NumberOption switchDelay;
   private final SoberModule.NumberOption totemSlot;
   private int delayTicks;
   private int stage;
   private boolean active;

   public DoubleAnchorModule() {
      super("Double Anchor", "Run a two-anchor placement sequence");
      this.group("Controls");
      this.activateKey = this.key("Action key", 71);
      this.group("Timing");
      this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
      this.group("Options");
      this.totemSlot = this.number("Totem slot", 1.0, 9.0, 1.0, 1.0);
   }

   @Override
   public void tick(Action event) {
      if (mc.currentScreen == null && mc.player != null && mc.world != null && mc.interactionManager != null && this.hasMaterials()) {
         if (!this.active) {
            if (this.activateKey.get() == -1 || !Combat.pressed(this.activateKey.get())) {
               this.delayTicks = 0;
               return;
            }

            this.active = true;
         }

         if (!(mc.crosshairTarget instanceof BlockHitResult hit && !mc.world.getBlockState(hit.getBlockPos()).isOf(Blocks.AIR))) {
            this.active = false;
            this.delayTicks = 0;
         } else if (this.delayTicks < this.switchDelay.getIntValue()) {
            this.delayTicks++;
         } else {
            switch (this.stage) {
               case 0:
               case 4:
                  InventoryUtils.selectHotbarItem(Items.RESPAWN_ANCHOR);
                  break;
               case 1:
               case 3:
               case 7:
               case 9:
                  this.interact(hit);
                  break;
               case 2:
               case 6:
                  InventoryUtils.selectHotbarItem(Items.GLOWSTONE);
                  break;
               case 5:
                  this.interact(hit);
                  this.interact(hit);
                  break;
               case 8:
                  InventoryUtils.selectHotbarSlot(this.totemSlot.getIntValue() - 1);
                  break;
               case 10:
                  this.active = false;
                  this.stage = 0;
                  this.delayTicks = 0;
                  return;
            }

            this.stage++;
         }
      }
   }

   private boolean hasMaterials() {
      boolean anchor = false;
      boolean glowstone = false;

      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         anchor |= stack.isOf(Items.RESPAWN_ANCHOR);
         glowstone |= stack.isOf(Items.GLOWSTONE);
      }

      return anchor && glowstone;
   }

   private void interact(BlockHitResult hit) {
      ActionResult result = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
      if (result.isAccepted()) {
         mc.player.swingHand(Hand.MAIN_HAND);
      }
   }
}
