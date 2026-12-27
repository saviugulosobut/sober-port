package dev.sober.compat.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL31;

/** Compila os shaders no formato novo (blocos uniformes e #moj_import). */
final class Compilador {
    record Programa(int id, Map<String, Integer> blocos, Map<String, Integer> unidades) {
        boolean valido() {
            return id != 0;
        }
    }

    private static final Map<RenderPipeline, Programa> CACHE = new IdentityHashMap<>();
    private static final Pattern IMPORT = Pattern.compile("^\\s*#moj_import\\s*<([^>]+)>.*$");

    private static final String SCREENQUAD = """
        #version 330
        out vec2 texCoord;
        void main() {
            vec2 uv = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
            gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0);
            texCoord = uv;
        }
        """;

    private static final Map<String, String> DO_JOGO = Map.of(
        "minecraft:dynamictransforms.glsl", """
            layout(std140) uniform DynamicTransforms {
                mat4 ModelViewMat;
                vec4 ColorModulator;
                vec3 ModelOffset;
                mat4 TextureMat;
            };
            """,
        "minecraft:projection.glsl", """
            layout(std140) uniform Projection {
                mat4 ProjMat;
            };
            vec4 projection_from_position(vec4 position) {
                vec4 p = position * 0.5;
                p.xy = vec2(p.x + p.w, p.y + p.w);
                p.zw = position.zw;
                return p;
            }
            """,
        "minecraft:fog.glsl", """
            layout(std140) uniform Fog {
                vec4 FogColor;
                float FogEnvironmentalStart;
                float FogEnvironmentalEnd;
                float FogRenderDistanceStart;
                float FogRenderDistanceEnd;
                float FogSkyEnd;
                float FogCloudsEnd;
            };
            float linear_fog_value(float vertexDistance, float fogStart, float fogEnd) {
                if (vertexDistance <= fogStart) return 0.0;
                if (vertexDistance >= fogEnd) return 1.0;
                return (vertexDistance - fogStart) / (fogEnd - fogStart);
            }
            float total_fog_value(float sphericalDistance, float cylindricalDistance, float environmentalStart,
                    float environmentalEnd, float renderDistanceStart, float renderDistanceEnd) {
                return max(linear_fog_value(sphericalDistance, environmentalStart, environmentalEnd),
                    linear_fog_value(cylindricalDistance, renderDistanceStart, renderDistanceEnd));
            }
            vec4 apply_fog(vec4 inColor, float sphericalDistance, float cylindricalDistance, float environmentalStart,
                    float environmentalEnd, float renderDistanceStart, float renderDistanceEnd, vec4 fogColor) {
                float fog = total_fog_value(sphericalDistance, cylindricalDistance, environmentalStart,
                    environmentalEnd, renderDistanceStart, renderDistanceEnd);
                return vec4(mix(inColor.rgb, fogColor.rgb, fog * fogColor.a), inColor.a);
            }
            float fog_spherical_distance(vec3 pos) {
                return length(pos);
            }
            float fog_cylindrical_distance(vec3 pos) {
                return max(length(pos.xz), abs(pos.y));
            }
            """);

    private Compilador() {
    }

    static Programa obter(RenderPipeline p) {
        return CACHE.computeIfAbsent(p, Compilador::compilar);
    }

    private static Programa compilar(RenderPipeline p) {
        int vs = 0;
        int fs = 0;
        int prog = 0;
        try {
            vs = etapa(GL20.GL_VERTEX_SHADER, fonte(p.vertice, ".vsh", p.defines));
            fs = etapa(GL20.GL_FRAGMENT_SHADER, fonte(p.fragmento, ".fsh", p.defines));
            prog = GL20.glCreateProgram();
            GL20.glAttachShader(prog, vs);
            GL20.glAttachShader(prog, fs);
            if (p.formato != null) {
                List<String> nomes = p.formato.getAttributeNames();
                for (int i = 0; i < nomes.size(); i++) {
                    GL20.glBindAttribLocation(prog, i, nomes.get(i));
                }
            }
            GL20.glLinkProgram(prog);
            if (GL20.glGetProgrami(prog, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
                throw new IllegalStateException(GL20.glGetProgramInfoLog(prog, 32768));
            }
            Map<String, Integer> blocos = new HashMap<>();
            for (String nome : p.uniformes) {
                int indice = GL31.glGetUniformBlockIndex(prog, nome);
                if (indice != GL31.GL_INVALID_INDEX) {
                    int ponto = blocos.size();
                    GL31.glUniformBlockBinding(prog, indice, ponto);
                    blocos.put(nome, ponto);
                }
            }
            Map<String, Integer> unidades = new HashMap<>();
            int anterior = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
            GlStateManager._glUseProgram(prog);
            for (String nome : p.amostradores) {
                int unidade = unidades.size();
                int local = GL20.glGetUniformLocation(prog, nome);
                if (local >= 0) {
                    GL20.glUniform1i(local, unidade);
                }
                unidades.put(nome, unidade);
            }
            GlStateManager._glUseProgram(anterior);
            return new Programa(prog, blocos, unidades);
        } catch (IOException | RuntimeException erro) {
            System.err.println("Sober: falha no shader " + p.local + ": " + erro.getMessage());
            if (prog != 0) {
                GL20.glDeleteProgram(prog);
            }
            return new Programa(0, Map.of(), Map.of());
        } finally {
            if (vs != 0) {
                GL20.glDeleteShader(vs);
            }
            if (fs != 0) {
                GL20.glDeleteShader(fs);
            }
        }
    }

    private static int etapa(int tipo, String codigo) {
        int id = GL20.glCreateShader(tipo);
        GL20.glShaderSource(id, codigo);
        GL20.glCompileShader(id);
        if (GL20.glGetShaderi(id, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            String log = GL20.glGetShaderInfoLog(id, 32768);
            GL20.glDeleteShader(id);
            throw new IllegalStateException(log);
        }
        return id;
    }

    private static String fonte(Identifier id, String extensao, Map<String, String> defines) throws IOException {
        String codigo = id.getNamespace().equals("minecraft") && id.getPath().equals("core/screenquad")
            ? SCREENQUAD
            : ler(Identifier.of(id.getNamespace(), "shaders/" + id.getPath() + extensao));
        StringBuilder saida = new StringBuilder();
        Set<String> vistos = new HashSet<>();
        for (String linha : codigo.split("\\R")) {
            expandir(linha, saida, vistos);
            if (linha.startsWith("#version")) {
                defines.forEach((nome, valor) -> saida.append("#define ").append(nome).append(' ').append(valor).append('\n'));
            }
        }
        return saida.toString();
    }

    private static void expandir(String linha, StringBuilder saida, Set<String> vistos) throws IOException {
        Matcher m = IMPORT.matcher(linha);
        if (!m.matches()) {
            saida.append(linha).append('\n');
            return;
        }
        String nome = m.group(1).contains(":") ? m.group(1) : "minecraft:" + m.group(1);
        if (!vistos.add(nome)) {
            return;
        }
        String texto = DO_JOGO.get(nome);
        if (texto == null) {
            Identifier id = Identifier.of(nome);
            texto = ler(Identifier.of(id.getNamespace(), "shaders/include/" + id.getPath()));
        }
        for (String interna : texto.split("\\R")) {
            if (!interna.startsWith("#version")) {
                expandir(interna, saida, vistos);
            }
        }
    }

    private static String ler(Identifier id) throws IOException {
        var recurso = MinecraftClient.getInstance().getResourceManager().getResource(id)
            .orElseThrow(() -> new IOException("Recurso ausente: " + id));
        try (InputStream in = recurso.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
