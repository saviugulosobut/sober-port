package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public final class AutoInvTotemModule extends SoberModule {
   private final EnumSetting mode;
   private final SoberModule.NumberOption delay;
   private final SoberModule.NumberOption totemSlot;
   private final SoberModule.NumberOption stayOpenFor;
   private final BoolSetting hotbar;
   private final BoolSetting autoSwitch;
   private final BoolSetting forceTotem;
   private final BoolSetting autoOpen;
   private int delayTicks = -1;
   private int closeTicks = -1;
   private boolean popPending;

   public AutoInvTotemModule() {
      super("Auto Inventory Totem", "Refill offhand and hotbar from the inventory screen");
      this.group("Options");
      this.mode = this.choice("Mode", AutoInvTotemModule.Mode.ALWAYS);
      this.group("Timing");
      this.delay = this.number("Delay", 0.0, 20.0, 0.0, 1.0);
      this.group("Options");
      this.hotbar = this.flag("Hotbar", true);
      this.totemSlot = this.number("Totem slot", 1.0, 9.0, 1.0, 1.0);
      this.autoSwitch = this.flag("Auto switch", false);
      this.forceTotem = this.flag("Force totem", false);
      this.autoOpen = this.flag("Auto open", false);
      this.stayOpenFor = this.number("Stay open for", 0.0, 20.0, 0.0, 1.0);
   }

   @Override
   public void onEnable() {
      this.delayTicks = this.closeTicks = -1;
      this.popPending = false;
   }

   @Override
   public void onDisable() {
      this.popPending = false;
   }

   @Override
   public void pop(Action event) {
      if (this.mode.get() == AutoInvTotemModule.Mode.ON_POP && mc.player != null) {
         this.popPending = true;
         this.delayTicks = this.delay.getIntValue();
      }
   }

   public boolean needsInventory() {
      if (mc.player != null && !(mc.currentScreen instanceof AutomatedInventoryScreen)) {
         boolean offhandFilled = mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
         boolean hotbarFilled = mc.player.getInventory().getStack(this.totemSlot.getIntValue() - 1).isOf(Items.TOTEM_OF_UNDYING);
         if (!offhandFilled || this.hotbar.get() && !hotbarFilled) {
            for (int slot = 9; slot < 36; slot++) {
               if (mc.player.getInventory().getStack(slot).isOf(Items.TOTEM_OF_UNDYING)) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean isComplete() {
      return mc.player != null
         && mc.currentScreen instanceof AutomatedInventoryScreen
         && mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
         && (!this.hotbar.get() || mc.player.getInventory().getStack(this.totemSlot.getIntValue() - 1).isOf(Items.TOTEM_OF_UNDYING));
   }

   @Override
   public void tick(Action event) {
      if (mc.player != null && mc.interactionManager != null) {
         if (this.mode.get() != AutoInvTotemModule.Mode.ON_POP || this.popPending) {
            if (this.needsInventory() && this.autoOpen.get()) {
               mc.setScreen(new AutomatedInventoryScreen(mc.player));
            }

            if (!(mc.currentScreen instanceof InventoryScreen inventory)) {
               this.delayTicks = this.closeTicks = -1;
            } else {
               if (this.delayTicks == -1) {
                  this.delayTicks = this.delay.getIntValue();
               }

               if (this.closeTicks == -1) {
                  this.closeTicks = this.stayOpenFor.getIntValue();
               }

               if (this.delayTicks > 0) {
                  this.delayTicks--;
               }

               if (this.autoSwitch.get()) {
                  mc.player.getInventory().setSelectedSlot(this.totemSlot.getIntValue() - 1);
               }

               if (this.delayTicks <= 0) {
                  if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                     int slot = this.randomTotemSlot();
                     if (slot != -1) {
                        mc.interactionManager.clickSlot(inventory.getScreenHandler().syncId, slot, 40, SlotActionType.SWAP, mc.player);
                        this.popPending = false;
                        return;
                     }
                  }

                  ItemStack hand = mc.player.getMainHandStack();
                  if (this.hotbar.get() && (hand.isEmpty() || this.forceTotem.get() && !hand.isOf(Items.TOTEM_OF_UNDYING))) {
                     int slot = this.randomTotemSlot();
                     if (slot != -1) {
                        mc.interactionManager
                           .clickSlot(inventory.getScreenHandler().syncId, slot, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP, mc.player);
                        return;
                     }
                  }

                  if (this.isComplete() && this.autoOpen.get()) {
                     if (this.closeTicks != 0) {
                        this.closeTicks--;
                     } else {
                        mc.currentScreen.close();
                        this.closeTicks = this.stayOpenFor.getIntValue();
                     }
                  }
               }
            }
         }
      }
   }

   private int randomTotemSlot() {
      ArrayList<Integer> slots = new ArrayList<>();

      for (int slot = 9; slot < 36; slot++) {
         if (mc.player.getInventory().getStack(slot).isOf(Items.TOTEM_OF_UNDYING)) {
            slots.add(slot);
         }
      }

      return slots.isEmpty() ? -1 : slots.get(new Random().nextInt(slots.size()));
   }

   public static enum Mode {
      ALWAYS("Always"),
      ON_POP("On Pop");

      private final String label;

      private Mode(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
