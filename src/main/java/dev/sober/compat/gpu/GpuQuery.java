package dev.sober.compat.gpu;

import java.util.OptionalLong;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

/** Medicao de tempo de GPU. */
public final class GpuQuery implements AutoCloseable {
    private final int id = GL15.glGenQueries();

    GpuQuery() {
        GL15.glBeginQuery(GL33.GL_TIME_ELAPSED, id);
    }

    void terminar() {
        GL15.glEndQuery(GL33.GL_TIME_ELAPSED);
    }

    public OptionalLong getValue() {
        if (GL15.glGetQueryObjecti(id, GL15.GL_QUERY_RESULT_AVAILABLE) == 0) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(GL33.glGetQueryObjecti64(id, GL15.GL_QUERY_RESULT));
    }

    @Override
    public void close() {
        GL15.glDeleteQueries(id);
    }
}
