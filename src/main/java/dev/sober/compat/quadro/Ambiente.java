package dev.sober.compat.quadro;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;

/** Atributos de ambiente da versao nova, calculados com a API da 1.21.1. */
public final class Ambiente {
    private Ambiente() {
    }

    /** Cor da neblina em RGB (Integer). */
    public static Object neblina(float delta) {
        float[] cor = RenderSystem.getShaderFogColor();
        return rgb(cor[0], cor[1], cor[2]);
    }

    /** Cor do ceu em RGB (Integer). */
    public static Object ceu(float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Vec3d cor = mc.world.getSkyColor(mc.gameRenderer.getCamera().getPos(), delta);
        return rgb((float) cor.x, (float) cor.y, (float) cor.z);
    }

    /** Angulo do sol em graus (Float). */
    public static Object anguloDoSol(float delta) {
        ClientWorld mundo = MinecraftClient.getInstance().world;
        return mundo.getSkyAngle(delta) * 360.0F;
    }

    /** Luz do ceu, perto de 1 de dia e 0.2 de noite (Float). */
    public static Object luzDoCeu(float delta) {
        return MinecraftClient.getInstance().world.getSkyBrightness(delta);
    }

    private static Integer rgb(float r, float g, float b) {
        return (int) (r * 255.0F) << 16 | (int) (g * 255.0F) << 8 | (int) (b * 255.0F);
    }
}
