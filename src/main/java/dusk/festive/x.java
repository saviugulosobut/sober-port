package dusk.festive;

import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class x extends FeatureRenderer<class_10055, PlayerEntityModel> {
   private static final Identifier WOOL = Identifier.ofVanilla("textures/block/white_wool.png");
   private static final RenderLayer FELT = class_12249.method_75994(WOOL);
   private static final RenderLayer SHINE = class_12249.method_76014(WOOL);

   public x(FeatureRendererContext<class_10055, PlayerEntityModel> var1) {
      super(var1);
   }

   public void submit(MatrixStack var1, class_11659 var2, int var3, class_10055 var4, float var5, float var6) {
      if (r.wears(var4)) {
         PlayerEntityModel var7 = this.getContextModel();
         b.r var8 = r.update(var4, var7);
         if (var8.vertices != 0) {
            int var9 = LivingEntityRenderer.method_23622(var4, 0.0F);
            var1.push();
            var7.method_63512().rotate(var1);
            var7.head.rotate(var1);
            var2.method_73483(var1, FELT, (var3x, var4x) -> var8.emit(var3x, var4x, var3, var9));
            if (var8.glows) {
               var2.method_73483(var1, SHINE, (var2x, var3x) -> var8.emitGlow(var2x, var3x, var3));
            }

            var1.pop();
         }
      }
   }
}
