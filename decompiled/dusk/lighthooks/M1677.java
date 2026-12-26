package dusk.lighthooks;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({RenderLayer.class})
public interface M1677 {
   @Accessor("field_64013")
   RenderSetup soberGlow$setup();
}
