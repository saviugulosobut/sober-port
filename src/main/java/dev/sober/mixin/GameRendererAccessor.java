package dev.sober.mixin;

import net.minecraft.class_11228;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({GameRenderer.class})
public interface GameRendererAccessor {
   @Invoker("method_3196")
   float sober$getFov(Camera var1, float var2, boolean var3);

   @Accessor("field_60793")
   BackgroundRenderer sober$getFogRenderer();

   @Invoker("method_3202")
   boolean sober$shouldRenderBlockOutline();

   @Accessor("field_59965")
   class_11228 sober$getGuiRenderer();
}
