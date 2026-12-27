package dev.sober.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** drawTexture com mistura e cor (ARGB), como no desenho novo da GUI. */
public final class Desenho {
    private Desenho() {
    }

    public static void textura(DrawContext g, Identifier id, int x, int y, float u, float v, int largura, int altura,
                               int texLargura, int texAltura) {
        textura(g, id, x, y, u, v, largura, altura, largura, altura, texLargura, texAltura, -1);
    }

    public static void textura(DrawContext g, Identifier id, int x, int y, float u, float v, int largura, int altura,
                               int texLargura, int texAltura, int cor) {
        textura(g, id, x, y, u, v, largura, altura, largura, altura, texLargura, texAltura, cor);
    }

    public static void textura(DrawContext g, Identifier id, int x, int y, float u, float v, int largura, int altura,
                               int regiaoLargura, int regiaoAltura, int texLargura, int texAltura, int cor) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setShaderColor((cor >> 16 & 255) / 255f, (cor >> 8 & 255) / 255f, (cor & 255) / 255f, (cor >>> 24) / 255f);
        g.drawTexture(id, x, y, largura, altura, u, v, regiaoLargura, regiaoAltura, texLargura, texAltura);
        g.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }
}
