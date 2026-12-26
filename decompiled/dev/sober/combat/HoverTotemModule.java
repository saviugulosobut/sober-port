package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public final class HoverTotemModule extends SoberModule {
   private final SoberModule.NumberOption tickDelay;
   private final BoolSetting hotbarTotem;
   private final SoberModule.NumberOption hotbarSlot;
   private final BoolSetting autoSwitch;
   private int remainingTicks;

   public HoverTotemModule() {
      super("Hover Totem", "Equip a hovered inventory totem");
      this.group("Timing");
      this.tickDelay = this.number("Tick delay", 0.0, 20.0, 0.0, 1.0);
      this.group("Options");
      this.hotbarTotem = this.flag("Hotbar totem", true);
      this.hotbarSlot = this.number("Hotbar slot", 1.0, 9.0, 1.0, 1.0);
      this.autoSwitch = this.flag("Auto switch", false);
   }

   @Override
   public void onEnable() {
      this.resetDelay();
   }

   private void resetDelay() {
      this.remainingTicks = this.tickDelay.getIntValue();
   }

   @Override
   public void tick(Action event) {
      if (mc.player != null && mc.interactionManager != null) {
         if (!(mc.currentScreen instanceof InventoryScreen inventory)) {
            this.resetDelay();
         } else {
            Slot hovered = Inventory.focusedSlot(inventory);
            if (hovered != null && hovered.getIndex() <= 35) {
               int destination = this.hotbarSlot.getIntValue() - 1;
               if (this.autoSwitch.get()) {
                  mc.player.getInventory().setSelectedSlot(destination);
               }

               if (hovered.getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                  if (this.remainingTicks > 0) {
                     this.remainingTicks--;
                  } else {
                     int button;
                     if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                        button = 40;
                     } else {
                        if (!this.hotbarTotem.get() || mc.player.getInventory().getStack(destination).isOf(Items.TOTEM_OF_UNDYING)) {
                           return;
                        }

                        button = destination;
                     }

                     mc.interactionManager.clickSlot(inventory.getScreenHandler().syncId, hovered.getIndex(), button, SlotActionType.SWAP, mc.player);
                     this.resetDelay();
                  }
               }
            }
         }
      }
   }
}
