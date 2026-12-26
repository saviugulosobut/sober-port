package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import java.util.function.Predicate;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.ItemTags;

public final class SpearSwapModule extends SoberModule {
   private static final Item[] SPEARS = new Item[]{
      Items.NETHERITE_SPEAR, Items.DIAMOND_SPEAR, Items.IRON_SPEAR, Items.GOLDEN_SPEAR, Items.COPPER_SPEAR, Items.STONE_SPEAR, Items.WOODEN_SPEAR
   };
   private final BoolSetting lunge;
   private final BoolSetting sharpness;
   private final BoolSetting onlySword;
   private final BoolSetting onlyAxe;
   private final BoolSetting switchBack;
   private final SoberModule.NumberOption switchDelay;
   private boolean restoring;
   private int previousSlot = -1;
   private int restoreTicks;

   public SpearSwapModule() {
      super("Spear Swap", "Switch to a spear for an attack");
      this.group("Options");
      this.lunge = this.flag("Lunge", true);
      this.sharpness = this.flag("Sharpness", false);
      this.onlySword = this.flag("Only sword", false);
      this.onlyAxe = this.flag("Only axe", false);
      this.switchBack = this.flag("Switch back", true);
      this.group("Timing");
      this.switchDelay = this.number("Switch delay", 0.0, 20.0, 1.0, 1.0);
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   private void reset() {
      this.previousSlot = -1;
      this.restoreTicks = 0;
      this.restoring = false;
   }

   private boolean holdingSpear() {
      for (Item item : SPEARS) {
         if (mc.player.getMainHandStack().isOf(item)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void attack(Action event) {
      if (mc.player != null && !this.holdingSpear()) {
         ItemStack hand = mc.player.getMainHandStack();
         boolean sword = hand.isIn(ItemTags.SWORDS);
         boolean axe = hand.isIn(ItemTags.AXES);
         if (this.onlySword.get() && this.onlyAxe.get()) {
            if (!sword && !axe) {
               return;
            }
         } else if (this.onlySword.get() && !sword || this.onlyAxe.get() && !axe) {
            return;
         }

         if (this.previousSlot == -1) {
            this.previousSlot = mc.player.getInventory().getSelectedSlot();
         }

         boolean selected = this.lunge.get() && this.selectEnchanted(Enchantments.LUNGE);
         if (!selected && this.sharpness.get()) {
            selected = this.selectEnchanted(Enchantments.SHARPNESS);
         }

         if (!selected) {
            for (Item item : SPEARS) {
               if (InventoryUtils.selectHotbarItem(item)) {
                  break;
               }
            }
         }

         this.restoring = true;
      }
   }

   private boolean selectEnchanted(RegistryKey<Enchantment> enchantment) {
      return InventoryUtils.selectStack(new Object[]{(Predicate<ItemStack>)stack -> {
         boolean spear = false;

         for (Item item : SPEARS) {
            if (stack.isOf(item)) {
               spear = true;
               break;
            }
         }

         return spear && ItemUtils.hasEnchantment(stack, enchantment);
      }, 0L});
   }

   @Override
   public void tick(Action event) {
      if (mc.currentScreen == null && mc.player != null && this.restoring) {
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
