# Lista compacta dos erros ligados a camada de GPU e ao class_10799
import re

log = open('reports/compile.log', encoding='utf-8', errors='replace').read().splitlines()
cabeca = re.compile(r'(src/main/java/\S+?\.java):(\d+): error: (.*)')
chaves = re.compile(r'class_10799|dev\.sober\.compat\.gpu|VertexFormatElement|method_1234|method_31924|RenderPipeline|Projection')
fontes = {}
vistos = {}
for i, linha in enumerate(log):
    m = cabeca.search(linha)
    if not m:
        continue
    caminho, numero, msg = m.group(1), int(m.group(2)), m.group(3)
    if caminho not in fontes:
        fontes[caminho] = open(caminho, encoding='utf-8').read().splitlines()
    codigo = fontes[caminho][numero - 1].strip()
    simbolo = ''
    for extra in log[i + 1:i + 7]:
        if cabeca.search(extra):
            break
        if 'symbol:' in extra:
            simbolo = ' '.join(extra.split()[1:])
    if chaves.search(codigo + ' ' + simbolo + ' ' + msg):
        vistos[(caminho.replace('src/main/java/', ''), numero, simbolo or msg)] = codigo[:220]

with open('reports/trecho.txt', 'w', encoding='utf-8') as out:
    out.write(f'{len(vistos)} erros\n')
    for (caminho, numero, simbolo), codigo in sorted(vistos.items())[:160]:
        out.write(f'{caminho}:{numero} [{simbolo}] {codigo}\n')
