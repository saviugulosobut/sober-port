package dev.sober.modules;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;

public class AutoTool extends Module {
   private final Setting<Boolean> switchBack = this.add(new BoolSetting("Switch Back", "Goes back to your old slot when you stop mining.", true));
   private final Setting<Boolean> antiBreak = this.add(new BoolSetting("Anti Break", "Never uses tools that are about to break.", true));
   private final Setting<Integer> minDurability = this.add(new IntSetting("Min Durability", "Durability a tool needs to still be used.", 10, 1, 100))
      .visible(this.antiBreak::get);
   private final Setting<Boolean> preferSilk = this.add(new BoolSetting("Prefer Silk Touch", "Takes silk touch tools when they mine just as fast.", false));
   private int previousSlot = -1;

   public AutoTool() {
      super("Auto Tool", "Switches to the best tool in your hotbar while mining.", Category.BASE_FINDING);
   }

   @Override
   public void onDisable() {
      this.restore();
   }

   @Override
   public void onGameLeft() {
      this.previousSlot = -1;
   }

   @Override
   public void onTick() {
      if (mc.player != null && mc.world != null && mc.interactionManager != null) {
         boolean var1 = mc.options.attackKey.isPressed()
            && mc.currentScreen == null
            && mc.crosshairTarget != null
            && mc.crosshairTarget.getType() == Type.BLOCK;
         if (var1 && !mc.player.isCreative()) {
            BlockState var2 = mc.world.getBlockState(((BlockHitResult)mc.crosshairTarget).getBlockPos());
            if (!var2.isAir()) {
               int var3 = mc.player.getInventory().selectedSlot;
               int var4 = var3;
               double var5 = this.score(mc.player.getInventory().getStack(var3), var2);

               for (int var7 = 0; var7 < 9; var7++) {
                  double var8 = this.score(mc.player.getInventory().getStack(var7), var2);
                  if (var8 > var5 + 0.001) {
                     var5 = var8;
                     var4 = var7;
                  }
               }

               if (var4 != var3) {
                  if (this.previousSlot == -1) {
                     this.previousSlot = var3;
                  }

                  mc.player.getInventory().selectedSlot = var4;
               }
            }
         } else {
            this.restore();
         }
      }
   }

   private double score(ItemStack var1, BlockState var2) {
      if (this.antiBreak.get() && var1.isDamageable() && var1.getMaxDamage() - var1.getDamage() <= this.minDurability.get()) {
         return -1.0;
      } else {
         double var3 = var1.getMiningSpeedMultiplier(var2);
         if (var3 <= 1.0) {
            return var1.isDamageable() ? 0.5 : 1.0;
         } else {
            if (var1.isSuitableFor(var2)) {
               var3 += 1000.0;
            }

            Registry var5 = mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT);
            int var6 = EnchantmentHelper.getLevel((net.minecraft.registry.entry.RegistryEntry<net.minecraft.enchantment.Enchantment>)(Object)var5.getEntry(Enchantments.EFFICIENCY).orElseThrow(), var1);
            if (var6 > 0) {
               var3 += var6 * var6 + 1;
            }

            if (this.preferSilk.get() && EnchantmentHelper.getLevel((net.minecraft.registry.entry.RegistryEntry<net.minecraft.enchantment.Enchantment>)(Object)var5.getEntry(Enchantments.SILK_TOUCH).orElseThrow(), var1) > 0) {
               var3 += 0.5;
            }

            return var3;
         }
      }
   }

   private void restore() {
      if (this.previousSlot != -1 && this.switchBack.get() && mc.player != null) {
         mc.player.getInventory().selectedSlot = this.previousSlot;
      }

      this.previousSlot = -1;
   }
}
