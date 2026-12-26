package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import java.util.function.Predicate;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;

public final class MaceSwapModule extends SoberModule {
   private final BoolSetting windBurst;
   private final BoolSetting breach;
   private final BoolSetting onlySword;
   private final BoolSetting onlyAxe;
   private final BoolSetting switchBack;
   private final SoberModule.NumberOption switchDelay;
   private boolean restoring;
   private int previousSlot = -1;
   private int restoreTicks;

   public MaceSwapModule() {
      super("Mace Swap", "Equip a mace during a falling attack");
      this.group("Options");
      this.windBurst = this.flag("Wind burst", true);
      this.breach = this.flag("Breach", true);
      this.onlySword = this.flag("Only sword", false);
      this.onlyAxe = this.flag("Only axe", false);
      this.switchBack = this.flag("Switch back", true);
      this.group("Timing");
      this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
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

   @Override
   public void attack(Action event) {
      if (mc.player != null) {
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

         if (this.windBurst.get() == this.breach.get()) {
            InventoryUtils.selectHotbarItem(Items.MACE);
         } else if (this.windBurst.get()) {
            InventoryUtils.selectStack(new Object[]{(Predicate<ItemStack>)stack -> ItemUtils.hasEnchantment(stack, Enchantments.WIND_BURST), 0L});
         } else {
            InventoryUtils.selectStack(new Object[]{(Predicate<ItemStack>)stack -> ItemUtils.hasEnchantment(stack, Enchantments.BREACH), 0L});
         }

         this.restoring = true;
      }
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
