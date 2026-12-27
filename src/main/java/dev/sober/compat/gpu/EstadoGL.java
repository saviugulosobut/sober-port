package dev.sober.compat.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

/** Guarda o estado do GL e devolve pelo GlStateManager, para o cache do jogo continuar certo. */
final class EstadoGL {
    static final int UNIDADES = 8;

    private final int programa = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
    private final int desenho = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
    private final int leitura = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
    private final int vao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
    private final int vbo = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
    private final int ativa = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
    private final int[] texturas = new int[UNIDADES];
    private final int[] amostradores = new int[UNIDADES];
    private final int[] viewport = new int[4];
    private final int[] recorte = new int[4];
    private final int[] mascaraCor = new int[4];
    private final boolean mistura = GL11.glIsEnabled(GL11.GL_BLEND);
    private final int origem = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
    private final int destino = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
    private final int origemAlfa = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
    private final int destinoAlfa = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
    private final boolean profundidade = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
    private final int funcao = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    private final boolean escreve = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
    private final boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    private final boolean deslocamento = GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL);
    private final float fator = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_FACTOR);
    private final float unidadesDeslocamento = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_UNITS);
    private final boolean tesoura = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);

    EstadoGL() {
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, recorte);
        GL11.glGetIntegerv(GL11.GL_COLOR_WRITEMASK, mascaraCor);
        for (int i = 0; i < UNIDADES; i++) {
            GlStateManager._activeTexture(GL13.GL_TEXTURE0 + i);
            texturas[i] = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            amostradores[i] = GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
        }
        GlStateManager._activeTexture(ativa);
    }

    void restaurar() {
        for (int i = 0; i < UNIDADES; i++) {
            GlStateManager._activeTexture(GL13.GL_TEXTURE0 + i);
            GlStateManager._bindTexture(texturas[i]);
            GL33.glBindSampler(i, amostradores[i]);
        }
        GlStateManager._activeTexture(ativa);
        GlStateManager._glUseProgram(programa);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, desenho);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, leitura);
        GlStateManager._glBindVertexArray(vao);
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        GlStateManager._viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
        ligar(mistura, GlStateManager::_enableBlend, GlStateManager::_disableBlend);
        GlStateManager._blendFuncSeparate(origem, destino, origemAlfa, destinoAlfa);
        ligar(profundidade, GlStateManager::_enableDepthTest, GlStateManager::_disableDepthTest);
        GlStateManager._depthFunc(funcao);
        GlStateManager._depthMask(escreve);
        ligar(cull, GlStateManager::_enableCull, GlStateManager::_disableCull);
        ligar(deslocamento, GlStateManager::_enablePolygonOffset, GlStateManager::_disablePolygonOffset);
        GlStateManager._polygonOffset(fator, unidadesDeslocamento);
        ligar(tesoura, GlStateManager::_enableScissorTest, GlStateManager::_disableScissorTest);
        GlStateManager._scissorBox(recorte[0], recorte[1], recorte[2], recorte[3]);
        GlStateManager._colorMask(mascaraCor[0] != 0, mascaraCor[1] != 0, mascaraCor[2] != 0, mascaraCor[3] != 0);
    }

    static void ligar(boolean v, Runnable sim, Runnable nao) {
        (v ? sim : nao).run();
    }
}
