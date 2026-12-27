package dev.sober.compat.gpu;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public enum TextureFormat {
    RGBA8(GL11.GL_RGBA8, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE),
    RED8(GL30.GL_R8, GL11.GL_RED, GL11.GL_UNSIGNED_BYTE),
    RED8I(GL30.GL_R8I, GL30.GL_RED_INTEGER, GL11.GL_BYTE),
    DEPTH32(GL30.GL_DEPTH_COMPONENT32F, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT);

    final int interno;
    final int formato;
    final int tipo;

    TextureFormat(int interno, int formato, int tipo) {
        this.interno = interno;
        this.formato = formato;
        this.tipo = tipo;
    }
}
