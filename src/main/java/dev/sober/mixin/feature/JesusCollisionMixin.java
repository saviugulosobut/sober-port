package dev.sober.mixin.feature;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.sober.modules.Jesus;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockCollisionSpliterator;
import net.minecraft.world.BlockView;
import net.minecraft.world.CollisionView;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BlockCollisionSpliterator.class})
public abstract class JesusCollisionMixin {
   @Shadow
   @Final
   private CollisionView world;

   @WrapOperation(
      method = {"computeNext"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/block/BlockState;getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;"
      )}
   )
   private VoxelShape sober$jesusCollisionShape(BlockState state, BlockView view, BlockPos pos, ShapeContext context, Operation<VoxelShape> original) {
      VoxelShape shape = (VoxelShape)original.call(new Object[]{state, view, pos, context});
      Jesus jesus = Jesus.active;
      return jesus == null ? shape : jesus.collisionShape(this.world, state, pos, shape);
   }
}
