package dev.sober.compat;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;

/** Copia uma textura para um framebuffer (o blit da 1.21.11). */
public final class Copia {
    private Copia() {
    }

    public static SimpleFramebuffer ajustar(SimpleFramebuffer alvo, int largura, int altura) {
        if (alvo == null) {
            alvo = new SimpleFramebuffer(largura, altura, false, MinecraftClient.IS_SYSTEM_MAC);
            alvo.setTexFilter(GL11.GL_LINEAR);
        } else if (alvo.textureWidth != largura || alvo.textureHeight != altura) {
            alvo.resize(largura, altura, MinecraftClient.IS_SYSTEM_MAC);
            alvo.setTexFilter(GL11.GL_LINEAR);
        }
        return alvo;
    }

    public static void desenhar(int textura, Framebuffer alvo) {
        boolean recorte = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if (recorte) {
            GlStateManager._disableScissorTest();
        }
        alvo.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
        alvo.clear(MinecraftClient.IS_SYSTEM_MAC);
        alvo.beginWrite(true);

        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, 1.0F, 0.0F, 1.0F, -1.0F, 1.0F), VertexSorter.BY_Z);
        Matrix4fStack pilha = RenderSystem.getModelViewStack();
        pilha.pushMatrix();
        pilha.identity();
        RenderSystem.applyModelViewMatrix();

        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.colorMask(true, true, true, false);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, textura);
        BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        b.vertex(0.0F, 0.0F, 0.0F).texture(0.0F, 0.0F).color(-1);
        b.vertex(1.0F, 0.0F, 0.0F).texture(1.0F, 0.0F).color(-1);
        b.vertex(1.0F, 1.0F, 0.0F).texture(1.0F, 1.0F).color(-1);
        b.vertex(0.0F, 1.0F, 0.0F).texture(0.0F, 1.0F).color(-1);
        BufferRenderer.drawWithGlobalProgram(b.end());

        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        pilha.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        MinecraftClient.getInstance().getFramebuffer().beginWrite(true);
        if (recorte) {
            GlStateManager._enableScissorTest();
        }
    }
}
