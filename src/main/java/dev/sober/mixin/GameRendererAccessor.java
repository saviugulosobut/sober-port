package dev.sober.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({GameRenderer.class})
public interface GameRendererAccessor {
   @Invoker("getFov")
   double sober$getFov(Camera var1, float var2, boolean var3);

   @Invoker("shouldRenderBlockOutline")
   boolean sober$shouldRenderBlockOutline();
}
