package dev.sober.compat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;

/** Copia do PlayerInput da versao nova: frente, tras, esquerda, direita, pulo, agachar, correr. */
public record Teclas(
    boolean comp_3159,
    boolean comp_3160,
    boolean comp_3161,
    boolean comp_3162,
    boolean comp_3163,
    boolean comp_3164,
    boolean comp_3165
) {
    public static final Teclas VAZIO = new Teclas(false, false, false, false, false, false, false);

    public static Teclas de(Input i) {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean correr = mc.options != null && mc.options.sprintKey.isPressed();
        return new Teclas(i.pressingForward, i.pressingBack, i.pressingLeft, i.pressingRight, i.jumping, i.sneaking, correr);
    }

    /** Escreve no Input da 1.21.1. Correr nao faz parte dele e e ignorado. */
    public static void aplicar(Input i, Teclas t) {
        boolean mudouDirecao = i.pressingForward != t.comp_3159 || i.pressingBack != t.comp_3160
            || i.pressingLeft != t.comp_3161 || i.pressingRight != t.comp_3162;
        i.pressingForward = t.comp_3159;
        i.pressingBack = t.comp_3160;
        i.pressingLeft = t.comp_3161;
        i.pressingRight = t.comp_3162;
        i.jumping = t.comp_3163;
        i.sneaking = t.comp_3164;
        if (mudouDirecao) {
            MinecraftClient mc = MinecraftClient.getInstance();
            float fator = mc.player != null && mc.player.isInSneakingPose() ? 0.3F : 1.0F;
            i.movementForward = eixo(t.comp_3159, t.comp_3160) * fator;
            i.movementSideways = eixo(t.comp_3161, t.comp_3162) * fator;
        }
    }

    private static float eixo(boolean positivo, boolean negativo) {
        return positivo == negativo ? 0.0F : positivo ? 1.0F : -1.0F;
    }
}
