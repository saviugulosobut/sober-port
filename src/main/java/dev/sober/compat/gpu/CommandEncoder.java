package dev.sober.compat.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Supplier;
import net.minecraft.client.texture.NativeImage;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;

public final class CommandEncoder {
    private static int desenho;
    private static int leitura;

    public RenderPass createRenderPass(Supplier<String> nome, GpuTextureView cor, OptionalInt limparCor) {
        return createRenderPass(nome, cor, limparCor, null, OptionalDouble.empty());
    }

    public RenderPass createRenderPass(Supplier<String> nome, GpuTextureView cor, OptionalInt limparCor,
                                       GpuTextureView fundo, OptionalDouble limparFundo) {
        EstadoGL estado = new EstadoGL();
        anexar(GL30.GL_DRAW_FRAMEBUFFER, desenho(), cor.texture(), fundo == null ? null : fundo.texture());
        GlStateManager._viewport(0, 0, cor.getWidth(0), cor.getHeight(0));
        GlStateManager._disableScissorTest();
        if (limparCor.isPresent()) {
            limpar(limparCor.getAsInt());
        }
        if (fundo != null && limparFundo.isPresent()) {
            GlStateManager._depthMask(true);
            GL30.glClearBufferfv(GL11.GL_DEPTH, 0, new float[] {(float) limparFundo.getAsDouble()});
        }
        return new RenderPass(estado);
    }

    public void clearColorTexture(GpuTexture textura, int argb) {
        EstadoGL estado = new EstadoGL();
        anexar(GL30.GL_DRAW_FRAMEBUFFER, desenho(), textura, null);
        GlStateManager._disableScissorTest();
        limpar(argb);
        estado.restaurar();
    }

    public void clearDepthTexture(GpuTexture textura, double profundidade) {
        if (textura == null) {
            return;
        }
        EstadoGL estado = new EstadoGL();
        anexar(GL30.GL_DRAW_FRAMEBUFFER, desenho(), null, textura);
        GlStateManager._disableScissorTest();
        GlStateManager._depthMask(true);
        GL11.glClearDepth(profundidade);
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
        estado.restaurar();
    }

    public void copyTextureToTexture(GpuTexture origem, GpuTexture destino, int nivel, int destinoX, int destinoY,
                                     int origemX, int origemY, int largura, int altura) {
        EstadoGL estado = new EstadoGL();
        boolean fundo = origem.getFormat() == TextureFormat.DEPTH32;
        anexar(GL30.GL_READ_FRAMEBUFFER, leitura(), fundo ? null : origem, fundo ? origem : null);
        anexar(GL30.GL_DRAW_FRAMEBUFFER, desenho(), fundo ? null : destino, fundo ? destino : null);
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._depthMask(true);
        GL30.glBlitFramebuffer(origemX, origemY, origemX + largura, origemY + altura,
            destinoX, destinoY, destinoX + largura, destinoY + altura,
            fundo ? GL11.GL_DEPTH_BUFFER_BIT : GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        estado.restaurar();
    }

    public void writeToBuffer(GpuBufferSlice trecho, ByteBuffer dados) {
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, trecho.buffer().id());
        GL15.glBufferSubData(GL31.GL_COPY_WRITE_BUFFER, trecho.offset(), dados);
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, 0);
    }

    /** O formato de envio vem da textura; o parametro fica so por compatibilidade. */
    public void writeToTexture(GpuTexture textura, ByteBuffer dados, NativeImage.Format formato, int nivel, int camada,
                               int x, int y, int largura, int altura) {
        int anterior = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int linha = GL11.glGetInteger(GL11.GL_UNPACK_ROW_LENGTH);
        int pulaX = GL11.glGetInteger(GL11.GL_UNPACK_SKIP_PIXELS);
        int pulaY = GL11.glGetInteger(GL11.GL_UNPACK_SKIP_ROWS);
        int alinhamento = GL11.glGetInteger(GL11.GL_UNPACK_ALIGNMENT);
        GlStateManager._bindTexture(textura.id());
        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, nivel, x, y, largura, altura,
            textura.getFormat().formato, textura.getFormat().tipo, dados);
        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, linha);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, pulaX);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, pulaY);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, alinhamento);
        GlStateManager._bindTexture(anterior);
    }

    public GpuQuery timerQueryBegin() {
        return new GpuQuery();
    }

    public void timerQueryEnd(GpuQuery consulta) {
        consulta.terminar();
    }

    private static int desenho() {
        if (desenho == 0) {
            desenho = GlStateManager.glGenFramebuffers();
        }
        return desenho;
    }

    private static int leitura() {
        if (leitura == 0) {
            leitura = GlStateManager.glGenFramebuffers();
        }
        return leitura;
    }

    // Reanexa a cada uso: ids de textura apagada podem ser reaproveitados
    private static void anexar(int alvo, int fbo, GpuTexture cor, GpuTexture fundo) {
        GlStateManager._glBindFramebuffer(alvo, fbo);
        GL30.glFramebufferTexture2D(alvo, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, cor == null ? 0 : cor.id(), 0);
        GL30.glFramebufferTexture2D(alvo, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, fundo == null ? 0 : fundo.id(), 0);
        int buffer = cor == null ? GL11.GL_NONE : GL30.GL_COLOR_ATTACHMENT0;
        if (alvo == GL30.GL_READ_FRAMEBUFFER) {
            GL11.glReadBuffer(buffer);
        } else {
            GL11.glDrawBuffer(buffer);
        }
    }

    private static void limpar(int argb) {
        GlStateManager._colorMask(true, true, true, true);
        GL30.glClearBufferfv(GL11.GL_COLOR, 0, new float[] {
            (argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f});
    }
}
