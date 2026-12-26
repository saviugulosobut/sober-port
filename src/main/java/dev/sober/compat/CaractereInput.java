package dev.sober.compat;

import net.minecraft.util.StringHelper;

/** Substitui CharInput da 1.21.11. */
public record CaractereInput(int comp_4793, int comp_4794) {
    public String method_74226() {
        return Character.toString(comp_4793);
    }

    public boolean method_74227() {
        return comp_4793 > 0xFFFF || StringHelper.isValidChar((char) comp_4793);
    }
}
