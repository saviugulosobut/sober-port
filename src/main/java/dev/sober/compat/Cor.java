package dev.sober.compat;

/** Funcoes de cor ARGB que a ColorHelper nova tem e a 1.21.1 nao. */
public final class Cor {
    private Cor() {
    }

    public static int alfa(int c) {
        return c >>> 24;
    }

    public static int vermelho(int c) {
        return c >> 16 & 255;
    }

    public static int verde(int c) {
        return c >> 8 & 255;
    }

    public static int azul(int c) {
        return c & 255;
    }

    public static int opaco(int c) {
        return c | 0xFF000000;
    }

    /** Multiplica o alfa pela opacidade. */
    public static int opacidade(int c, float f) {
        int a = Math.max(0, Math.min(255, Math.round(alfa(c) * f)));
        return a << 24 | c & 0xFFFFFF;
    }

    public static int misturar(float k, int de, int para) {
        int saida = 0;
        for (int bit = 0; bit <= 24; bit += 8) {
            int a = de >>> bit & 255;
            int b = para >>> bit & 255;
            saida |= (a + (int) Math.floor(k * (b - a)) & 255) << bit;
        }
        return saida;
    }
}
