package dev.sober.combat;

import dev.sober.combat.mix.SlotAccess;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.Item;
import net.minecraft.screen.slot.Slot;

public final class Inventory {
   private Inventory() {
   }

   public static boolean selectHotbarItem(MinecraftClient client, Item item) {
      return InventoryUtils.selectHotbarItem(item);
   }

   public static Slot focusedSlot(HandledScreen<?> screen) {
      return ((SlotAccess)screen).sober$focusedSlot();
   }
}
