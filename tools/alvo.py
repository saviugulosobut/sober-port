# Lista os erros ligados ao que esta sendo portado
import re

linhas = open('reports/compile.log', encoding='utf-8', errors='replace').read().splitlines()
vistos = []
for i, linha in enumerate(linhas):
    if not re.search(r'\.java:\d+: error', linha):
        continue
    texto = '\n'.join([linha[linha.index('src/'):]] + linhas[i + 1:i + 5])
    if re.search(r'(Render3D|compat/\w+)\.java|WorldRender|HudElement|HudRender|EndMain|worldState|StreamHud::|DeltaTracker', '\n'.join(texto.split('\n')[:4])):
        if texto not in vistos:
            vistos.append(texto)
with open('reports/alvo.txt', 'w', encoding='utf-8') as out:
    out.write(f'{len(vistos)} erros\n\n' + '\n\n'.join(vistos[:30]) + '\n')
