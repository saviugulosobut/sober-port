package dev.sober.compat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/** Registra os shaders do Sober no formato da 1.21.1. */
public final class Sombreadores implements ClientModInitializer {
    private static ShaderProgram sdf;
    private static ShaderProgram sdfTexto;
    private static ShaderProgram vidro;
    private static ShaderProgram vidroDenso;

    public static ShaderProgram sdf() {
        return sdf;
    }

    public static ShaderProgram sdfTexto() {
        return sdfTexto;
    }

    public static ShaderProgram vidro() {
        return vidro;
    }

    public static ShaderProgram vidroDenso() {
        return vidroDenso;
    }

    @Override
    public void onInitializeClient() {
        CoreShaderRegistrationCallback.EVENT.register(context -> {
            context.register(Identifier.of("sober", "sdf_shape"), VertexFormats.POSITION_TEXTURE_COLOR, p -> sdf = p);
            context.register(Identifier.of("sober", "sdf_text"), VertexFormats.POSITION_TEXTURE_COLOR, p -> sdfTexto = p);
            context.register(Identifier.of("sober", "liquid_glass"), VertexFormats.POSITION_TEXTURE_COLOR, p -> vidro = p);
            context.register(Identifier.of("sober", "liquid_glass_dense"), VertexFormats.POSITION_TEXTURE_COLOR, p -> vidroDenso = p);
        });
    }
}
