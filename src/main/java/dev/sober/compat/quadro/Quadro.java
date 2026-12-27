package dev.sober.compat.quadro;

/** Substitui o FrameGraphBuilder: cada passo roda na hora, na ordem em que e criado. */
public final class Quadro {
    public static final Quadro IMEDIATO = new Quadro();

    private Quadro() {
    }

    public Passo method_61911(String nome) {
        return new Passo();
    }
}
