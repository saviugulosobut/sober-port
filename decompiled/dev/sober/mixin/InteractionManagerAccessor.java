package dev.sober.mixin;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({ClientPlayerInteractionManager.class})
public interface InteractionManagerAccessor {
   @Invoker("method_2911")
   void sober$elytraFlySyncSelected();

   @Accessor("field_3715")
   float sober$breakingProgress();

   @Accessor("field_3715")
   void sober$setBreakingProgress(float var1);

   @Accessor("field_3716")
   void sober$setBreakingCooldown(int var1);

   @Accessor("field_3714")
   BlockPos sober$breakingPos();

   @Accessor("field_3717")
   boolean sober$breaking();
}
