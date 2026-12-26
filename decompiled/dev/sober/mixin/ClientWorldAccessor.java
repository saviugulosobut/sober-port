package dev.sober.mixin;

import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ClientWorld.class})
public interface ClientWorldAccessor {
   @Accessor("field_21526")
   int sober$atmosphereSkyFlash();

   @Accessor("field_37951")
   PendingUpdateManager sober$blockStatePredictionHandler();
}
