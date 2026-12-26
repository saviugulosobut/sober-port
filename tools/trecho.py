import re

log = open('reports/compile.log', encoding='utf-8', errors='replace').read()
achados = sorted(set(re.findall(r'(src/main/java/\S+?\.java):(\d+): error', log)))[:5]
with open('reports/trecho.txt', 'w', encoding='utf-8') as out:
    for caminho, numero in achados:
        fonte = open(caminho, encoding='utf-8').read().splitlines()
        n = int(numero)
        out.write(f'== {caminho}:{n}\n')
        for i in range(max(0, n - 15), min(len(fonte), n + 8)):
            out.write(f'{i + 1}: {fonte[i]}\n')
