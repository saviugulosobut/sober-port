# Levanta os usos dos eventos de desenho no mundo
import pathlib
import re

with open('reports/eventos.txt', 'w', encoding='utf-8') as out:
    for arq in sorted(pathlib.Path('src/main/java').rglob('*.java')):
        linhas = arq.read_text(encoding='utf-8').splitlines()
        if not any('WorldRender' in l for l in linhas):
            continue
        out.write(f'== {arq}\n')
        mostrar = set()
        for i, l in enumerate(linhas):
            if 'WorldRender' not in l:
                continue
            mostrar.add(i)
            if 'WorldRenderContext ' in l and l.rstrip().endswith('{'):
                nivel = 0
                for j in range(i, min(len(linhas), i + 40)):
                    nivel += linhas[j].count('{') - linhas[j].count('}')
                    mostrar.add(j)
                    if nivel <= 0:
                        break
            elif 'WorldRenderEvents.' in l:
                mostrar.update(range(i, min(len(linhas), i + 3)))
        for i in sorted(mostrar):
            out.write(f'{i + 1}: {linhas[i].strip()}\n')
