# Liga os arquivos a camada de GPU (dev/sober/compat/gpu)
import pathlib
import re

GPU = 'dev.sober.compat.gpu.'
raiz = pathlib.Path('src/main/java')
marcas = re.compile(r'com\.mojang\.blaze3d\.(pipeline|buffers|textures|platform\.DepthTestFunction|systems\.(GpuDevice|CommandEncoder|RenderPass|GpuQuery))')
sistema = re.compile(r'\bRenderSystem\.(getDevice|getSamplerCache|getDynamicUniforms|getSequentialBuffer|bindDefaultUniforms|getShaderFog|setShaderFog)\b')
expr = r'((?:\w+(?:\(\))?\.)*\w+(?:\(\))?)'

for arq in raiz.rglob('*.java'):
    if 'dev/sober/compat' in arq.as_posix():
        continue
    f = arq.read_text(encoding='utf-8')
    if not marcas.search(f):
        continue
    f = re.sub(r'import com\.mojang\.blaze3d\.systems\.RenderSystem\.ShapeIndexBuffer;', f'import {GPU}IndicesSequenciais;', f)
    f = re.sub(r'\b(RenderSystem\.)?ShapeIndexBuffer\b', 'IndicesSequenciais', f)
    f = re.sub(r'import com\.mojang\.blaze3d\.pipeline\.RenderPipeline\.(Builder|Snippet);', rf'import {GPU}RenderPipeline.\1;', f)
    f = re.sub(r'com\.mojang\.blaze3d\.(?:pipeline|buffers|textures|platform(?=\.DepthTestFunction)|systems(?=\.(?:GpuDevice|CommandEncoder|RenderPass|GpuQuery)))\.', GPU, f)
    f = f.replace('import net.minecraft.class_12137;', f'import {GPU}Amostrador;').replace('import net.minecraft.class_10789;', f'import {GPU}UniformType;')
    f = re.sub(r'\bclass_12137\b', 'Amostrador', f)
    f = f.replace('class_10789.field_60031', 'UniformType.UNIFORM_BUFFER')
    f = f.replace('com.mojang.blaze3d.vertex.VertexFormat.class_5596', 'net.minecraft.client.render.VertexFormat.DrawMode')
    f = f.replace('import com.mojang.blaze3d.vertex.VertexFormat;', 'import net.minecraft.client.render.VertexFormat;')
    f = f.replace('class_5596.field_27379', 'DrawMode.TRIANGLES').replace('class_5596.field_27382', 'DrawMode.QUADS')
    f = re.sub(r'\bclass_5596\b', 'DrawMode', f)
    f = f.replace('VertexFormats.field_60033', 'null').replace('VertexFormats.field_1585', 'VertexFormats.POSITION_TEXTURE')
    f = re.sub(expr + r'\.method_71639\(\)', rf'{GPU}Alvo.cor(\1)', f)
    f = re.sub(expr + r'\.method_71640\(\)', rf'{GPU}Alvo.profundidade(\1)', f)
    f = re.sub(expr + r'\.method_30277\(\)', rf'{GPU}Alvo.texCor(\1)', f)
    if sistema.search(f):
        f = sistema.sub(r'Sistema.\1', f)
        if f'import {GPU}Sistema;' not in f:
            f = re.sub(r'^(package [\w.]+;\n)', rf'\1\nimport {GPU}Sistema;', f, count=1, flags=re.M)
    arq.write_text(f, encoding='utf-8')
