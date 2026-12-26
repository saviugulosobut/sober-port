package dev.sober.combat;

import net.minecraft.class_11909;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public class AutomatedInventoryScreen extends InventoryScreen {
   public AutomatedInventoryScreen(PlayerEntity var1) {
      super(var1);
   }

   @Override
   protected void onMouseClick(Slot slot, int slotId, int button, SlotActionType actionType) {
   }

   public boolean method_25402(class_11909 var1, boolean var2) {
      return false;
   }
}
