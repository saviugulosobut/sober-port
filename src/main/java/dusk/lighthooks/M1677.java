package dusk.lighthooks;

import net.minecraft.class_12247;
import net.minecraft.client.render.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({RenderLayer.class})
public interface M1677 {
   @Accessor("field_64013")
   class_12247 soberGlow$setup();
}
