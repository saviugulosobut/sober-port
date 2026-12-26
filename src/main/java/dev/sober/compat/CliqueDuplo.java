package dev.sober.compat;

/** A 1.21.11 informa clique duplo; na 1.21.1 ele e detectado aqui (250 ms, mesmo botao). */
public final class CliqueDuplo {
    private static long ultimo;
    private static int ultimoBotao = -1;
    private static Object ultimaTela;

    private CliqueDuplo() {
    }

    public static boolean checar(Object tela, int botao) {
        long agora = System.currentTimeMillis();
        boolean duplo = tela == ultimaTela && botao == ultimoBotao && agora - ultimo < 250L;
        ultimaTela = tela;
        ultimoBotao = botao;
        ultimo = agora;
        return duplo;
    }
}
