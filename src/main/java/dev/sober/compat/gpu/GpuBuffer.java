package dev.sober.compat.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;

public final class GpuBuffer implements AutoCloseable {
    public static final int VERTEX = 32;
    public static final int INDEX = 64;
    public static final int UNIFORM = 128;

    private final int id;
    private final int uso;
    private final long tamanho;
    private boolean fechado;

    GpuBuffer(int uso, long tamanho) {
        this.uso = uso;
        this.tamanho = tamanho;
        this.id = GlStateManager._glGenBuffers();
        // GL_COPY_WRITE_BUFFER nao altera o estado de vertices do jogo
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, id);
        GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER, tamanho, GL15.GL_DYNAMIC_DRAW);
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, 0);
    }

    public int id() {
        return id;
    }

    public int usage() {
        return uso;
    }

    public long size() {
        return tamanho;
    }

    public GpuBufferSlice slice() {
        return new GpuBufferSlice(this, 0L, tamanho);
    }

    public GpuBufferSlice slice(long inicio, long comprimento) {
        return new GpuBufferSlice(this, inicio, comprimento);
    }

    void ligarUniforme(int ponto, long inicio, long comprimento) {
        GL30.glBindBufferRange(GL31.GL_UNIFORM_BUFFER, ponto, id, inicio, comprimento);
    }

    public boolean isClosed() {
        return fechado;
    }

    @Override
    public void close() {
        if (!fechado) {
            GlStateManager._glDeleteBuffers(id);
            fechado = true;
        }
    }
}
