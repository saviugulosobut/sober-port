package dev.sober.compat.gpu;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.Identifier;

/** Descricao de um pipeline. Nao faz chamadas de GL. */
public final class RenderPipeline {
    final Identifier local;
    final Identifier vertice;
    final Identifier fragmento;
    final Map<String, String> defines;
    final List<String> uniformes;
    final List<String> amostradores;
    final BlendFunction mistura;
    final DepthTestFunction teste;
    final boolean escreveProfundidade;
    final boolean cull;
    final boolean cor;
    final boolean alfa;
    final float biasFator;
    final float biasUnidades;
    final VertexFormat formato;
    final VertexFormat.DrawMode modo;

    private RenderPipeline(Builder b) {
        local = b.local;
        vertice = b.vertice;
        fragmento = b.fragmento;
        defines = new LinkedHashMap<>(b.defines);
        uniformes = List.copyOf(b.uniformes);
        amostradores = List.copyOf(b.amostradores);
        mistura = b.mistura;
        teste = b.teste;
        escreveProfundidade = b.escreveProfundidade;
        cull = b.cull;
        cor = b.cor;
        alfa = b.alfa;
        biasFator = b.biasFator;
        biasUnidades = b.biasUnidades;
        formato = b.formato;
        modo = b.modo;
    }

    public static Builder builder(Snippet... partes) {
        Builder b = new Builder();
        for (Snippet parte : partes) {
            parte.passos().forEach(passo -> passo.accept(b));
        }
        return b;
    }

    public Identifier getLocation() {
        return local;
    }

    public VertexFormat getVertexFormat() {
        return formato;
    }

    public record Snippet(List<Consumer<Builder>> passos) {
    }

    public static final class Builder {
        private final List<Consumer<Builder>> passos = new ArrayList<>();
        private Identifier local;
        private Identifier vertice;
        private Identifier fragmento;
        private final Map<String, String> defines = new LinkedHashMap<>();
        private final List<String> uniformes = new ArrayList<>();
        private final List<String> amostradores = new ArrayList<>();
        private BlendFunction mistura;
        private DepthTestFunction teste = DepthTestFunction.LEQUAL_DEPTH_TEST;
        private boolean escreveProfundidade = true;
        private boolean cull = true;
        private boolean cor = true;
        private boolean alfa = true;
        private float biasFator;
        private float biasUnidades;
        private VertexFormat formato;
        private VertexFormat.DrawMode modo = VertexFormat.DrawMode.TRIANGLES;

        private Builder passo(Consumer<Builder> passo) {
            passos.add(passo);
            passo.accept(this);
            return this;
        }

        public Builder withLocation(Identifier id) {
            return passo(b -> b.local = id);
        }

        public Builder withLocation(String id) {
            return withLocation(Identifier.of(id));
        }

        public Builder withVertexShader(Identifier id) {
            return passo(b -> b.vertice = id);
        }

        public Builder withVertexShader(String id) {
            return withVertexShader(Identifier.of(id));
        }

        public Builder withFragmentShader(Identifier id) {
            return passo(b -> b.fragmento = id);
        }

        public Builder withFragmentShader(String id) {
            return withFragmentShader(Identifier.of(id));
        }

        public Builder withShaderDefine(String nome) {
            return passo(b -> b.defines.put(nome, ""));
        }

        public Builder withShaderDefine(String nome, int valor) {
            return passo(b -> b.defines.put(nome, Integer.toString(valor)));
        }

        public Builder withShaderDefine(String nome, float valor) {
            return passo(b -> b.defines.put(nome, Float.toString(valor)));
        }

        public Builder withUniform(String nome, UniformType tipo) {
            return passo(b -> b.uniformes.add(nome));
        }

        public Builder withSampler(String nome) {
            return passo(b -> b.amostradores.add(nome));
        }

        public Builder withBlend(BlendFunction f) {
            return passo(b -> b.mistura = f);
        }

        public Builder withoutBlend() {
            return passo(b -> b.mistura = null);
        }

        public Builder withDepthTestFunction(DepthTestFunction f) {
            return passo(b -> b.teste = f);
        }

        public Builder withDepthWrite(boolean v) {
            return passo(b -> b.escreveProfundidade = v);
        }

        public Builder withCull(boolean v) {
            return passo(b -> b.cull = v);
        }

        public Builder withColorWrite(boolean v) {
            return withColorWrite(v, v);
        }

        public Builder withColorWrite(boolean rgb, boolean a) {
            return passo(b -> {
                b.cor = rgb;
                b.alfa = a;
            });
        }

        public Builder withDepthBias(float fator, float unidades) {
            return passo(b -> {
                b.biasFator = fator;
                b.biasUnidades = unidades;
            });
        }

        public Builder withVertexFormat(VertexFormat f, VertexFormat.DrawMode m) {
            return passo(b -> {
                b.formato = f;
                b.modo = m;
            });
        }

        public Snippet buildSnippet() {
            return new Snippet(List.copyOf(passos));
        }

        public RenderPipeline build() {
            if (local == null || vertice == null || fragmento == null) {
                throw new IllegalStateException("Pipeline incompleto: " + local);
            }
            return new RenderPipeline(this);
        }
    }
}
