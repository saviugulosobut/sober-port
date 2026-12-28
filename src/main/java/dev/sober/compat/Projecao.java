package dev.sober.compat;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Substitui GameRenderer.project: mundo para coordenadas normalizadas de tela. */
public final class Projecao {
    private static final Matrix4f MATRIZ = new Matrix4f();
    private static boolean pronta;

    static {
        // guarda as matrizes do ultimo frame do mundo; antes disso nada aparece
        WorldRenderEvents.LAST.register(contexto -> {
            MATRIZ.set(contexto.projectionMatrix()).mul(contexto.positionMatrix());
            pronta = true;
        });
    }

    private Projecao() {
    }

    public static Vec3d projetar(Vec3d mundo) {
        if (!pronta) {
            return new Vec3d(0.0, 0.0, 2.0);
        }
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d r = mundo.subtract(camera.getPos());
        Vector3f v = MATRIZ.transformProject(new Vector3f((float) r.x, (float) r.y, (float) r.z));
        return new Vec3d(v.x, v.y, v.z);
    }
}
