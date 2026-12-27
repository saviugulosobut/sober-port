package dev.sober.compat.gpu;

import java.nio.ByteBuffer;
import org.joml.Matrix4fc;

/** Escreve um bloco uniforme no layout std140. */
public final class Std140Builder {
    private final ByteBuffer buffer;
    private final int inicio;

    private Std140Builder(ByteBuffer buffer) {
        this.buffer = buffer;
        this.inicio = buffer.position();
    }

    public static Std140Builder intoBuffer(ByteBuffer buffer) {
        return new Std140Builder(buffer);
    }

    public Std140Builder align(int alinhamento) {
        int usado = buffer.position() - inicio;
        buffer.position(inicio + (usado + alinhamento - 1) / alinhamento * alinhamento);
        return this;
    }

    public Std140Builder putFloat(float v) {
        align(4);
        buffer.putFloat(v);
        return this;
    }

    public Std140Builder putInt(int v) {
        align(4);
        buffer.putInt(v);
        return this;
    }

    public Std140Builder putVec2(float x, float y) {
        align(8);
        buffer.putFloat(x).putFloat(y);
        return this;
    }

    public Std140Builder putVec3(float x, float y, float z) {
        align(16);
        buffer.putFloat(x).putFloat(y).putFloat(z);
        return this;
    }

    public Std140Builder putVec4(float x, float y, float z, float w) {
        align(16);
        buffer.putFloat(x).putFloat(y).putFloat(z).putFloat(w);
        return this;
    }

    public Std140Builder putIVec4(int x, int y, int z, int w) {
        align(16);
        buffer.putInt(x).putInt(y).putInt(z).putInt(w);
        return this;
    }

    public Std140Builder putMat4f(Matrix4fc m) {
        align(16);
        m.get(buffer.position(), buffer);
        buffer.position(buffer.position() + 64);
        return this;
    }

    public ByteBuffer get() {
        return buffer.flip();
    }
}
