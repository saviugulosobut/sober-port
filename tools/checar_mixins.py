#!/usr/bin/env python3
"""Lista nomes intermediary (class_/method_/field_) usados no codigo que nao existem na 1.21.1.

O javac nao valida alvos de mixin escritos em texto. Aqui so da para pegar nomes
inexistentes: um nome que existe mas pertence a outra classe passa.
"""
import glob
import os
import re

NOME = re.compile(r'\b(?:class|method|field)_\d+\b')

mapas = []
for base in (os.path.expanduser('~/.gradle/caches/fabric-loom'), '.gradle/loom-cache'):
    for caminho in glob.glob(base + '/**/*.tiny', recursive=True):
        if '1.21.1' in caminho and '1.21.11' not in caminho:
            mapas.append(caminho)

validos = set()
for caminho in mapas:
    with open(caminho, encoding='utf-8', errors='ignore') as f:
        validos.update(NOME.findall(f.read()))

saida = ['# Nomes que nao existem na 1.21.1', '']
if not validos:
    saida.append('NAO VERIFICADO: nenhum mapeamento .tiny da 1.21.1 encontrado no cache do Loom.')
else:
    mixins, outros, nano = [], [], []
    for raiz in ('src/main/java', 'src/main/resources'):
        for pasta, _, arquivos in os.walk(raiz):
            for nome in sorted(arquivos):
                if not nome.endswith(('.java', '.json', '.accesswidener')):
                    continue
                caminho = os.path.join(pasta, nome)
                with open(caminho, encoding='utf-8', errors='ignore') as f:
                    texto = f.read()
                if 'org.lwjgl.nanovg' in texto:
                    nano.append(caminho)
                ruins = sorted(set(NOME.findall(texto)) - validos)
                if ruins:
                    linha = '- %s: %s' % (caminho, ', '.join(ruins))
                    (mixins if '@Mixin' in texto else outros).append(linha)
    saida += ['## Mixins (%d arquivos)' % len(mixins), ''] + mixins
    saida += ['', '## Outros (%d arquivos)' % len(outros), ''] + outros
    saida += ['', '## Usam NanoVG (nao vem no jogo; precisa de natives para Android)', '']
    saida += ['- ' + c for c in nano]

os.makedirs('reports', exist_ok=True)
with open('reports/mixins.md', 'w', encoding='utf-8') as f:
    f.write('\n'.join(saida) + '\n')
