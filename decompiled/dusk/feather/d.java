package dusk.feather;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

public final class d extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
   private static final RenderLayer SURFACE = RenderLayers.entityCutoutNoCull(w.ALBEDO);
   private static final RenderLayer LIGHT = RenderLayers.eyes(w.GLOW);

   public d(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> var1) {
      super(var1);
   }

   public void submit(MatrixStack var1, OrderedRenderCommandQueue var2, int var3, PlayerEntityRenderState var4, float var5, float var6) {
      if (e.wears(var4) && w.ready()) {
         l var7 = e.update(var4, var3);
         if (var7.quads() != 0) {
            int var8 = LivingEntityRenderer.getOverlay(var4, 0.0F);
            var1.push();
            PlayerEntityModel var9 = this.getContextModel();
            var9.getRootPart().applyTransform(var1);
            var9.body.applyTransform(var1);
            e.drawn(var4, var1.peek().getPositionMatrix(), var7);
            var2.submitCustom(var1, SURFACE, (var3x, var4x) -> e.emitSurface(var7, var3x, var4x, var3, var8));
            if (e.glows(var7)) {
               var2.submitCustom(var1, LIGHT, (var1x, var2x) -> e.emitGlow(var7, var1x, var2x));
            }

            var1.pop();
         }
      }
   }
}
