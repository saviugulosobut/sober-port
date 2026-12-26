package dev.sober.compat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;
import org.joml.Vector2f;

/** Oferece a API 2D da 1.21.11 (Matrix3x2fStack) sobre o MatrixStack da 1.21.1. */
public final class Matriz2D {
    private final MatrixStack stack;

    private Matriz2D(MatrixStack stack) {
        this.stack = stack;
    }

    public static Matriz2D of(DrawContext context) {
        return new Matriz2D(context.getMatrices());
    }

    public Matriz2D pushMatrix() {
        stack.push();
        return this;
    }

    public Matriz2D popMatrix() {
        stack.pop();
        return this;
    }

    public Matriz2D translate(float x, float y) {
        stack.translate(x, y, 0.0F);
        return this;
    }

    public Matriz2D scale(float x, float y) {
        stack.scale(x, y, 1.0F);
        return this;
    }

    public Matriz2D scale(float s) {
        return scale(s, s);
    }

    public Matriz2D rotate(float radians) {
        stack.multiply(RotationAxis.POSITIVE_Z.rotation(radians));
        return this;
    }

    public Matriz2D identity() {
        stack.loadIdentity();
        return this;
    }

    private Matrix4f pose() {
        return stack.peek().getPositionMatrix();
    }

    public float m00() { return pose().m00(); }
    public float m01() { return pose().m01(); }
    public float m10() { return pose().m10(); }
    public float m11() { return pose().m11(); }
    public float m20() { return pose().m30(); }
    public float m21() { return pose().m31(); }

    /** Copia 2D da transformacao atual. */
    public Matrix3x2f copia() {
        return new Matrix3x2f(m00(), m01(), m10(), m11(), m20(), m21());
    }

    public Vector2f transformPosition(float x, float y, Vector2f dest) {
        return copia().transformPosition(x, y, dest);
    }
}
