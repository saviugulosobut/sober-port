package dev.sober.compat;

import net.minecraft.client.texture.NativeImage;

/** A 1.21.1 guarda pixels em ABGR; a 1.21.11 expoe ARGB. */
public final class Imagem {
    private Imagem() {
    }

    public static int lerArgb(NativeImage imagem, int x, int y) {
        return trocar(imagem.getColor(x, y));
    }

    public static void gravarArgb(NativeImage imagem, int x, int y, int argb) {
        imagem.setColor(x, y, trocar(argb));
    }

    private static int trocar(int c) {
        return c & 0xFF00FF00 | (c & 0x00FF0000) >>> 16 | (c & 0x000000FF) << 16;
    }
}
