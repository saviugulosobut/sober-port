package dev.sober.compat.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import net.minecraft.client.render.VertexFormat;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryStack;

/** Partes do RenderSystem novo que a 1.21.1 nao tem. */
public final class Sistema {
    private static final GpuDevice DEVICE = new GpuDevice();
    private static final SamplerCache AMOSTRADORES = new SamplerCache();
    private static final DynamicUniforms DINAMICOS = new DynamicUniforms();
    private static final IndicesSequenciais QUADS = new IndicesSequenciais(true);
    private static final IndicesSequenciais LINEAR = new IndicesSequenciais(false);
    private static GpuBuffer projecao;
    private static GpuBuffer neblina;
    private static GpuBufferSlice neblinaTrocada;

    private Sistema() {
    }

    public static GpuDevice getDevice() {
        return DEVICE;
    }

    public static SamplerCache getSamplerCache() {
        return AMOSTRADORES;
    }

    public static DynamicUniforms getDynamicUniforms() {
        return DINAMICOS;
    }

    public static IndicesSequenciais getSequentialBuffer(VertexFormat.DrawMode modo) {
        return modo == VertexFormat.DrawMode.QUADS ? QUADS : LINEAR;
    }

    public static void bindDefaultUniforms(RenderPass passo) {
        if (projecao == null) {
            projecao = new GpuBuffer(GpuBuffer.UNIFORM, 64);
        }
        try (MemoryStack pilha = MemoryStack.stackPush()) {
            ByteBuffer dados = pilha.malloc(64);
            RenderSystem.getProjectionMatrix().get(0, dados);
            DEVICE.createCommandEncoder().writeToBuffer(projecao.slice(), dados);
        }
        passo.setUniform("Projection", projecao);
        passo.setUniform("Fog", getShaderFog());
    }

    public static void setShaderFog(GpuBufferSlice trecho) {
        neblinaTrocada = trecho;
    }

    public static GpuBufferSlice getShaderFog() {
        if (neblinaTrocada != null) {
            return neblinaTrocada;
        }
        if (neblina == null) {
            neblina = new GpuBuffer(GpuBuffer.UNIFORM, 48);
        }
        try (MemoryStack pilha = MemoryStack.stackPush()) {
            ByteBuffer dados = pilha.calloc(48);
            float[] cor = RenderSystem.getShaderFogColor();
            float inicio = RenderSystem.getShaderFogStart();
            float fim = RenderSystem.getShaderFogEnd();
            float[] valores = {cor[0], cor[1], cor[2], cor[3], 1.0e9f, 2.0e9f, inicio, fim, fim, fim};
            for (int i = 0; i < valores.length; i++) {
                dados.putFloat(i * 4, valores[i]);
            }
            DEVICE.createCommandEncoder().writeToBuffer(neblina.slice(), dados);
        }
        return neblina.slice();
    }

    public static final class SamplerCache {
        public Amostrador method_75294(FilterMode filtro) {
            return Amostrador.de(filtro);
        }

        public Amostrador method_75293(AddressMode u, AddressMode v, FilterMode min, FilterMode mag, boolean mip) {
            return Amostrador.de(u, v, min, mag, mip);
        }
    }

    public static final class DynamicUniforms {
        private static final int VAGAS = 256;
        private static final int TAMANHO = 160;
        private GpuBuffer anel;
        private int passo;
        private int proxima;

        public GpuBufferSlice write(Matrix4fc modelo, Vector4fc cor, Vector3fc deslocamento, Matrix4fc textura) {
            if (anel == null) {
                int alinhamento = Math.max(1, DEVICE.getUniformOffsetAlignment());
                passo = (TAMANHO + alinhamento - 1) / alinhamento * alinhamento;
                anel = new GpuBuffer(GpuBuffer.UNIFORM, (long) passo * VAGAS);
            }
            GpuBufferSlice trecho = anel.slice((long) proxima * passo, TAMANHO);
            proxima = (proxima + 1) % VAGAS;
            try (MemoryStack pilha = MemoryStack.stackPush()) {
                ByteBuffer dados = pilha.calloc(TAMANHO);
                new Matrix4f(modelo).get(0, dados);
                cor.get(64, dados);
                deslocamento.get(80, dados);
                new Matrix4f(textura).get(96, dados);
                DEVICE.createCommandEncoder().writeToBuffer(trecho, dados);
            }
            return trecho;
        }
    }
}
