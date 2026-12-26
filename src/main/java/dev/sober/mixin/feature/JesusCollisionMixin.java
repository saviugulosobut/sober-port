package dev.sober.mixin.feature;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.sober.modules.Jesus;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockCollisionSpliterator;
import net.minecraft.world.CollisionView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BlockCollisionSpliterator.class})
public abstract class JesusCollisionMixin {
   @WrapOperation(
      method = {"computeNext"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_3726;method_62878(Lnet/minecraft/class_2680;Lnet/minecraft/class_1941;Lnet/minecraft/class_2338;)Lnet/minecraft/class_265;"
      )}
   )
   private VoxelShape sober$jesusCollisionShape(ShapeContext context, BlockState state, CollisionView level, BlockPos pos, Operation<VoxelShape> original) {
      VoxelShape shape = (VoxelShape)original.call(new Object[]{context, state, level, pos});
      Jesus jesus = Jesus.active;
      return jesus == null ? shape : jesus.collisionShape(level, state, pos, shape);
   }
}
