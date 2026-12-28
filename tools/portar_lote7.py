#!/usr/bin/env python3
"""GlyphCanvas sem os gizmos da versao nova: desenha os quads direto."""
import re

CAMINHO = 'src/main/java/dev/sober/util/glyph/GlyphCanvas.java'

SUBMIT = '''public void submit(boolean onTop) {
      if (this.quads != 0 || this.lines != 0) {
         double pixel = dev.sober.util.FoglessLines.pixelScale(net.minecraft.client.MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false));
         double[] l = this.linePos;
         for (int i = 0; i < this.lines; i++) {
            int p = i * 6;
            this.ribbon(l[p], l[p + 1], l[p + 2], l[p + 3], l[p + 4], l[p + 5], this.lineColor[i], this.lineWidth[i], pixel);
         }
         this.lines = 0;
         dev.sober.util.ShaderOverlay.draw(() -> this.desenhar(onTop));
      }
   }

   '''

DESENHAR = '''private void desenhar(boolean onTop) {
      if (this.quads == 0) {
         return;
      }
      net.minecraft.client.render.BufferBuilder b = new net.minecraft.client.render.BufferBuilder(
         ALOCADOR, net.minecraft.client.render.VertexFormat.DrawMode.QUADS, net.minecraft.client.render.VertexFormats.POSITION_COLOR);
      Vec3d cam = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
      double[] q = this.quadPos;
      for (int i = 0; i < this.quads; i++) {
         for (int v = 0; v < 4; v++) {
            int p = i * 12 + v * 3;
            b.vertex((float)(q[p] - cam.x), (float)(q[p + 1] - cam.y), (float)(q[p + 2] - cam.z)).color(this.quadColor[i]);
         }
      }
      net.minecraft.client.render.BuiltBuffer pronto = b.endNullable();
      if (pronto == null) {
         return;
      }
      com.mojang.blaze3d.systems.RenderSystem.enableBlend();
      com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
      com.mojang.blaze3d.systems.RenderSystem.disableCull();
      com.mojang.blaze3d.systems.RenderSystem.depthMask(false);
      if (onTop) {
         com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
      } else {
         com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
      }
      com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.render.GameRenderer::getPositionColorProgram);
      net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(pronto);
      com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
      com.mojang.blaze3d.systems.RenderSystem.depthMask(true);
      com.mojang.blaze3d.systems.RenderSystem.enableCull();
      com.mojang.blaze3d.systems.RenderSystem.disableBlend();
   }

   '''

with open(CAMINHO, encoding='utf-8') as f:
    texto = f.read()

if 'class_12175' in texto:
    texto = re.sub(r'import net\.minecraft\.class_121\d\d;\n', '', texto)
    texto = texto.replace(' implements class_12175', '')
    texto = re.sub(r'public void submit\(boolean onTop\).*?(?=public double camX\(\))', lambda m: SUBMIT, texto, flags=re.S)
    texto = re.sub(r'public void method_75531\(.*?(?=private boolean reserveQuad)', lambda m: DESENHAR, texto, flags=re.S)
    texto = re.sub(r'   private final Vec3d\[\] vertices = new Vec3d\[512\];\n',
                   '   private static final net.minecraft.client.util.BufferAllocator ALOCADOR = new net.minecraft.client.util.BufferAllocator(65536);\n', texto)
    with open(CAMINHO, 'w', encoding='utf-8') as f:
        f.write(texto)
