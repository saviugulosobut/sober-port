# Lista os erros dos arquivos que estao sendo portados
import re

linhas = open('reports/compile.log', encoding='utf-8', errors='replace').read().splitlines()
vistos = []
for i, linha in enumerate(linhas):
    if re.search(r'(Render3D|compat/\w+)\.java:\d+: error', linha):
        texto = '\n'.join([linha[linha.index('src/'):]] + linhas[i + 1:i + 5])
        if texto not in vistos:
            vistos.append(texto)
with open('reports/alvo.txt', 'w', encoding='utf-8') as out:
    out.write(f'{len(vistos)} erros\n\n' + '\n\n'.join(vistos[:40]) + '\n')
