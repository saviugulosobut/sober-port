package dev.sober.combat;

import dev.sober.combat.mix.Sync;
import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

final class InventoryUtils {
   static void selectHotbarSlot(int i) {
      MinecraftClient c = MinecraftClient.getInstance();
      if (i >= 0 && i < 9 && c.player != null) {
         c.player.getInventory().setSelectedSlot(i);
         ((Sync)c.interactionManager).sober$sync();
      }
   }

   static boolean selectHotbarItem(Item item) {
      return choose(s -> s.isOf(item));
   }

   static boolean selectItem(Object[] args) {
      return choose(s -> ((Predicate)args[0]).test(s.getItem()));
   }

   static boolean selectStack(Object[] args) {
      return choose((Predicate<ItemStack>)args[0]);
   }

   static boolean choose(Predicate<ItemStack> filter) {
      PlayerInventory inv = MinecraftClient.getInstance().player.getInventory();

      for (int i = 0; i < 9; i++) {
         if (filter.test(inv.getStack(i))) {
            selectHotbarSlot(i);
            return true;
         }
      }

      return false;
   }
}
