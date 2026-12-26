package dev.sober.combat;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.class_10192;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;

public final class ItemUtils {
   private ItemUtils() {
   }

   private static ItemEnchantmentsComponent enchantments(ItemStack stack) {
      return stack.isOf(Items.ENCHANTED_BOOK) ? (ItemEnchantmentsComponent)stack.method_58694(DataComponentTypes.STORED_ENCHANTMENTS) : stack.getEnchantments();
   }

   public static boolean hasEnchantment(ItemStack stack, RegistryKey<Enchantment> key) {
      if (stack.isEmpty()) {
         return false;
      } else {
         ItemEnchantmentsComponent component = enchantments(stack);
         if (component == null) {
            return false;
         } else {
            for (Entry<RegistryEntry<Enchantment>> entry : component.getEnchantmentEntries()) {
               if (((RegistryEntry)entry.getKey()).matchesKey(key)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public static boolean hasExactEnchantmentLevel(ItemStack stack, RegistryKey<Enchantment> key, int level) {
      if (stack.isEmpty()) {
         return false;
      } else {
         ItemEnchantmentsComponent component = enchantments(stack);
         if (component == null) {
            return false;
         } else {
            for (Entry<RegistryEntry<Enchantment>> entry : component.getEnchantmentEntries()) {
               if (((RegistryEntry)entry.getKey()).matchesKey(key) && entry.getIntValue() == level) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public static void copyEnchantments(ItemStack stack, Object2IntMap<RegistryEntry<Enchantment>> destination) {
      destination.clear();
      if (!stack.isEmpty()) {
         ItemEnchantmentsComponent component = enchantments(stack);
         if (component != null) {
            for (Entry<RegistryEntry<Enchantment>> entry : component.getEnchantmentEntries()) {
               destination.put((RegistryEntry)entry.getKey(), entry.getIntValue());
            }
         }
      }
   }

   public static boolean isChestArmor(Item item) {
      class_10192 component = (class_10192)item.getDefaultStack().method_58694(DataComponentTypes.field_54196);
      return component != null && component.comp_3174() == EquipmentSlot.CHEST && item != Items.ELYTRA;
   }
}
