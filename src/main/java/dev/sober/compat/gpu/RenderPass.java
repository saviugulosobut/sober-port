package dev.sober.compat.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.render.VertexFormat;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;

public final class RenderPass implements AutoCloseable {
    private record Textura(int id, int amostrador) {
    }

    private static int vao;

    private final EstadoGL estado;
    private final Map<String, GpuBufferSlice> uniformes = new HashMap<>();
    private final Map<String, Textura> texturas = new HashMap<>();
    private RenderPipeline pipeline;
    private GpuBuffer vertices;
    private GpuBuffer indices;
    private VertexFormat.IndexType tipoIndice;
    private boolean fechado;

    RenderPass(EstadoGL estado) {
        this.estado = estado;
    }

    public void setPipeline(RenderPipeline p) {
        this.pipeline = p;
    }

    public void setUniform(String nome, GpuBuffer buffer) {
        uniformes.put(nome, buffer.slice());
    }

    public void setUniform(String nome, GpuBufferSlice trecho) {
        uniformes.put(nome, trecho);
    }

    public void bindTexture(String nome, GpuTextureView view, Amostrador amostrador) {
        texturas.put(nome, new Textura(view.texture().id(), amostrador.id()));
    }

    public void setVertexBuffer(int posicao, GpuBuffer buffer) {
        this.vertices = buffer;
    }

    public void setIndexBuffer(GpuBuffer buffer, VertexFormat.IndexType tipo) {
        this.indices = buffer;
        this.tipoIndice = tipo;
    }

    public void draw(int primeiro, int quantidade) {
        if (preparar()) {
            GL11.glDrawArrays(pipeline.modo.glMode, primeiro, quantidade);
            limpar();
        }
    }

    public void drawIndexed(int verticeBase, int primeiroIndice, int quantidade, int instancias) {
        if (indices != null && preparar()) {
            GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, indices.id());
            GL32.glDrawElementsInstancedBaseVertex(pipeline.modo.glMode, quantidade, tipoIndice.glType,
                (long) primeiroIndice * tipoIndice.size, instancias, verticeBase);
            limpar();
        }
    }

    private boolean preparar() {
        if (pipeline == null) {
            return false;
        }
        Compilador.Programa programa = Compilador.obter(pipeline);
        if (!programa.valido()) {
            return false;
        }
        aplicarEstado();
        GlStateManager._glUseProgram(programa.id());
        programa.blocos().forEach((nome, ponto) -> {
            GpuBufferSlice t = uniformes.get(nome);
            if (t != null) {
                t.buffer().ligarUniforme(ponto, t.offset(), t.length());
            }
        });
        programa.unidades().forEach((nome, unidade) -> {
            Textura t = texturas.get(nome);
            if (t != null && unidade < EstadoGL.UNIDADES) {
                GlStateManager._activeTexture(GL13.GL_TEXTURE0 + unidade);
                GlStateManager._bindTexture(t.id());
                GL33.glBindSampler(unidade, t.amostrador());
            }
        });
        // VAO proprio: nao mexe nos VAOs do jogo
        if (vao == 0) {
            vao = GlStateManager._glGenVertexArrays();
        }
        GlStateManager._glBindVertexArray(vao);
        if (pipeline.formato != null && vertices != null) {
            GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, vertices.id());
            pipeline.formato.setupState();
        }
        return true;
    }

    private void limpar() {
        if (pipeline.formato != null && vertices != null) {
            pipeline.formato.clearState();
        }
    }

    private void aplicarEstado() {
        RenderPipeline p = pipeline;
        if (p.mistura != null) {
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(p.mistura.origem(), p.mistura.destino(),
                p.mistura.origemAlfa(), p.mistura.destinoAlfa());
        } else {
            GlStateManager._disableBlend();
        }
        if (p.teste == DepthTestFunction.NO_DEPTH_TEST) {
            GlStateManager._disableDepthTest();
        } else {
            GlStateManager._enableDepthTest();
            GlStateManager._depthFunc(p.teste.gl);
        }
        GlStateManager._depthMask(p.escreveProfundidade);
        EstadoGL.ligar(p.cull, GlStateManager::_enableCull, GlStateManager::_disableCull);
        if (p.biasFator != 0 || p.biasUnidades != 0) {
            GlStateManager._enablePolygonOffset();
            GlStateManager._polygonOffset(p.biasFator, p.biasUnidades);
        } else {
            GlStateManager._disablePolygonOffset();
        }
        GlStateManager._colorMask(p.cor, p.cor, p.cor, p.alfa);
    }

    @Override
    public void close() {
        if (!fechado) {
            fechado = true;
            estado.restaurar();
        }
    }
}
