package dev.sober.compat;

/** Substitui Click da 1.21.11. */
public record CliqueInput(double comp_4798, double comp_4799, BotaoInput comp_4800) {
    public static CliqueInput de(double x, double y, int botao) {
        return new CliqueInput(x, y, new BotaoInput(botao, BotaoInput.modificadores()));
    }

    public int method_74245() {
        return comp_4800.comp_4801();
    }

    public int comp_4797() {
        return comp_4800.comp_4797();
    }
}
