package dev.sober.compat;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/** Camadas de desenho no mundo, equivalentes aos RenderPipelines da 1.21.11. */
public final class Camadas extends RenderPhase {
    private Camadas() {
        super("sober", () -> {}, () -> {});
    }

    /** Quads coloridos translucidos, sem culling e sem escrever profundidade. */
    public static RenderLayer cor(String nome, boolean atravessa, boolean ordenar, boolean deslocar) {
        return RenderLayer.of(nome, VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS, 1536, false, ordenar,
            RenderLayer.MultiPhaseParameters.builder()
                .program(new RenderPhase.ShaderProgram(GameRenderer::getPositionColorProgram))
                .transparency(TRANSLUCENT_TRANSPARENCY)
                .cull(DISABLE_CULLING)
                .depthTest(atravessa ? ALWAYS_DEPTH_TEST : LEQUAL_DEPTH_TEST)
                .layering(deslocar ? VIEW_OFFSET_Z_LAYERING : NO_LAYERING)
                .writeMaskState(COLOR_MASK)
                .build(false));
    }

    /** Quads com textura linear; somar = brilho aditivo. */
    public static RenderLayer textura(String nome, Identifier textura, boolean atravessa, boolean somar, boolean ordenar) {
        return RenderLayer.of(nome, VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS, 1536, false, ordenar,
            RenderLayer.MultiPhaseParameters.builder()
                .program(new RenderPhase.ShaderProgram(GameRenderer::getPositionTexColorProgram))
                .texture(new RenderPhase.Texture(textura, true, false))
                .transparency(somar ? LIGHTNING_TRANSPARENCY : TRANSLUCENT_TRANSPARENCY)
                .cull(DISABLE_CULLING)
                .depthTest(atravessa ? ALWAYS_DEPTH_TEST : LEQUAL_DEPTH_TEST)
                .writeMaskState(COLOR_MASK)
                .build(false));
    }
}
