package dusk.festive;

import net.minecraft.class_10055;
import net.minecraft.class_10192;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;

public final class Bounds {
   public static final int SIZE = 7;
   private static final float HAT = 0.5F;
   private static final float HELMET = 1.0F;
   static int sources;

   private Bounds() {
   }

   public static void bounds(PlayerEntityModel var0, class_10055 var1, float[] var2) {
      set(var2, -4.0F, -8.0F, -4.0F, 4.0F, 0.0F, 4.0F);
      var2[6] = 4.0F;
      byte var3 = 0;
      Object var4 = null;
      if (var4 != null) {
         Object var5 = null;
         if (var5 != null) {
            set(
               var2,
               (float)((Object[])var5)[0],
               (float)((Object[])var5)[1],
               (float)((Object[])var5)[2],
               (float)((Object[])var5)[3],
               (float)((Object[])var5)[4],
               (float)((Object[])var5)[5]
            );
            var2[6] = (float)((Object[])var5)[7];
            var3 |= 1;
         }
      }

      if (var0.hat.visible) {
         Object var7 = null;
         if (var7 != null) {
            Object var6 = null;
            if (var6 != null) {
               union(
                  var2,
                  (float)((Object[])var6)[0],
                  (float)((Object[])var6)[1],
                  (float)((Object[])var6)[2],
                  (float)((Object[])var6)[3],
                  (float)((Object[])var6)[4],
                  (float)((Object[])var6)[5]
               );
               var2[6] = Math.max(var2[6], (float)((Object[])var6)[7]);
               var3 |= 2;
            }
         } else if (var4 == null) {
            union(var2, -4.5F, -8.5F, -4.5F, 4.5F, 0.5F, 4.5F);
            var2[6] = 4.5F;
            var3 |= 4;
         }
      }

      if (helmet(var1.field_55309)) {
         union(var2, -5.0F, -9.0F, -5.0F, 5.0F, 1.0F, 5.0F);
         var3 |= 8;
      }

      if (var1.field_55315 != null) {
         union(var2, -4.85F, -9.85F, -4.85F, 4.85F, 0.0F, 4.85F);
         var3 |= 16;
      }

      if (!var1.field_53467.method_65606()) {
         item(var1.field_53467.method_72173(), var2);
         var3 |= 32;
      }

      if (var1.field_62758) {
         union(var2, -9.0F, -14.0F, -1.0F, 9.0F, -5.0F, 1.0F);
         var3 |= 64;
      }

      sources = var3;
   }

   private static boolean helmet(ItemStack var0) {
      if (var0.isEmpty()) {
         return false;
      } else {
         class_10192 var1 = (class_10192)var0.method_58694(DataComponentTypes.field_54196);
         return var1 != null && var1.comp_3174() == EquipmentSlot.HEAD && var1.comp_3176().isPresent();
      }
   }

   private static void item(Box var0, float[] var1) {
      if (var0 != null && (!(var0.getLengthX() <= 0.0) || !(var0.getLengthY() <= 0.0))) {
         float var2 = 10.0F;
         float var3 = (float)(-var0.maxX) * var2;
         float var4 = (float)(-var0.minX) * var2;
         float var5 = -4.0F - (float)var0.maxY * var2;
         float var6 = -4.0F - (float)var0.minY * var2;
         float var7 = (float)var0.minZ * var2;
         float var8 = (float)var0.maxZ * var2;
         union(var1, var3, var5, var7, var4, var6, var8);
      } else {
         union(var1, -5.0F, -9.0F, -5.0F, 5.0F, 1.0F, 5.0F);
      }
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
