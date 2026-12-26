package dusk.light;

import java.util.List;
import java.util.function.Function;
import net.minecraft.class_10017;
import net.minecraft.class_11515;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_11791;
import net.minecraft.class_12075;
import net.minecraft.block.BlockState;
import net.minecraft.class_10017.class_10018;
import net.minecraft.class_10017.class_11680;
import net.minecraft.class_10444.class_10445;
import net.minecraft.class_11659.class_11660;
import net.minecraft.class_11659.class_11947;
import net.minecraft.class_11683.class_11792;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockRenderView;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

final class w implements class_11659 {
   private final class_11659 root;
   private final class_11785 target;
   private final w.a marker;

   w(class_11659 var1, class_11785 var2, w.a var3) {
      this.root = var1;
      this.target = var2;
      this.marker = var3;
   }

   public class_11785 method_73529(int var1) {
      return new w(this.root, this.root.method_73529(var1), this.marker);
   }

   private int outline(int var1, RenderLayer var2) {
      return var1 == 0 && !var2.isOutline() ? this.marker.marker() : var1;
   }

   public <S> void method_73490(
      Model<? super S> var1,
      S var2,
      MatrixStack var3,
      RenderLayer var4,
      int var5,
      int var6,
      int var7,
      @Nullable Sprite var8,
      int var9,
      @Nullable class_11792 var10
   ) {
      int var11 = this.outline(var9, var4);
      if (var11 != var9) {
         this.marker.model(var1, var3);
      }

      this.target.method_73490(var1, var2, var3, var4, var5, var6, var7, var8, var11, var10);
   }

   public void method_73494(
      ModelPart var1,
      MatrixStack var2,
      RenderLayer var3,
      int var4,
      int var5,
      @Nullable Sprite var6,
      boolean var7,
      boolean var8,
      int var9,
      @Nullable class_11792 var10,
      int var11
   ) {
      int var12 = this.outline(var11, var3);
      if (var12 != var11) {
         this.marker.part(var1, var2);
      }

      this.target.method_73494(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var12);
   }

   public void method_73480(
      MatrixStack var1, ModelTransformationMode var2, int var3, int var4, int var5, int[] var6, List<BakedQuad> var7, RenderLayer var8, class_10445 var9
   ) {
      int var10 = this.outline(var5, var8);
      if (var10 != var5) {
         this.marker.quads(var7, var1);
      }

      this.target.method_73480(var1, var2, var3, var4, var10, var6, var7, var8, var9);
   }

   public void method_73484(MatrixStack var1, RenderLayer var2, BakedModel var3, float var4, float var5, float var6, int var7, int var8, int var9) {
      int var10 = this.outline(var9, var2);
      if (var10 != var9) {
         this.marker.block(var1);
      }

      this.target.method_73484(var1, var2, var3, var4, var5, var6, var7, var8, var10);
   }

   public void submitBlockStateModel(
      MatrixStack var1,
      Function<class_11515, RenderLayer> var2,
      BakedModel var3,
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

   public void method_73481(MatrixStack var1, BlockState var2, int var3, int var4, int var5) {
      int var6 = var5 != 0 ? var5 : this.marker.marker();
      if (var6 != var5) {
         this.marker.block(var1);
      }

      this.target.method_73481(var1, var2, var3, var4, var6);
   }

   public void submitBlock(MatrixStack var1, BlockState var2, int var3, int var4, int var5, BlockRenderView var6, BlockPos var7) {
      int var8 = var5 != 0 ? var5 : this.marker.marker();
      if (var8 != var5) {
         this.marker.block(var1);
      }

      this.target.submitBlock(var1, var2, var3, var4, var8, var6, var7);
   }

   public void method_73485(MatrixStack var1, class_11791 var2) {
      this.target.method_73485(var1, var2);
   }

   public void method_73483(MatrixStack var1, RenderLayer var2, class_11660 var3) {
      this.target.method_73483(var1, var2, var3);
   }

   public void method_73479(MatrixStack var1, float var2, List<class_11680> var3) {
      this.target.method_73479(var1, var2, var3);
   }

   public void method_73482(MatrixStack var1, @Nullable Vec3d var2, int var3, Text var4, boolean var5, int var6, double var7, class_12075 var9) {
      this.target.method_73482(var1, var2, var3, var4, var5, var6, var7, var9);
   }

   public void method_73478(
      MatrixStack var1, float var2, float var3, OrderedText var4, boolean var5, TextLayerType var6, int var7, int var8, int var9, int var10
   ) {
      this.target.method_73478(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
   }

   public void method_73488(MatrixStack var1, class_10017 var2, Quaternionf var3) {
      this.target.method_73488(var1, var2, var3);
   }

   public void method_73486(MatrixStack var1, class_10018 var2) {
      this.target.method_73486(var1, var2);
   }

   public void method_74315(class_11947 var1) {
      this.target.method_74315(var1);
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
