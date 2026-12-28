package dusk.feather;

import dev.sober.compat.Boneco;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

public final class d extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
   private static final RenderLayer SURFACE = RenderLayer.getEntityCutoutNoCull(w.ALBEDO);
   private static final RenderLayer LIGHT = RenderLayer.getEntityTranslucentEmissive(w.GLOW);

   public d(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> var1) {
      super(var1);
   }

   @Override
   public void render(
      MatrixStack stack, VertexConsumerProvider buffers, int light, AbstractClientPlayerEntity player,
      float limbAngle, float limbDistance, float delta, float progress, float headYaw, float headPitch
   ) {
      Boneco state = Boneco.de(player, delta, light);
      if (e.wears(state) && w.ready()) {
         l mesh = e.update(state, light);
         if (mesh.quads() != 0) {
            int overlay = LivingEntityRenderer.getOverlay(player, 0.0F);
            stack.push();
            this.getContextModel().body.rotate(stack);
            e.drawn(state, stack.peek().getPositionMatrix(), mesh);
            e.emitSurface(mesh, stack.peek(), buffers.getBuffer(SURFACE), light, overlay);
            if (e.glows(mesh)) {
               e.emitGlow(mesh, stack.peek(), buffers.getBuffer(LIGHT));
            }

            stack.pop();
         }
      }
   }
}
