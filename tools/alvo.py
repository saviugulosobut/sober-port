# Lista os erros ligados ao que esta sendo portado
import re

linhas = open('reports/compile.log', encoding='utf-8', errors='replace').read().splitlines()
vistos = []
for i, linha in enumerate(linhas):
    if re.search(r'(Backdrop|Render3D|Smooth|GuiBatch|GuiQuads|compat/[\w/]+)\.java:\d+: error', linha):
        texto = '\n'.join([linha[linha.index('src/'):]] + linhas[i + 1:i + 5])
        if texto not in vistos:
            vistos.append(texto)
total = sum(1 for l in linhas if re.search(r'\.java:\d+: error', l))
with open('reports/alvo.txt', 'w', encoding='utf-8') as out:
    out.write(f'{len(vistos)} erros no alvo; {total} linhas de erro no log\n\n' + '\n\n'.join(vistos[:30]) + '\n')
