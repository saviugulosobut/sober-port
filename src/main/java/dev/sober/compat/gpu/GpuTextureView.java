package dev.sober.compat.gpu;

public final class GpuTextureView implements AutoCloseable {
    private final GpuTexture textura;
    private boolean fechada;

    public GpuTextureView(GpuTexture textura) {
        this.textura = textura;
    }

    public GpuTexture texture() {
        return textura;
    }

    public int getWidth(int nivel) {
        return textura.getWidth(nivel);
    }

    public int getHeight(int nivel) {
        return textura.getHeight(nivel);
    }

    public boolean isClosed() {
        return fechada;
    }

    @Override
    public void close() {
        fechada = true;
    }
}
