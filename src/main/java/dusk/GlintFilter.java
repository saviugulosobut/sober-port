package dusk;

import dev.sober.setting.BoolSetting;
import java.util.Properties;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.item.ItemStack;

public final class GlintFilter {
   static boolean only;

   static void load(Properties var0) {
      only = Boolean.parseBoolean(var0.getProperty("glint.enchantedOnly", "false"));
   }

   static void save(Properties var0) {
      var0.setProperty("glint.enchantedOnly", Boolean.toString(only));
   }

   static BoolSetting option() {
      BoolSetting var0 = new BoolSetting("Enchanted Only", "On for enchanted items and books. Off for all items unless another filter applies.", only);
      var0.onChanged(var0x -> {
         only = var0x;
         Dusk.save();
      });
      return var0;
   }

   public static boolean allow(boolean var0, ItemStack var1) {
      return var0
         && (
            !only
               || var1.hasEnchantments()
               || !((ItemEnchantmentsComponent)var1.getOrDefault(DataComponentTypes.STORED_ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT)).isEmpty()
         );
   }
}
