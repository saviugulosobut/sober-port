package dusk.festive;

import dev.sober.compat.Boneco;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class x extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
   private static final Identifier WOOL = Identifier.ofVanilla("textures/block/white_wool.png");
   private static final RenderLayer FELT = RenderLayer.getEntityCutoutNoCull(WOOL);
   private static final RenderLayer SHINE = RenderLayer.getEntityTranslucentEmissive(WOOL);

   public x(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> var1) {
      super(var1);
   }

   @Override
   public void render(
      MatrixStack stack, VertexConsumerProvider buffers, int light, AbstractClientPlayerEntity player,
      float limbAngle, float limbDistance, float delta, float progress, float headYaw, float headPitch
   ) {
      Boneco state = Boneco.de(player, delta, light);
      if (r.wears(state)) {
         PlayerEntityModel<AbstractClientPlayerEntity> model = this.getContextModel();
         b.r mesh = r.update(state, model);
         if (mesh.vertices != 0) {
            int overlay = LivingEntityRenderer.getOverlay(player, 0.0F);
            stack.push();
            model.head.rotate(stack);
            mesh.emit(stack.peek(), buffers.getBuffer(FELT), light, overlay);
            if (mesh.glows) {
               mesh.emitGlow(stack.peek(), buffers.getBuffer(SHINE), light);
            }

            stack.pop();
         }
      }
   }
}
