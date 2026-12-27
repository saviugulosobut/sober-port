package dev.sober.compat.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public final class GpuTexture implements AutoCloseable {
    private final int id;
    private final int largura;
    private final int altura;
    private final TextureFormat formato;
    private final boolean propria;
    private boolean fechada;

    private GpuTexture(int id, int largura, int altura, TextureFormat formato, boolean propria) {
        this.id = id;
        this.largura = largura;
        this.altura = altura;
        this.formato = formato;
        this.propria = propria;
    }

    static GpuTexture criar(TextureFormat formato, int largura, int altura, int niveis) {
        int anterior = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int id = GlStateManager._genTexture();
        GlStateManager._bindTexture(id);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, niveis - 1);
        for (int n = 0; n < niveis; n++) {
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, n, formato.interno, Math.max(1, largura >> n), Math.max(1, altura >> n), 0,
                formato.formato, formato.tipo, (ByteBuffer) null);
        }
        GlStateManager._bindTexture(anterior);
        return new GpuTexture(id, largura, altura, formato, true);
    }

    /** Embrulha uma textura do jogo, como a cor ou a profundidade do framebuffer. */
    public static GpuTexture externa(int id, int largura, int altura, TextureFormat formato) {
        return new GpuTexture(id, largura, altura, formato, false);
    }

    public int id() {
        return id;
    }

    public int getWidth(int nivel) {
        return Math.max(1, largura >> nivel);
    }

    public int getHeight(int nivel) {
        return Math.max(1, altura >> nivel);
    }

    public TextureFormat getFormat() {
        return formato;
    }

    public boolean isClosed() {
        return fechada;
    }

    @Override
    public void close() {
        if (!fechada && propria) {
            GlStateManager._deleteTexture(id);
        }
        fechada = true;
    }
}
