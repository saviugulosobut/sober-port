package dusk.festive;

import dusk.Wardrobe;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.EntityPose;
import org.jspecify.annotations.Nullable;

public final class r {
   private static final w RIG = new w();
   private static final b.r MESH = new b.r();
   private static final float[] HEAD = new float[7];
   private static boolean built;
   @Nullable
   private static i devDesign;

   private r() {
   }

   public static Wardrobe.Hat module() {
      return Wardrobe.CHRISTMAS_HAT;
   }

   public static boolean wears(PlayerEntityRenderState var0) {
      ClientPlayerEntity var1 = MinecraftClient.getInstance().player;
      return module().wearing() && var1 != null && var0.id == var1.getId() && !var0.invisible && !var0.spectator && !var0.isInPose(EntityPose.SLEEPING) && true;
   }

   static b.r update(PlayerEntityRenderState var0, PlayerEntityModel var1) {
      Wardrobe.Hat var2 = module();
      i var3 = devDesign != null ? devDesign : var2.selected();
      boolean var4 = RIG.update(var0, var2.floppy.enabled(), var3);
      if (!var4 && built) {
         return MESH;
      } else {
         built = true;
         Bounds.bounds(var1, var0, HEAD);
         MESH.clear();
         b.build(MESH, var3, HEAD, RIG, var2.colour.get());
         return MESH;
      }
   }

   public static void raise(PlayerEntityRenderState var0, float[] var1) {
      if (wears(var0)) {
         i var2 = devDesign != null ? devDesign : module().selected();
         float var3 = (var1[3] - var1[0]) / 2.0F;
         float var4 = (var1[5] - var1[2]) / 2.0F;
         float var5 = Math.max(0.8F, Math.min(1.45F, Math.min(var3, var4) / 4.5F));

         float var6 = switch (var2) {
            case SANTA, FROST -> 7.5F;
            case ELF -> 9.5F;
            case REINDEER -> 8.0F;
            case BEANIE -> 6.0F;
         };
         var1[1] -= var6 * var5;
      }
   }

   public static void preview(boolean var0) {
      if (var0) {
         RIG.kick(0.0F, -2.5F, 5.5F);
      } else {
         RIG.kick(7.5F, 1.2F, 0.0F);
      }
   }
}
