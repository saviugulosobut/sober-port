package dev.sober.compat.gpu;

import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/** Substitui o pipeline do jogo usado pelo ceu (Panorama). */
public final class PipelineCeu {
    public static final RenderPipeline CEU = RenderPipeline.builder()
        .withLocation(Identifier.of("sober", "pipeline/ceu"))
        .withVertexShader(Identifier.of("sober", "core/ceu"))
        .withFragmentShader(Identifier.of("sober", "core/ceu"))
        .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
        .withUniform("Projection", UniformType.UNIFORM_BUFFER)
        .withSampler("Sampler0")
        .withBlend(BlendFunction.TRANSLUCENT)
        .withDepthWrite(false)
        .withCull(false)
        .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
        .build();

    private PipelineCeu() {
    }
}
