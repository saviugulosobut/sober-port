import collections
import re

linhas = open('reports/compile.log', encoding='utf-8', errors='replace').read().splitlines()
arquivos = collections.Counter()
simbolos = collections.Counter()
mensagens = collections.Counter()
for i, linha in enumerate(linhas):
    m = re.search(r'decompiled/(\S+?\.java):\d+: error: (.*)', linha)
    if not m:
        continue
    arquivos[m.group(1)] += 1
    mensagens[m.group(2)] += 1
    for prox in linhas[i + 1:i + 6]:
        s = re.match(r'\s+symbol:\s+(.*)', prox)
        if s:
            simbolos[s.group(1)] += 1
            break

with open('reports/resumo.md', 'w', encoding='utf-8') as out:
    out.write('# Fase 2: erros de compilacao na 1.21.1\n\n')
    out.write(f'Erros: {sum(arquivos.values())} em {len(arquivos)} arquivos\n')
    for titulo, dados, limite in (('Simbolos ausentes', simbolos, 120), ('Mensagens', mensagens, 40), ('Arquivos', arquivos, 400)):
        out.write(f'\n## {titulo}\n\n')
        for nome, total in dados.most_common(limite):
            out.write(f'- {total}: {nome}\n')
    if not arquivos:
        out.write('\n## Fim do log\n\n```\n' + '\n'.join(linhas[-60:]) + '\n```\n')
