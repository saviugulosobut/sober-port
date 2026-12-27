# Levanta o uso da API de GPU da 1.21.11
import collections
import pathlib
import re

CLASSES = ('RenderPipeline', 'RenderSystem', 'GpuDevice', 'CommandEncoder', 'RenderPass', 'GpuBuffer', 'GpuBufferSlice',
           'GpuTexture', 'GpuTextureView', 'GpuQuery', 'Std140Builder', 'Std140SizeCalculator', 'TextureFormat', 'FilterMode',
           'AddressMode', 'DepthTestFunction', 'BlendFunction', 'SourceFactor', 'DestFactor', 'Snippet', 'class_10799', 'class_12137',
           'class_10789', 'class_11219')
imports = collections.Counter()
metodos = collections.Counter()
arquivos = collections.Counter()
linhas = []
vistas = set()
for arq in sorted(pathlib.Path('src/main/java').rglob('*.java')):
    if 'compat' in arq.parts:
        continue
    fonte = arq.read_text(encoding='utf-8')
    usados = re.findall(r'^import (com\.mojang\.blaze3d\.[\w.]+);', fonte, flags=re.M)
    if not usados:
        continue
    imports.update(usados)
    arquivos[str(arq).replace('src/main/java/', '')] = sum(1 for l in fonte.splitlines() if re.search(r'\b(%s)\b' % '|'.join(CLASSES), l))
    # variaveis de cada tipo
    tipos = collections.defaultdict(set)
    for t, n in re.findall(r'\b(%s)(?:\[\])?\s+(\w+)\b' % '|'.join(CLASSES), fonte):
        tipos[n].add(t)
    for n, ts in tipos.items():
        for m in re.findall(r'\b%s(?:\[[^\]]*\])?\.(\w+)\(' % n, fonte):
            metodos['/'.join(sorted(ts)) + '.' + m] += 1
    for c in CLASSES:
        for m in re.findall(r'\b%s\.(\w+)' % c, fonte):
            metodos[c + '.' + m] += 1
    for m in re.findall(r'\.(with\w+|getDevice\(\)\.\w+|getSamplerCache\(\)\.\w+|put\w+)\(', fonte):
        metodos['encadeado.' + m] += 1
    # linhas com uso, para acertar as assinaturas (sem repetir)
    marcas = [r'\b(%s)\b' % '|'.join(CLASSES), r'\.put(Vec|IVec|Mat|Float|Int)\w*\(',
              r'method_(71639|71640|30277|75294|75293|75756|61929|61933|61911|71156|63512)\b']
    if tipos:
        marcas.append(r'\b(%s)\b(\[[^\]]*\])?\.\w+\(' % '|'.join(tipos))
    marca = re.compile('|'.join(marcas))
    achadas = []
    for n, l in enumerate(fonte.splitlines(), 1):
        s = l.strip()
        if s.startswith('import ') or not marca.search(s) or s in vistas:
            continue
        vistas.add(s)
        achadas.append(f'{n} {s}')
    if achadas and arq.name != 'Pipelines.java':
        linhas.append('== ' + str(arq).replace('src/main/java/', ''))
        linhas.extend(achadas)

with open('reports/gpu.txt', 'w', encoding='utf-8') as out:
    for titulo, dados, lim in (('metodos', metodos, 170), ('imports', imports, 60), ('arquivos (linhas com GPU)', arquivos, 60)):
        out.write(f'== {titulo}\n')
        for k, t in dados.most_common(lim):
            out.write(f'{t} {k}\n')

pathlib.Path('reports/gpu_linhas.txt').write_text('\n'.join(linhas) + '\n', encoding='utf-8')
