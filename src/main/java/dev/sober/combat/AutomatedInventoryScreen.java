package dev.sober.combat;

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

   @Override
   public boolean mouseClicked(double x, double y, int b) {
      return clique_AutomatedInventoryScreen(dev.sober.compat.CliqueInput.de(x, y, b), dev.sober.compat.CliqueDuplo.checar(this, b));
   }

   public boolean clique_AutomatedInventoryScreen(dev.sober.compat.CliqueInput var1, boolean var2) {
      return false;
   }
}
