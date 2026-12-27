# Lista os erros ligados ao que esta sendo portado
import re

ALVO = r'(dusk/(air|light|cord)/\w+|ShaderOverlay|CrispText|SdfText|MenuKit|StreamGlass|Panorama|feather/w|compat/[\w/]+)\.java:\d+: error'
# erros que so da para corrigir vendo a linha: tipos genericos perdidos e movimento do jogador
TIPOS = r'error: incompatible types: (Object|inference)|method_1417|method_1433|class_10185'

linhas = open('reports/compile.log', encoding='utf-8', errors='replace').read().splitlines()


def trechos(padrao, depois):
    vistos = []
    for i, linha in enumerate(linhas):
        if 'src/' in linha and re.search(padrao, '\n'.join(linhas[i:i + 4])) and re.search(r'\.java:\d+: error', linha):
            texto = '\n'.join([linha[linha.index('src/'):]] + linhas[i + 1:i + depois])
            if texto not in vistos:
                vistos.append(texto)
    return vistos


total = sum(1 for l in linhas if re.search(r'\.java:\d+: error', l))

# todas as linhas de codigo que usam os RenderPipelines do jogo
import pathlib
usos = []
for arq in pathlib.Path('src/main/java').rglob('*.java'):
    for n, l in enumerate(arq.read_text(encoding='utf-8').splitlines(), 1):
        if 'class_10799.' in l:
            usos.append(f'{arq.as_posix()[14:]}:{n}: {l.strip()[:200]}')

vistos = trechos(ALVO, 5)
with open('reports/alvo.txt', 'w', encoding='utf-8') as out:
    out.write(f'{len(vistos)} erros no alvo; {total} linhas de erro no log\n\n' + '\n'.join(usos) + '\n\n' + '\n\n'.join(vistos[:90]) + '\n')
with open('reports/tipos.txt', 'w', encoding='utf-8') as out:
    out.write('\n'.join(trechos(TIPOS, 3)[:80]) + '\n')
