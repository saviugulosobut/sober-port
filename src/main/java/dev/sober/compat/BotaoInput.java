package dev.sober.compat;

import net.minecraft.client.gui.screen.Screen;

/** Substitui MouseInput da 1.21.11. */
public record BotaoInput(int comp_4801, int comp_4797) {
    public int method_74245() {
        return comp_4801;
    }

    /** A 1.21.1 nao entrega modificadores nos eventos de mouse. */
    public static int modificadores() {
        return (Screen.hasShiftDown() ? 1 : 0) | (Screen.hasControlDown() ? 2 : 0) | (Screen.hasAltDown() ? 4 : 0);
    }
}
