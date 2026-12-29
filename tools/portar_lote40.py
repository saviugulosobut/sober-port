"""So relatorio: lista metodos vazios (ou que so devolvem false/null/0) em reports/vazios.md."""
import re
from pathlib import Path

METODO = re.compile(
    r'^[ \t]*(?:(?:public|protected|private|static|final|synchronized)\s+)*'
    r'(?:<[^>]+>\s+)?[\w.$<>\[\], ?]+?\s+(\w+)\s*\(([^(){};]*)\)\s*(?:throws [\w., ]+)?'
    r'\{\s*(return\s+(?:false|null|0|0\.0F?|"")\s*;\s*|return\s*;\s*)?\}', re.M)

saida = []
for arq in sorted(Path('src/main/java').rglob('*.java')):
    s = arq.read_text(encoding='utf-8')
    achados = []
    for m in METODO.finditer(s):
        if m.group(1) in ('if', 'for', 'while', 'switch', 'catch') or ' new ' in m.group(0):
            continue
        corpo = (m.group(3) or '').strip()
        achados.append('%d %s(%d) %s' % (s.count('\n', 0, m.start(1)) + 1, m.group(1),
                       len([p for p in m.group(2).split(',') if p.strip()]), corpo))
    if achados:
        saida.append('- %s: %s' % (str(arq)[len('src/main/java/'):], ' | '.join(achados)))

Path('reports').mkdir(exist_ok=True)
Path('reports/vazios.md').write_text('\n'.join(saida) + '\n', encoding='utf-8')
