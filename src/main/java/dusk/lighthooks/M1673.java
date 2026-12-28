package dusk.lighthooks;

import dusk.light.s;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
public abstract class M1673 {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void soberGlow$radianceFrame(
      RenderTickCounter counter,
      boolean blockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightmapTextureManager lightmap,
      Matrix4f position,
      Matrix4f projection,
      CallbackInfo ci
   ) {
      s.beginFrame(position, projection);
   }

   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   private void soberGlow$radianceLevelDone(
      RenderTickCounter counter,
      boolean blockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightmapTextureManager lightmap,
      Matrix4f position,
      Matrix4f projection,
      CallbackInfo ci
   ) {
      s.endLevel();
   }
}
