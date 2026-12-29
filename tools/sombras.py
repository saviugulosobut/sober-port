"""Confere @Shadow/@Accessor dos mixins e lista membros usados nas correcoes."""
import glob, re, sys
sys.path.insert(0, 'tools')
import alvos_mixin as a

saida = ['', '## @Shadow que nao existem']
for arq in sorted(glob.glob('src/main/java/**/*.java', recursive=True)):
    texto = open(arq, encoding='utf-8').read()
    m = re.search(r'@Mixin\s*\((.*?)\)\s*\n', texto, re.S)
    if not m:
        continue
    imports = {x.split('.')[-1]: x for x in re.findall(r'^import ([\w.]+);', texto, re.M)}
    for s in re.findall(r'([\w.]+)\.class', m[1]):
        p = s.split('.')
        if p[0] not in imports:
            continue
        alvo = re.sub(r'(\.[A-Z]\w*)\.(?=[A-Z])', r'\1$', '.'.join([imports[p[0]]] + p[1:]))
        if not alvo.startswith('net.minecraft'):
            continue
        membros = a.classe(alvo)
        dono = alvo.replace('.', '/')
        nomes = set()
        for x in membros:
            nomes |= {x['n'], x['i'], a.met.get((dono, x['n'], x['id']), x['n'])}
        for d in re.findall(r'@Shadow(?:\s*\([^)]*\))?(?:\s*@\w+(?:\([^)]*\))?)*\s+([^;{=]+)', texto):
            nome = d.split('(')[0].split()[-1]
            if nome not in nomes:
                saida.append('- %s: %s nao existe em %s' % (arq, nome, alvo))
        for nome in re.findall(r'@(?:Accessor|Invoker)\s*\(\s*"([^"]+)"', texto):
            if nome not in nomes and nome != '<init>':
                saida.append('- %s: acessor %s nao existe em %s' % (arq, nome, alvo))

saida += ['', '## RenderTickCounter.Dynamic']
for x in a.classe('net.minecraft.client.render.RenderTickCounter$Dynamic'):
    dono = 'net/minecraft/client/render/RenderTickCounter$Dynamic'
    saida.append('- %s=%s %s' % (a.met.get((dono, x['n'], x['id']), x['n']), x['n'], x['d']))
saida += ['', '## Placar (InGameHud)']
for x in a.classe('net.minecraft.client.gui.hud.InGameHud'):
    usa = sorted({n for _, n, _ in x['refs'] if n in ('drawText', 'getWidth')})
    if usa and ('Scoreboard' in str(x['refs']) or 'SidebarEntry' in str(x['refs']) + x['d']):
        saida.append('- %s %s usa %s' % (x['n'], x['d'], usa))
open('reports/alvos_mixin.md', 'a', encoding='utf-8').write('\n'.join(saida) + '\n')
