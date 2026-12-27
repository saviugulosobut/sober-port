package dev.sober.compat.gpu;

import net.minecraft.client.gl.Framebuffer;

/** Texturas de um Framebuffer da 1.21.1 no formato da camada nova. */
public final class Alvo {
    private Alvo() {
    }

    public static GpuTexture texCor(Framebuffer f) {
        int id = f.getColorAttachment();
        return id <= 0 ? null : GpuTexture.externa(id, f.textureWidth, f.textureHeight, TextureFormat.RGBA8);
    }

    public static GpuTextureView cor(Framebuffer f) {
        GpuTexture t = texCor(f);
        return t == null ? null : new GpuTextureView(t);
    }

    public static GpuTextureView profundidade(Framebuffer f) {
        int id = f.getDepthAttachment();
        return !f.useDepthAttachment || id <= 0 ? null
            : new GpuTextureView(GpuTexture.externa(id, f.textureWidth, f.textureHeight, TextureFormat.DEPTH32));
    }
}
