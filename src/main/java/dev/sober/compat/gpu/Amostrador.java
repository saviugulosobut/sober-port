package dev.sober.compat.gpu;

import java.util.HashMap;
import java.util.Map;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL33;

/** Objeto de amostragem do OpenGL, reaproveitado por configuracao. */
public record Amostrador(int id) {
    private static final Map<String, Amostrador> CACHE = new HashMap<>();

    public static Amostrador de(FilterMode filtro) {
        return de(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, filtro, filtro, false);
    }

    public static Amostrador de(AddressMode u, AddressMode v, FilterMode min, FilterMode mag, boolean mip) {
        return CACHE.computeIfAbsent("" + u + v + min + mag + mip, chave -> {
            int id = GL33.glGenSamplers();
            GL33.glSamplerParameteri(id, GL11.GL_TEXTURE_WRAP_S, modo(u));
            GL33.glSamplerParameteri(id, GL11.GL_TEXTURE_WRAP_T, modo(v));
            int reduzir = min == FilterMode.LINEAR
                ? (mip ? GL11.GL_LINEAR_MIPMAP_LINEAR : GL11.GL_LINEAR)
                : (mip ? GL11.GL_NEAREST_MIPMAP_LINEAR : GL11.GL_NEAREST);
            GL33.glSamplerParameteri(id, GL11.GL_TEXTURE_MIN_FILTER, reduzir);
            GL33.glSamplerParameteri(id, GL11.GL_TEXTURE_MAG_FILTER, mag == FilterMode.LINEAR ? GL11.GL_LINEAR : GL11.GL_NEAREST);
            return new Amostrador(id);
        });
    }

    private static int modo(AddressMode modo) {
        return modo == AddressMode.REPEAT ? GL11.GL_REPEAT : GL12.GL_CLAMP_TO_EDGE;
    }
}
