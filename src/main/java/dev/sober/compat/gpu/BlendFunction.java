package dev.sober.compat.gpu;

import org.lwjgl.opengl.GL11;

public record BlendFunction(int origem, int destino, int origemAlfa, int destinoAlfa) {
    public static final BlendFunction TRANSLUCENT = new BlendFunction(
        GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
    public static final BlendFunction TRANSLUCENT_PREMULTIPLIED_ALPHA = new BlendFunction(
        GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
    public static final BlendFunction LIGHTNING = new BlendFunction(
        GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_SRC_ALPHA, GL11.GL_ONE);
    public static final BlendFunction ADDITIVE = new BlendFunction(
        GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE);
}
