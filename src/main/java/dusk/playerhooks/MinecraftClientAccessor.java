package dusk.playerhooks;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({MinecraftClient.class})
public interface MinecraftClientAccessor {
   @Accessor("itemUseCooldown")
   int sober$getItemUseCooldown();

   @Accessor("itemUseCooldown")
   void sober$setItemUseCooldown(int var1);
}
