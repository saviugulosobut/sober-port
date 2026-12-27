package dev.sober.compat.gpu;

import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL31;

public final class GpuDevice {
    public record Compilado(boolean isValid) {
    }

    public CommandEncoder createCommandEncoder() {
        return new CommandEncoder();
    }

    public Compilado precompilePipeline(RenderPipeline pipeline) {
        return new Compilado(Compilador.obter(pipeline).valido());
    }

    public GpuBuffer createBuffer(Supplier<String> nome, int uso, long tamanho) {
        return new GpuBuffer(uso, tamanho);
    }

    public GpuBuffer createBuffer(Supplier<String> nome, int uso, ByteBuffer dados) {
        GpuBuffer buffer = new GpuBuffer(uso, dados.remaining());
        createCommandEncoder().writeToBuffer(buffer.slice(), dados);
        return buffer;
    }

    public GpuTexture createTexture(Supplier<String> nome, int uso, TextureFormat formato, int largura, int altura,
                                    int camadas, int niveis) {
        return GpuTexture.criar(formato, largura, altura, niveis);
    }

    public GpuTexture createTexture(String nome, int uso, TextureFormat formato, int largura, int altura,
                                    int camadas, int niveis) {
        return GpuTexture.criar(formato, largura, altura, niveis);
    }

    public GpuTextureView createTextureView(GpuTexture textura) {
        return new GpuTextureView(textura);
    }

    public Amostrador createSampler(AddressMode u, AddressMode v, FilterMode min, FilterMode mag, int anisotropia,
                                    OptionalDouble lodMaximo) {
        return Amostrador.de(u, v, min, mag, false);
    }

    public int getUniformOffsetAlignment() {
        return GL11.glGetInteger(GL31.GL_UNIFORM_BUFFER_OFFSET_ALIGNMENT);
    }

    public int getMaxSupportedAnisotropy() {
        return 1;
    }
}
