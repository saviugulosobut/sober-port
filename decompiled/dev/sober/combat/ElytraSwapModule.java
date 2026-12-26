package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.KeySetting;
import java.util.function.Predicate;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public final class ElytraSwapModule extends SoberModule {
   private final KeySetting activateKey;
   private final SoberModule.NumberOption delay;
   private final SoberModule.NumberOption switchDelay;
   private final SoberModule.NumberOption elytraSlot;
   private final BoolSetting switchBack;
   private final BoolSetting moveToSlot;
   private boolean active;
   private boolean used;
   private boolean selected;
   private int ticks;
   private int restoreTicks;
   private int activationCooldown;
   private int previousSlot = -1;

   public ElytraSwapModule() {
      super("Elytra Swap (Combat)", "Switch between wings and chest armor");
      this.group("Controls");
      this.activateKey = this.key("Action key", 71);
      this.group("Timing");
      this.delay = this.number("Delay", 0.0, 20.0, 0.0, 1.0);
      this.group("Options");
      this.switchBack = this.flag("Switch back", true);
      this.group("Timing");
      this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
      this.group("Options");
      this.moveToSlot = this.flag("Move to slot", true);
      this.elytraSlot = this.number("Elytra slot", 1.0, 9.0, 9.0, 1.0);
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   private void reset() {
      this.previousSlot = -1;
      this.restoreTicks = this.ticks = 0;
      this.active = this.used = this.selected = false;
   }

   @Override
   public void tick(Action event) {
      if (mc.currentScreen == null && mc.player != null && mc.interactionManager != null) {
         if (this.activationCooldown > 0) {
            this.activationCooldown--;
         } else if (Combat.pressed(this.activateKey.get())) {
            this.active = true;
            this.activationCooldown = 4;
         }

         if (this.active) {
            if (this.previousSlot == -1) {
               this.previousSlot = mc.player.getInventory().getSelectedSlot();
            }

            if (this.ticks < this.delay.getIntValue()) {
               this.ticks++;
            } else {
               Predicate<Item> wanted = mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                  ? ElytraSwapModule::chestArmor
                  : item -> item == Items.ELYTRA;
               if (!this.selected) {
                  if (!InventoryUtils.selectItem(new Object[]{wanted, 0L})) {
                     if (!this.moveToSlot.get()) {
                        this.reset();
                        return;
                     }

                     int inventorySlot = -1;

                     for (int slot = 9; slot < 35; slot++) {
                        if (wanted.test(mc.player.getInventory().getStack(slot).getItem())) {
                           inventorySlot = slot;
                           break;
                        }
                     }

                     if (inventorySlot == -1) {
                        this.reset();
                        return;
                     }

                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, inventorySlot, this.elytraSlot.getIntValue() - 1, SlotActionType.SWAP, mc.player);
                     this.ticks = 0;
                     return;
                  }

                  this.selected = true;
               }

               if (!this.used) {
                  mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                  mc.player.swingHand(Hand.MAIN_HAND);
                  this.used = true;
               }

               if (this.switchBack.get()) {
                  if (this.restoreTicks < this.switchDelay.getIntValue()) {
                     this.restoreTicks++;
                     return;
                  }

                  InventoryUtils.selectHotbarSlot(this.previousSlot);
               }

               this.reset();
            }
         }
      }
   }

   private static boolean chestArmor(Item item) {
      return ItemUtils.isChestArmor(item);
   }
}
