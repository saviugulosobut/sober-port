#!/usr/bin/env python3
"""Vidro (StreamGlass e Liquid): quad com pipeline proprio, sem o invoker da 1.21.11."""
import re
from pathlib import Path

J = Path("src/main/java")

novo = J / "dev/sober/compat/Vidro.java"
novo.write_text('''package dev.sober.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.sober.compat.gpu.Alvo;
import dev.sober.compat.gpu.Amostrador;
import dev.sober.compat.gpu.GpuBuffer;
import dev.sober.compat.gpu.GpuBufferSlice;
import dev.sober.compat.gpu.GpuDevice;
import dev.sober.compat.gpu.GpuTextureView;
import dev.sober.compat.gpu.IndicesSequenciais;
import dev.sober.compat.gpu.RenderPass;
import dev.sober.compat.gpu.RenderPipeline;
import dev.sober.compat.gpu.Sistema;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class Vidro {
   private Vidro() {
   }

   public static void desenhar(DrawContext g, RenderPipeline pipeline, GpuTextureView textura, Amostrador amostrador,
         int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int cor) {
      g.draw();
      Matrix4f m = g.getMatrices().peek().getPositionMatrix();
      BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      b.vertex(m, x0, y0, 0.0F).texture(u0, v0).color(cor);
      b.vertex(m, x0, y1, 0.0F).texture(u0, v1).color(cor);
      b.vertex(m, x1, y1, 0.0F).texture(u1, v1).color(cor);
      b.vertex(m, x1, y0, 0.0F).texture(u1, v0).color(cor);

      GpuDevice gpu = Sistema.getDevice();
      try (BuiltBuffer malha = b.end()) {
         GpuBuffer vertices = gpu.createBuffer(() -> "Sober vidro", 40, malha.getBuffer());
         try {
            IndicesSequenciais indices = Sistema.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
            GpuBuffer indice = indices.getBuffer(6);
            GpuBufferSlice transformacoes = Sistema.getDynamicUniforms()
               .write(new Matrix4f(RenderSystem.getModelViewMatrix()), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f());
            try (RenderPass passo = gpu.createCommandEncoder()
                  .createRenderPass(() -> "Sober vidro", Alvo.cor(MinecraftClient.getInstance().getFramebuffer()), OptionalInt.empty())) {
               passo.setPipeline(pipeline);
               Sistema.bindDefaultUniforms(passo);
               passo.setUniform("DynamicTransforms", transformacoes);
               passo.bindTexture("Sampler0", textura, amostrador);
               passo.setVertexBuffer(0, vertices);
               passo.setIndexBuffer(indice, indices.getIndexType());
               passo.drawIndexed(0, 0, 6, 1);
            }
         } finally {
            vertices.close();
         }
      }
   }
}
''')

for nome in ("dusk/StreamGlass.java", "dusk/cord/Liquid.java"):
    p = J / nome
    t = p.read_text()
    t = t.replace("import dusk.cord.input.GlassAccess;\n", "import dev.sober.compat.Vidro;\n")
    t = re.sub(r"\(\(GlassAccess\)g\)\s*\.sober\$glass\(\s*this\.pipe,", "Vidro.desenhar(\n               g,\n               this.pipe,", t)
    p.write_text(t)

(J / "dusk/cord/input/GlassAccess.java").unlink(missing_ok=True)
for m in Path("src/main/resources").glob("*.mixins.json"):
    t = m.read_text()
    if "GlassAccess" in t:
        t = re.sub(r'"(input\.)?GlassAccess"\s*,\s*', "", t)
        t = re.sub(r',\s*"(input\.)?GlassAccess"', "", t)
        m.write_text(t)
