# Levanta como o codigo usa as matrizes de desenho 2D
import collections
import pathlib
import re

metodos = collections.Counter()
exemplos = {}
declaracoes = collections.Counter()
for arq in pathlib.Path('src/main/java').rglob('*.java'):
    fonte = arq.read_text(encoding='utf-8')
    nomes = set(re.findall(r'Matrix3x2f(?:Stack|c)?\s+(\w+)', fonte))
    for linha in fonte.splitlines():
        achados = re.findall(r'method_51448\(\)\.(\w+)\(', linha)
        for n in nomes:
            achados += re.findall(r'\b%s\.(\w+)\(' % n, linha)
        for m in achados:
            metodos[m] += 1
            exemplos.setdefault(m, linha.strip())
        if 'Matrix3x2f' in linha or re.search(r'method_51448\(\)(?!\.)', linha):
            if not linha.startswith('import'):
                forma = re.sub(r'\bvar\d+\b', 'v', linha.strip())
                declaracoes[forma] += 1

with open('reports/usos.txt', 'w', encoding='utf-8') as out:
    out.write('== metodos\n')
    for m, t in metodos.most_common():
        out.write(f'{t} {m} | {exemplos[m]}\n')
    out.write('== outras linhas\n')
    for d, t in declaracoes.most_common(150):
        out.write(f'{t} {d}\n')
