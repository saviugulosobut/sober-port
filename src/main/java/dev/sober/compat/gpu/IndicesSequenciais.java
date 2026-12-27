package dev.sober.compat.gpu;

import net.minecraft.client.render.VertexFormat;
import org.lwjgl.system.MemoryUtil;

/** Indices prontos para desenhar em sequencia; quads viram dois triangulos. */
public final class IndicesSequenciais {
    private final boolean quads;
    private GpuBuffer buffer;
    private int capacidade;

    IndicesSequenciais(boolean quads) {
        this.quads = quads;
    }

    public GpuBuffer getBuffer(int quantidade) {
        if (quantidade > capacidade) {
            int[] padrao = quads ? new int[] {0, 1, 2, 2, 3, 0} : new int[] {0};
            int passo = quads ? 4 : 1;
            int grupos = Math.max(64, (quantidade * 2 + padrao.length - 1) / padrao.length);
            var dados = MemoryUtil.memAlloc(grupos * padrao.length * 4);
            for (int g = 0; g < grupos; g++) {
                for (int i : padrao) {
                    dados.putInt(g * passo + i);
                }
            }
            dados.flip();
            if (buffer != null) {
                buffer.close();
            }
            buffer = new GpuDevice().createBuffer(() -> "Sober indices", GpuBuffer.INDEX, dados);
            capacidade = grupos * padrao.length;
            MemoryUtil.memFree(dados);
        }
        return buffer;
    }

    public VertexFormat.IndexType getIndexType() {
        return VertexFormat.IndexType.INT;
    }
}
