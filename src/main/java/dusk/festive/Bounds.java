package dusk.festive;

import dev.sober.compat.Boneco;
import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;

public final class Bounds {
   public static final int SIZE = 7;
   private static final float HAT = 0.5F;
   private static final float HELMET = 1.0F;
   static int sources;

   private Bounds() {
   }

   public static void bounds(PlayerEntityModel var0, Boneco var1, float[] var2) {
      set(var2, -4.0F, -8.0F, -4.0F, 4.0F, 0.0F, 4.0F);
      var2[6] = 4.0F;
      byte var3 = 0;
      if (var0.hat.visible) {
         union(var2, -4.5F, -8.5F, -4.5F, 4.5F, 0.5F, 4.5F);
         var2[6] = 4.5F;
         var3 |= 4;
      }

      ItemStack head = var1.field_55309;
      if (helmet(head)) {
         union(var2, -5.0F, -9.0F, -5.0F, 5.0F, 1.0F, 5.0F);
         var3 |= 8;
      }

      if (var1.field_55315 != null) {
         union(var2, -4.85F, -9.85F, -4.85F, 4.85F, 0.0F, 4.85F);
         var3 |= 16;
      }

      // outro item na cabeca (bloco, abobora...): caixa padrao
      if (!head.isEmpty() && !(head.getItem() instanceof ArmorItem)
         && !(head.getItem() instanceof BlockItem block && block.getBlock() instanceof AbstractSkullBlock)) {
         union(var2, -5.0F, -9.0F, -5.0F, 5.0F, 1.0F, 5.0F);
         var3 |= 32;
      }

      if (var1.field_62758) {
         union(var2, -9.0F, -14.0F, -1.0F, 9.0F, -5.0F, 1.0F);
         var3 |= 64;
      }

      sources = var3;
   }

   private static boolean helmet(ItemStack var0) {
      return var0.getItem() instanceof ArmorItem armor && armor.getSlotType() == EquipmentSlot.HEAD;
   }

   private static void set(float[] var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      var0[0] = var1;
      var0[1] = var2;
      var0[2] = var3;
      var0[3] = var4;
      var0[4] = var5;
      var0[5] = var6;
   }

   private static void union(float[] var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      var0[0] = Math.min(var0[0], var1);
      var0[1] = Math.min(var0[1], var2);
      var0[2] = Math.min(var0[2], var3);
      var0[3] = Math.max(var0[3], var4);
      var0[4] = Math.max(var0[4], var5);
      var0[5] = Math.max(var0[5], var6);
   }
}
