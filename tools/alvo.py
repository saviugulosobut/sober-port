# Lista os erros ligados ao que esta sendo portado
import re

ALVO = r'(dusk/(air|light|cord)/\w+|ShaderOverlay|CrispText|SdfText|MenuKit|StreamGlass|Panorama|feather/w|compat/[\w/]+)\.java:\d+: error'

linhas = open('reports/compile.log', encoding='utf-8', errors='replace').read().splitlines()
vistos = []
usos = []
for i, linha in enumerate(linhas):
    if re.search(ALVO, linha):
        texto = '\n'.join([linha[linha.index('src/'):]] + linhas[i + 1:i + 5])
        if texto not in vistos:
            vistos.append(texto)
total = sum(1 for l in linhas if re.search(r'\.java:\d+: error', l))

# todas as linhas de codigo que usam os RenderPipelines do jogo
import pathlib
for arq in pathlib.Path('src/main/java').rglob('*.java'):
    for n, l in enumerate(arq.read_text(encoding='utf-8').splitlines(), 1):
        if 'class_10799.' in l:
            usos.append(f'{arq.as_posix()[14:]}:{n}: {l.strip()[:200]}')

with open('reports/alvo.txt', 'w', encoding='utf-8') as out:
    out.write(f'{len(vistos)} erros no alvo; {total} linhas de erro no log\n\n' + '\n'.join(usos) + '\n\n' + '\n\n'.join(vistos[:90]) + '\n')
