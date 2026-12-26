package dusk.wearhooks;

import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({LivingEntityRenderer.class})
public interface M1439 {
   @Invoker("method_4046")
   boolean soberWear$addLayer(FeatureRenderer<?, ?> var1);
}
