# Etapa 2: levanta como o codigo usa as classes de entrada da 1.21.11
import collections
import pathlib
import re

# Click, KeyInput, CharInput, MouseInput
ALVO = re.compile(r'class_(11905|11908|11909|11910)\b')
formas = collections.Counter()
membros = collections.Counter()
arquivos = collections.Counter()
for arq in pathlib.Path('src/main/java').rglob('*.java'):
    fonte = arq.read_text(encoding='utf-8')
    if not ALVO.search(fonte):
        continue
    nomes = set(re.findall(r'class_(?:11905|11908|11909|11910)\s+(\w+)', fonte))
    for linha in fonte.splitlines():
        if linha.startswith('import'):
            continue
        texto = linha.strip()
        achou = ALVO.search(linha)
        for n in nomes:
            for m in re.findall(r'\b%s\.(\w+)\(' % n, linha):
                membros[m] += 1
                achou = True
            if re.search(r'super\.\w+\([^;]*\b%s\b' % n, linha):
                achou = True
        if achou:
            arquivos[str(arq)] += 1
            formas[re.sub(r'\bvar\d+\b', 'v', texto)] += 1

with open('reports/entrada.txt', 'w', encoding='utf-8') as out:
    for titulo, dados in (('membros', membros), ('arquivos', arquivos), ('linhas', formas)):
        out.write(f'== {titulo}\n')
        for k, t in dados.most_common(90):
            out.write(f'{t} {k}\n')
