package dusk.feather;

import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

public final class d extends FeatureRenderer<class_10055, PlayerEntityModel> {
   private static final RenderLayer SURFACE = class_12249.method_75994(w.ALBEDO);
   private static final RenderLayer LIGHT = class_12249.method_76014(w.GLOW);

   public d(FeatureRendererContext<class_10055, PlayerEntityModel> var1) {
      super(var1);
   }

   public void submit(MatrixStack var1, class_11659 var2, int var3, class_10055 var4, float var5, float var6) {
      if (e.wears(var4) && w.ready()) {
         l var7 = e.update(var4, var3);
         if (var7.quads() != 0) {
            int var8 = LivingEntityRenderer.method_23622(var4, 0.0F);
            var1.push();
            PlayerEntityModel var9 = this.getContextModel();
            var9.method_63512().rotate(var1);
            var9.body.rotate(var1);
            e.drawn(var4, var1.peek().getPositionMatrix(), var7);
            var2.method_73483(var1, SURFACE, (var3x, var4x) -> e.emitSurface(var7, var3x, var4x, var3, var8));
            if (e.glows(var7)) {
               var2.method_73483(var1, LIGHT, (var1x, var2x) -> e.emitGlow(var7, var1x, var2x));
            }

            var1.pop();
         }
      }
   }
}
