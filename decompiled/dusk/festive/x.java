package dusk.festive;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class x extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
   private static final Identifier WOOL = Identifier.ofVanilla("textures/block/white_wool.png");
   private static final RenderLayer FELT = RenderLayers.entityCutoutNoCull(WOOL);
   private static final RenderLayer SHINE = RenderLayers.eyes(WOOL);

   public x(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> var1) {
      super(var1);
   }

   public void submit(MatrixStack var1, OrderedRenderCommandQueue var2, int var3, PlayerEntityRenderState var4, float var5, float var6) {
      if (r.wears(var4)) {
         PlayerEntityModel var7 = this.getContextModel();
         b.r var8 = r.update(var4, var7);
         if (var8.vertices != 0) {
            int var9 = LivingEntityRenderer.getOverlay(var4, 0.0F);
            var1.push();
            var7.getRootPart().applyTransform(var1);
            var7.head.applyTransform(var1);
            var2.submitCustom(var1, FELT, (var3x, var4x) -> var8.emit(var3x, var4x, var3, var9));
            if (var8.glows) {
               var2.submitCustom(var1, SHINE, (var2x, var3x) -> var8.emitGlow(var2x, var3x, var3));
            }

            var1.pop();
         }
      }
   }
}
