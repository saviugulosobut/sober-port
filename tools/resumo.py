import collections
import re

linhas = open('reports/compile.log', encoding='utf-8', errors='replace').read().splitlines()
arquivos = collections.Counter()
simbolos = collections.Counter()
mensagens = collections.Counter()
vistos = set()
for i, linha in enumerate(linhas):
    m = re.search(r'(src/main/java/\S+?\.java):(\d+): error: (.*)', linha)
    if not m:
        continue
    bloco = []
    for prox in linhas[i + 1:i + 6]:
        s = re.match(r'\s+symbol:\s+(.*)', prox)
        if s:
            bloco.append(s.group(1))
            break
    coluna = next((p.find('^') for p in linhas[i + 1:i + 4] if p.strip() == '^'), 0)
    chave = (m.group(1), m.group(2), m.group(3), coluna % 1000 if not bloco else bloco[0])
    if chave in vistos:
        continue
    vistos.add(chave)
    arquivos[m.group(1)] += 1
    mensagens[m.group(3)] += 1
    if bloco:
        simbolos[bloco[0]] += 1

with open('reports/resumo.md', 'w', encoding='utf-8') as out:
    out.write('# Erros de compilacao na 1.21.1\n\n')
    out.write(f'Erros: {sum(arquivos.values())} em {len(arquivos)} arquivos\n')
    for titulo, dados, limite in (('Simbolos ausentes', simbolos, 100), ('Mensagens', mensagens, 40), ('Arquivos', arquivos, 250)):
        out.write(f'\n## {titulo}\n\n')
        for nome, total in dados.most_common(limite):
            out.write(f'- {total}: {nome}\n')
    if not arquivos:
        out.write('\n## Fim do log\n\n```\n' + '\n'.join(linhas[-60:]) + '\n```\n')
