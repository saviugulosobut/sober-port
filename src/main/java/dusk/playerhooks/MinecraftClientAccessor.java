package dusk.playerhooks;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({MinecraftClient.class})
public interface MinecraftClientAccessor {
   @Accessor("field_1752")
   int sober$getItemUseCooldown();

   @Accessor("field_1752")
   void sober$setItemUseCooldown(int var1);
}
