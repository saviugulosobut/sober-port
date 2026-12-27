package dev.sober.compat.gpu;

import org.lwjgl.opengl.GL11;

public enum DepthTestFunction {
    NO_DEPTH_TEST(GL11.GL_ALWAYS),
    EQUAL_DEPTH_TEST(GL11.GL_EQUAL),
    LEQUAL_DEPTH_TEST(GL11.GL_LEQUAL),
    LESS_DEPTH_TEST(GL11.GL_LESS),
    GREATER_DEPTH_TEST(GL11.GL_GREATER);

    final int gl;

    DepthTestFunction(int gl) {
        this.gl = gl;
    }
}
