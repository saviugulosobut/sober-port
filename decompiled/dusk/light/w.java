package dusk.light;

import java.util.List;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.MovingBlockRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand;
import net.minecraft.client.render.command.OrderedRenderCommandQueue.Custom;
import net.minecraft.client.render.command.OrderedRenderCommandQueue.LayeredCustom;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.EntityRenderState.LeashData;
import net.minecraft.client.render.entity.state.EntityRenderState.ShadowPiece;
import net.minecraft.client.render.item.ItemRenderState.Glint;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockRenderView;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

final class w implements OrderedRenderCommandQueue {
   private final OrderedRenderCommandQueue root;
   private final RenderCommandQueue target;
   private final w.a marker;

   w(OrderedRenderCommandQueue var1, RenderCommandQueue var2, w.a var3) {
      this.root = var1;
      this.target = var2;
      this.marker = var3;
   }

   @Override
   public RenderCommandQueue getBatchingQueue(int order) {
      return new w(this.root, this.root.getBatchingQueue(order), this.marker);
   }

   private int outline(int var1, RenderLayer var2) {
      return var1 == 0 && !var2.isOutline() ? this.marker.marker() : var1;
   }

   @Override
   public <S> void submitModel(
      Model<? super S> model,
      S state,
      MatrixStack matrices,
      RenderLayer renderLayer,
      int light,
      int overlay,
      int tintedColor,
      @Nullable Sprite sprite,
      int outlineColor,
      @Nullable CrumblingOverlayCommand crumblingOverlay
   ) {
      int var11 = this.outline(outlineColor, renderLayer);
      if (var11 != outlineColor) {
         this.marker.model(model, matrices);
      }

      this.target.submitModel(model, state, matrices, renderLayer, light, overlay, tintedColor, sprite, var11, crumblingOverlay);
   }

   @Override
   public void submitModelPart(
      ModelPart part,
      MatrixStack matrices,
      RenderLayer renderLayer,
      int light,
      int overlay,
      @Nullable Sprite sprite,
      boolean sheeted,
      boolean hasGlint,
      int tintedColor,
      @Nullable CrumblingOverlayCommand crumblingOverlay,
      int var11
   ) {
      int var12 = this.outline(var11, renderLayer);
      if (var12 != var11) {
         this.marker.part(part, matrices);
      }

      this.target.submitModelPart(part, matrices, renderLayer, light, overlay, sprite, sheeted, hasGlint, tintedColor, crumblingOverlay, var12);
   }

   @Override
   public void submitItem(
      MatrixStack matrices,
      ItemDisplayContext displayContext,
      int light,
      int overlay,
      int outlineColors,
      int[] tintLayers,
      List<BakedQuad> quads,
      RenderLayer renderLayer,
      Glint glintType
   ) {
      int var10 = this.outline(outlineColors, renderLayer);
      if (var10 != outlineColors) {
         this.marker.quads(quads, matrices);
      }

      this.target.submitItem(matrices, displayContext, light, overlay, var10, tintLayers, quads, renderLayer, glintType);
   }

   @Override
   public void submitBlockStateModel(
      MatrixStack matrices, RenderLayer renderLayer, BlockStateModel model, float r, float g, float b, int light, int overlay, int outlineColor
   ) {
      int var10 = this.outline(outlineColor, renderLayer);
      if (var10 != outlineColor) {
         this.marker.block(matrices);
      }

      this.target.submitBlockStateModel(matrices, renderLayer, model, r, g, b, light, overlay, var10);
   }

   public void submitBlockStateModel(
      MatrixStack var1,
      Function<BlockRenderLayer, RenderLayer> var2,
      BlockStateModel var3,
      float var4,
      float var5,
      float var6,
      int var7,
      int var8,
      int var9,
      BlockRenderView var10,
      BlockPos var11,
      BlockState var12
   ) {
      int var13 = var9 != 0 ? var9 : this.marker.marker();
      if (var13 != var9) {
         this.marker.block(var1);
      }

      this.target.submitBlockStateModel(var1, var2, var3, var4, var5, var6, var7, var8, var13, var10, var11, var12);
   }

   @Override
   public void submitBlock(MatrixStack matrices, BlockState state, int light, int overlay, int outlineColor) {
      int var6 = outlineColor != 0 ? outlineColor : this.marker.marker();
      if (var6 != outlineColor) {
         this.marker.block(matrices);
      }

      this.target.submitBlock(matrices, state, light, overlay, var6);
   }

   public void submitBlock(MatrixStack var1, BlockState var2, int var3, int var4, int var5, BlockRenderView var6, BlockPos var7) {
      int var8 = var5 != 0 ? var5 : this.marker.marker();
      if (var8 != var5) {
         this.marker.block(var1);
      }

      this.target.submitBlock(var1, var2, var3, var4, var8, var6, var7);
   }

   @Override
   public void submitMovingBlock(MatrixStack matrices, MovingBlockRenderState state) {
      this.target.submitMovingBlock(matrices, state);
   }

   @Override
   public void submitCustom(MatrixStack matrices, RenderLayer renderLayer, Custom customRenderer) {
      this.target.submitCustom(matrices, renderLayer, customRenderer);
   }

   @Override
   public void submitShadowPieces(MatrixStack matrices, float shadowRadius, List<ShadowPiece> shadowPieces) {
      this.target.submitShadowPieces(matrices, shadowRadius, shadowPieces);
   }

   @Override
   public void submitLabel(
      MatrixStack matrices,
      @Nullable Vec3d nameLabelPos,
      int y,
      Text label,
      boolean notSneaking,
      int light,
      double squaredDistanceToCamera,
      CameraRenderState cameraState
   ) {
      this.target.submitLabel(matrices, nameLabelPos, y, label, notSneaking, light, squaredDistanceToCamera, cameraState);
   }

   @Override
   public void submitText(
      MatrixStack matrices,
      float x,
      float y,
      OrderedText text,
      boolean dropShadow,
      TextLayerType layerType,
      int light,
      int color,
      int backgroundColor,
      int outlineColor
   ) {
      this.target.submitText(matrices, x, y, text, dropShadow, layerType, light, color, backgroundColor, outlineColor);
   }

   @Override
   public void submitFire(MatrixStack matrices, EntityRenderState renderState, Quaternionf rotation) {
      this.target.submitFire(matrices, renderState, rotation);
   }

   @Override
   public void submitLeash(MatrixStack matrices, LeashData leashData) {
      this.target.submitLeash(matrices, leashData);
   }

   @Override
   public void submitCustom(LayeredCustom customRenderer) {
      this.target.submitCustom(customRenderer);
   }

   interface a {
      int marker();

      default void model(Model<?> var1, MatrixStack var2) {
      }

      default void part(ModelPart var1, MatrixStack var2) {
      }

      default void quads(List<BakedQuad> var1, MatrixStack var2) {
      }

      default void block(MatrixStack var1) {
      }
   }
}
