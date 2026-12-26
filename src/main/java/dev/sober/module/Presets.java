package dev.sober.module;

import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public interface Presets {
   int presetCount();

   String presetName(int var1);

   int presetColor(int var1);

   boolean presetActive(int var1);

   void selectPreset(int var1);

   String presetDescription();

   default Identifier presetImage(int var1) {
      return null;
   }

   default ItemStack presetIcon(int var1) {
      return ItemStack.EMPTY;
   }
}
