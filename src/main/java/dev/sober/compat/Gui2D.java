package dev.sober.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

/** Desenho 2D imediato, no lugar do GUI_TEXTURED da 1.21.11. */
public final class Gui2D {
    private Gui2D() {
    }

    public static BufferBuilder iniciarTextura(DrawContext context, Identifier textura) {
        context.draw();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, textura);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
    }

    public static BufferBuilder iniciarCor(DrawContext context) {
        context.draw();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
    }

    public static void terminar(BufferBuilder buffer) {
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }

    public static void textura(DrawContext context, Identifier id, int x, int y, float u, float v, int w, int h,
                               int rw, int rh, int tw, int th, int argb) {
        Matrix4f m = context.getMatrices().peek().getPositionMatrix();
        float u0 = u / tw;
        float v0 = v / th;
        float u1 = (u + rw) / tw;
        float v1 = (v + rh) / th;
        BufferBuilder b = iniciarTextura(context, id);
        b.vertex(m, x, y, 0.0F).texture(u0, v0).color(argb);
        b.vertex(m, x, y + h, 0.0F).texture(u0, v1).color(argb);
        b.vertex(m, x + w, y + h, 0.0F).texture(u1, v1).color(argb);
        b.vertex(m, x + w, y, 0.0F).texture(u1, v0).color(argb);
        terminar(b);
    }

    public static void textura(DrawContext context, Identifier id, int x, int y, float u, float v, int w, int h,
                               int rw, int rh, int tw, int th) {
        textura(context, id, x, y, u, v, w, h, rw, rh, tw, th, -1);
    }

    public static void textura(DrawContext context, Identifier id, int x, int y, float u, float v, int w, int h,
                               int tw, int th, int argb) {
        textura(context, id, x, y, u, v, w, h, w, h, tw, th, argb);
    }

    public static void textura(DrawContext context, Identifier id, int x, int y, float u, float v, int w, int h,
                               int tw, int th) {
        textura(context, id, x, y, u, v, w, h, w, h, tw, th, -1);
    }
}
