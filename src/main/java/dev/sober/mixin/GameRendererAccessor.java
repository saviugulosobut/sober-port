package dev.sober.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({GameRenderer.class})
public interface GameRendererAccessor {
   @Invoker("method_3196")
   float sober$getFov(Camera var1, float var2, boolean var3);

   @Invoker("method_3202")
   boolean sober$shouldRenderBlockOutline();
}
