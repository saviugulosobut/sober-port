package dev.sober.combat;

import dev.sober.setting.EnumSetting;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public final class AutoTotemModule extends SoberModule {
   private final EnumSetting mode;
   private final SoberModule.NumberOption delay;
   private int countdown;
   private boolean popPending;

   public AutoTotemModule() {
      super("Auto Totem", "Move an inventory totem to the offhand");
      this.group("Options");
      this.mode = this.choice("Mode", TotemMode.ALWAYS);
      this.group("Timing");
      this.delay = this.number("Delay", 0.0, 5.0, 1.0, 1.0);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.popPending = false;
      this.countdown = 0;
   }

   @Override
   public void pop(Action event) {
      if (this.mode.get() == TotemMode.ON_POP && mc.player != null) {
         this.popPending = true;
         this.countdown = this.delay.getIntValue();
      }
   }

   @Override
   public void tick(Action event) {
      if (mc.player != null && mc.interactionManager != null) {
         if (mc.currentScreen == null && mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
            if (this.mode.get() != TotemMode.ON_POP) {
               if (mc.player.getInventory().getStack(40).isOf(Items.TOTEM_OF_UNDYING)) {
                  this.countdown = this.delay.getIntValue();
               } else if (this.countdown > 0) {
                  this.countdown--;
               } else {
                  if (this.equipTotem()) {
                     this.countdown = this.delay.getIntValue();
                  }
               }
            } else if (this.popPending) {
               if (this.countdown > 0) {
                  this.countdown--;
               } else {
                  this.popPending = false;
                  this.equipTotem();
               }
            }
         }
      }
   }

   private boolean equipTotem() {
      int slot = this.findInventoryItem(Items.TOTEM_OF_UNDYING);
      if (slot == -1) {
         return false;
      } else {
         mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, slot < 9 ? slot + 36 : slot, 40, SlotActionType.SWAP, mc.player);
         mc.player.closeHandledScreen();
         return true;
      }
   }

   public int findInventoryItem(Item item) {
      if (mc.player == null) {
         return -1;
      } else {
         for (int slot = 0; slot < 36; slot++) {
            if (mc.player.getInventory().getStack(slot).isOf(item)) {
               return slot;
            }
         }

         return -1;
      }
   }
}
