package dev.sober.combat;

import dev.sober.setting.BoolSetting;
import java.util.function.Predicate;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;

public final class SpearSwapModule extends SoberModule {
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

   // Na 1.21.1 o ViaBackwards mostra a lança como espada chamada "1.21.11 ... Spear"
   private static boolean isSpear(ItemStack stack) {
      return stack.isIn(ItemTags.SWORDS) && stack.getName().getString().contains("Spear");
   }

   // Encantamento que a 1.21.1 não conhece vem escrito na descrição do item
   private static boolean hasLunge(ItemStack stack) {
      LoreComponent lore = stack.get(DataComponentTypes.LORE);
      return lore != null && lore.lines().stream().anyMatch(line -> line.getString().contains("Lunge"));
   }

   @Override
   public void attack(Action event) {
      if (mc.player != null && !isSpear(mc.player.getMainHandStack())) {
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
            this.previousSlot = mc.player.getInventory().selectedSlot;
         }

         boolean selected = this.lunge.get() && this.selectSpear(SpearSwapModule::hasLunge);
         if (!selected && this.sharpness.get()) {
            selected = this.selectSpear(stack -> ItemUtils.hasEnchantment(stack, Enchantments.SHARPNESS));
         }

         if (!selected) {
            this.selectSpear(stack -> true);
         }

         this.restoring = true;
      }
   }

   private boolean selectSpear(Predicate<ItemStack> extra) {
      return InventoryUtils.selectStack(new Object[]{(Predicate<ItemStack>)stack -> isSpear(stack) && extra.test(stack), 0L});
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
