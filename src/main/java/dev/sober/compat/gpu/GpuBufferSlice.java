package dev.sober.compat.gpu;

public record GpuBufferSlice(GpuBuffer buffer, long offset, long length) {
    public GpuBufferSlice slice(long inicio, long comprimento) {
        return new GpuBufferSlice(buffer, offset + inicio, comprimento);
    }
}
