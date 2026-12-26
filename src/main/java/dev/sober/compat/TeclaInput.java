package dev.sober.compat;

import net.minecraft.client.gui.screen.Screen;

/** Substitui KeyInput da 1.21.11. */
public record TeclaInput(int comp_4795, int comp_4796, int comp_4797) {
    /** hasCtrlOrCmd: Screen.hasControlDown ja usa Cmd no macOS. */
    public boolean method_75377() {
        return Screen.hasControlDown();
    }
}
