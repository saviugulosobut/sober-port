# class_10799 (pipelines do jogo), formato de vertices e sobras da camada de GPU
import pathlib
import re

raiz = pathlib.Path('src/main/java')
RENDER = 'net.minecraft.client.render.'

for arq in raiz.rglob('*.java'):
    if 'dev/sober/compat' in arq.as_posix():
        continue
    original = f = arq.read_text(encoding='utf-8')

    # desenho 2D: o primeiro argumento (pipeline) sai
    f = re.sub(r'\b(\w+)\.method_2529[013]\(\s*[\w.]+,\s*', r'dev.sober.compat.Desenho.textura(\1, ', f)
    f = re.sub(r'[ \t]*RenderPipeline \w+ = class_10799\.field_56883;\n', '', f)
    f = f.replace('class_10799.field_56875', 'dev.sober.compat.gpu.PipelineCeu.CEU')
    if len(re.findall(r'\bclass_10799\b', f)) == 1:
        f = f.replace('import net.minecraft.class_10799;\n', '')

    if 'dev.sober.compat.gpu' in f:
        f = f.replace('.method_31924()', '.getIndexType()').replace('.method_68274(', '.getBuffer(')
        f = re.sub(r'(getDynamicUniforms\(\)\s*)\.method_71106\(', r'\1.write(', f)
        f = re.sub(r'BufferAllocator\.method_72201\(', 'new BufferAllocator(', f)
        f = f.replace('.getVertexSize()', '.getVertexSizeByte()')
        f = re.sub(r'\.method_1234\(([^;]*)\);', r'.resize(\1, false);', f)

    if arq.name == 'Panorama.java':
        f = f.replace('VertexFormats.field_1575', 'VertexFormats.POSITION_TEXTURE_COLOR')
        f = f.replace('var7.method_71659(), var7.method_75484()',
                      'dev.sober.compat.gpu.Alvo.textura(var7), dev.sober.compat.gpu.Amostrador.de(dev.sober.compat.gpu.FilterMode.LINEAR)')

    if arq.name == 'Format.java' and 'com.mojang.blaze3d.vertex' in f:
        f = f.replace('import com.mojang.blaze3d.vertex.VertexFormat;', f'import {RENDER}VertexFormat;')
        f = f.replace('import com.mojang.blaze3d.vertex.VertexFormatElement;', f'import {RENDER}VertexFormatElement;')
        f = f.replace('import com.mojang.blaze3d.vertex.VertexFormatElement.Type;', f'import {RENDER}VertexFormatElement.ComponentType;')
        f = f.replace('import com.mojang.blaze3d.vertex.VertexFormatElement.Usage;', f'import {RENDER}VertexFormatElement.Usage;')
        f = re.sub(r'\bType\b', 'ComponentType', f)
        f = f.replace('.getVertexSize()', '.getVertexSizeByte()')

    if f != original:
        arq.write_text(f, encoding='utf-8')
