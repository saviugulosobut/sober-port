package dev.sober.compat.gpu;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.AbstractTexture;

/** Texturas do jogo na 1.21.1 no formato da camada nova. */
public final class Alvo {
    private Alvo() {
    }

    /** Textura do jogo so para amostragem; o tamanho nao e usado. */
    public static GpuTextureView textura(AbstractTexture t) {
        return new GpuTextureView(GpuTexture.externa(t.getGlId(), 1, 1, TextureFormat.RGBA8));
    }

    public static GpuTexture texCor(Framebuffer f) {
        int id = f.getColorAttachment();
        return id <= 0 ? null : GpuTexture.externa(id, f.textureWidth, f.textureHeight, TextureFormat.RGBA8);
    }

    public static GpuTextureView cor(Framebuffer f) {
        GpuTexture t = texCor(f);
        return t == null ? null : new GpuTextureView(t);
    }

    public static GpuTexture texProfundidade(Framebuffer f) {
        int id = f.getDepthAttachment();
        return !f.useDepthAttachment || id <= 0 ? null
            : GpuTexture.externa(id, f.textureWidth, f.textureHeight, TextureFormat.DEPTH32);
    }

    public static GpuTextureView profundidade(Framebuffer f) {
        int id = f.getDepthAttachment();
        return !f.useDepthAttachment || id <= 0 ? null
            : new GpuTextureView(GpuTexture.externa(id, f.textureWidth, f.textureHeight, TextureFormat.DEPTH32));
    }
}
