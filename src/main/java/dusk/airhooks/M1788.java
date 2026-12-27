package dusk.airhooks;

import dev.sober.compat.gpu.Sistema;
import dev.sober.compat.quadro.Alvos;
import dev.sober.compat.quadro.Quadro;
import dusk.air.g;
import dusk.air.t;
import dusk.air.u;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
public abstract class M1788 {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void soberAir$weatherView(
      RenderTickCounter contador,
      boolean contorno,
      Camera camera,
      GameRenderer gameRenderer,
      LightmapTextureManager luz,
      Matrix4f posicao,
      Matrix4f projecao,
      CallbackInfo info
   ) {
      t.capture(posicao, projecao);
      g.capture(posicao, projecao);
      u.capture(posicao, projecao);
   }

   @Inject(
      method = {"renderWeather"},
      at = {@At("HEAD")}
   )
   private void soberAir$surfaces(LightmapTextureManager luz, float delta, double x, double y, double z, CallbackInfo info) {
      Alvos alvos = new Alvos();
      t.addPass(Quadro.IMEDIATO, alvos, Sistema.getShaderFog());
      g.addPass(Quadro.IMEDIATO, alvos, Sistema.getShaderFog());
      soberAir$religar();
   }

   // RETURN: o renderWeather sai cedo quando nao esta chovendo
   @Inject(
      method = {"renderWeather"},
      at = {@At("RETURN")}
   )
   private void soberAir$weather(LightmapTextureManager luz, float delta, double x, double y, double z, CallbackInfo info) {
      u.addPass(Quadro.IMEDIATO, new Alvos(), Sistema.getShaderFog());
      soberAir$religar();
   }

   private static void soberAir$religar() {
      MinecraftClient mc = MinecraftClient.getInstance();
      Framebuffer clima = mc.worldRenderer.getWeatherFramebuffer();
      (clima != null ? clima : mc.getFramebuffer()).beginWrite(false);
   }
}
