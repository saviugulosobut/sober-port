package dev.sober.compat.quadro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;

/** Alvos do mundo; sem graficos "Fabulous" tudo vai para o principal. */
public final class Alvos {
    public Alca field_53091 = () -> MinecraftClient.getInstance().getFramebuffer();
    public Alca field_53094 = () -> {
        MinecraftClient mc = MinecraftClient.getInstance();
        Framebuffer particulas = mc.worldRenderer.getParticlesFramebuffer();
        return particulas != null ? particulas : mc.getFramebuffer();
    };
}
