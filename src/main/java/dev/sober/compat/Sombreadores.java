package dev.sober.compat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/** Registra os shaders do Sober no formato da 1.21.1. */
public final class Sombreadores implements ClientModInitializer {
    private static ShaderProgram sdf;

    public static ShaderProgram sdf() {
        return sdf;
    }

    @Override
    public void onInitializeClient() {
        CoreShaderRegistrationCallback.EVENT.register(context -> context.register(
            Identifier.of("sober", "sdf_shape"), VertexFormats.POSITION_TEXTURE_COLOR, programa -> sdf = programa));
    }
}
