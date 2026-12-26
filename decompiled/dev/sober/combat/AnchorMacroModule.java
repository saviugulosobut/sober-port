package dev.sober.combat;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;

public final class AnchorMacroModule extends SoberModule {
   private final SoberModule.NumberOption switchDelay;
   private final SoberModule.NumberOption chargeDelay;
   private final SoberModule.NumberOption detonateDelay;
   private final SoberModule.NumberOption detonateSlot;
   private int switchTicks;
   private int chargeTicks;
   private int detonateTicks;

   public AnchorMacroModule() {
      super("Anchor Macro", "Charge and use a targeted anchor while holding use");
      this.group("Timing");
      this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
      this.chargeDelay = this.number("Charge delay", 0.0, 20.0, 0.0, 1.0);
      this.detonateDelay = this.number("Detonate delay", 0.0, 20.0, 0.0, 1.0);
      this.group("Options");
      this.detonateSlot = this.number("Detonate slot", 1.0, 9.0, 1.0, 1.0);
   }

   @Override
   public void onEnable() {
      this.switchTicks = this.chargeTicks = this.detonateTicks = 0;
   }

   @Override
   public void tick(Action event) {
      if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.currentScreen == null) {
         Item main = mc.player.getMainHandStack().getItem();
         Item off = mc.player.getOffHandStack().getItem();
         boolean held = Combat.pressed(1);
         if (held
            && !main.getComponents().contains(DataComponentTypes.FOOD)
            && !off.getComponents().contains(DataComponentTypes.FOOD)
            && !(main instanceof ShieldItem)
            && !(off instanceof ShieldItem)) {
            if (mc.crosshairTarget instanceof BlockHitResult hit) {
               BlockState state = mc.world.getBlockState(hit.getBlockPos());
               if (state.isOf(Blocks.RESPAWN_ANCHOR)) {
                  mc.options.useKey.setPressed(false);
                  if (state.get(RespawnAnchorBlock.CHARGES) == 0) {
                     this.charge(hit);
                  } else {
                     this.detonate(hit);
                  }
               }
            }
         }
      }
   }

   private void charge(BlockHitResult hit) {
      if (!mc.player.getMainHandStack().isOf(Items.GLOWSTONE)) {
         if (this.switchTicks < this.switchDelay.getIntValue()) {
            this.switchTicks++;
            return;
         }

         this.switchTicks = 0;
         InventoryUtils.selectHotbarItem(Items.GLOWSTONE);
      }

      if (mc.player.getMainHandStack().isOf(Items.GLOWSTONE)) {
         if (this.chargeTicks < this.chargeDelay.getIntValue()) {
            this.chargeTicks++;
         } else {
            this.chargeTicks = 0;
            this.interact(hit);
         }
      }
   }

   private void detonate(BlockHitResult hit) {
      int slot = this.detonateSlot.getIntValue() - 1;
      if (mc.player.getInventory().getSelectedSlot() != slot) {
         if (this.switchTicks < this.switchDelay.getIntValue()) {
            this.switchTicks++;
            return;
         }

         this.switchTicks = 0;
         mc.player.getInventory().setSelectedSlot(slot);
      }

      if (mc.player.getInventory().getSelectedSlot() == slot) {
         if (this.detonateTicks < this.detonateDelay.getIntValue()) {
            this.detonateTicks++;
         } else {
            this.detonateTicks = 0;
            this.interact(hit);
         }
      }
   }

   private void interact(BlockHitResult hit) {
      if (mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit).isAccepted()) {
         mc.player.swingHand(Hand.MAIN_HAND);
      }
   }
}
