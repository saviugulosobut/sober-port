#!/usr/bin/env python3
"""Confere method= e @At(target=) dos mixins no jar da 1.21.1 (javap + mapeamento Yarn).
Tambem passa o access widener de intermediary para named."""
import glob, os, re, subprocess

bases = [os.path.expanduser('~/.gradle/caches/fabric-loom'), '.gradle/loom-cache']
def achar(ext):
    return [p for b in bases for p in glob.glob(b + '/**/*.' + ext, recursive=True)
            if '1.21.1' in p and '1.21.11' not in p]

cls, met = {}, {}
for mapa in achar('tiny'):
    linhas = open(mapa, encoding='utf-8').read().split('\n')
    ns = linhas[0].split('\t')[3:]
    if 'named' not in ns or 'intermediary' not in ns:
        continue
    i, n = ns.index('intermediary'), ns.index('named')
    primeiro = {}
    for l in linhas:
        p = l.split('\t')
        if p[0] == 'c':
            cls[p[1 + n]] = p[1 + i]
            primeiro[p[1]] = p[1 + i]
    dono = None
    for l in linhas:
        p = l.split('\t')
        if p[0] == 'c':
            dono = p[1 + n]
        elif len(p) > 3 and p[0] == '' and p[1] in ('m', 'f'):
            desc = re.sub(r'L([^;]+);', lambda m: 'L%s;' % primeiro.get(m[1], m[1]), p[2])
            met[(dono, p[3 + n], desc)] = p[3 + i]
    break

aw = 'src/main/resources/soberclient.accesswidener'
t = open(aw, encoding='utf-8').read()
if cls and 'intermediary' in t.split('\n')[0]:
    volta = {v: k for k, v in cls.items()}
    t = t.replace('intermediary', 'named', 1)
    t = re.sub(r'net/minecraft/class_[\w$]+', lambda m: volta.get(m[0], m[0]), t)
    open(aw, 'w', encoding='utf-8').write(t)

jar = next((j for j in achar('jar') if 'minecraft' in os.path.basename(j)
            and 'yarn' in j and 'sources' not in j), None)

def inter_desc(d):
    return re.sub(r'L([^;]+);', lambda m: 'L%s;' % cls.get(m[1], m[1]), d)

cache, pais = {}, {}
def nome_inter(dono, nome, desc):
    fila, visto = [dono.replace('.', '/')], set()
    di = inter_desc(desc)
    while fila:
        c = fila.pop(0)
        if c in visto or not c.startswith(('net/minecraft', 'com/mojang')):
            continue
        visto.add(c)
        if (c, nome, di) in met:
            return met[(c, nome, di)]
        classe(c.replace('/', '.'))
        fila += pais.get(c.replace('/', '.'), [])
    return nome

def classe(nome):
    if nome in cache:
        return cache[nome]
    out = subprocess.run(['javap', '-p', '-c', '-s', '-classpath', jar, nome], capture_output=True, text=True).stdout
    membros, atual, decl = [], None, None
    cache[nome] = membros
    for l in out.split('\n'):
        if l.endswith('{') and not l.startswith(' '):
            cab = l
            while '<' in cab:
                novo = re.sub(r'<[^<>]*>', '', cab)
                if novo == cab:
                    break
                cab = novo
            resto = cab.split(' extends ', 1)[-1] if ' extends ' in cab else cab.split(' implements ', 1)[-1] if ' implements ' in cab else ''
            pais[nome] = [x.replace('.', '/') for x in re.findall(r'(?:net\.minecraft|com\.mojang)[\w.$]+', resto)]
        if re.match(r'^  \S', l) and l.endswith(';'):
            if '(' in l:
                nm = l.split('(')[0].split()[-1]
                decl = '<init>' if nm.replace('$', '.') == nome.replace('$', '.') else nm
            elif 'static {}' in l:
                decl = '<clinit>'
            else:
                decl = l.rstrip(';').split()[-1]
        elif l.strip().startswith('descriptor:') and decl:
            atual = {'n': decl, 'd': l.split()[-1], 'refs': set()}
            membros.append(atual)
        elif atual and re.search(r'// (Method|InterfaceMethod|Field) ', l):
            ref = re.split(r'// (?:Method|InterfaceMethod|Field) ', l)[1].strip()
            antes, _, d = ref.partition(':')
            dono, ponto, nm = antes.rpartition('.')
            atual['refs'].add((dono.strip('"') if ponto else nome.replace('.', '/'), nm.strip('"'), d))
    for x in membros:
        x['id'] = inter_desc(x['d'])
    for x in membros:
        x['i'] = nome_inter(nome, x['n'], x['d']) if '(' in x['d'] and not x['n'].startswith(('<', 'lambda$')) else x['n']
    return membros

def blocos(texto):
    for m in re.finditer(r'@(Inject|Redirect|ModifyArgs?|ModifyVariable|ModifyExpressionValue|ModifyReturnValue|ModifyConstant|WrapOperation|WrapWithCondition)\s*\(', texto):
        k, nivel, aspas = m.end(), 1, False
        while k < len(texto) and nivel:
            c = texto[k]
            if c == '"':
                aspas = not aspas
            elif not aspas:
                nivel += {'(': 1, ')': -1}.get(c, 0)
            k += 1
        yield m[1], texto[m.end():k - 1]

saida = ['# Alvos de mixin com problema', '']
if not jar or not met:
    saida.append('NAO VERIFICADO: jar=%s mapas=%d' % (jar, len(met)))
else:
    for arq in sorted(glob.glob('src/main/java/**/*.java', recursive=True)):
        texto = open(arq, encoding='utf-8').read()
        m = re.search(r'@Mixin\s*\((.*?)\)\s*\n', texto, re.S)
        if not m:
            continue
        imports = {x.split('.')[-1]: x for x in re.findall(r'^import ([\w.]+);', texto, re.M)}
        alvos = []
        for s in re.findall(r'([\w.]+)\.class', m[1]):
            p = s.split('.')
            if p[0] in imports:
                alvos.append('$'.join([imports[p[0]]] + p[1:]))
        alvos += [t.replace('/', '.') for t in re.findall(r'"([\w./$]+)"', m[1])]
        for alvo in alvos:
            if not alvo.startswith('net.minecraft'):
                continue
            membros = classe(alvo)
            for tipo, corpo in blocos(texto):
                mm = re.search(r'method\s*=\s*(\{.*?\}|"[^"]*")', corpo, re.S)
                if not mm:
                    continue
                for s in re.findall(r'"([^"]*)"', mm[1]):
                    s2 = re.sub(r'^L[^;]+;', '', s)
                    nome, par, resto = s2.partition('(')
                    d, nome = par + resto, nome.rstrip('*')
                    achados = [x for x in membros if (not nome or nome in (x['n'], x['i'])) and (not d or d in (x['d'], x['id']))]
                    if not achados:
                        cand = ['%s=%s%s' % (x['i'], x['n'], x['d']) for x in membros if d and d in (x['d'], x['id'])]
                        saida.append('- %s @%s: metodo %s nao existe em %s. Mesma assinatura: %s' % (arq, tipo, s, alvo, ' ; '.join(cand[:8])))
                        continue
                    for t in re.findall(r'target\s*=\s*"([^"]+)"', corpo):
                        tm = re.match(r'L([^;]+);([\w<>$]+)[:]?(.*)', t)
                        if not tm:
                            continue
                        ok = any(tm[2] in (nm, nome_inter(dn, nm, dd)) and (not tm[3] or tm[3] in (dd, inter_desc(dd)))
                                 for x in achados for dn, nm, dd in x['refs'])
                        if not ok:
                            chave = re.compile(r'draw|render|add|spawn|putFloat|setColor|Perspective|isFirstPerson|onLandedUpon|lerp', re.I)
                            refs = sorted({'%s.%s=%s%s' % (a.split('/')[-1], nome_inter(a, b, c), b, c.replace('net/minecraft/', '~')) for x in achados for a, b, c in x['refs'] if chave.search(b)})
                            saida.append('- %s @%s: alvo %s nao e chamado em %s.%s. Chamadas: %s' % (arq, tipo, t, alvo, s, ' | '.join(refs[:20])))
    hud = classe('net.minecraft.client.gui.hud.InGameHud')
    saida += ['', '## Metodos de InGameHud que desenham o placar']
    saida += ['- %s=%s%s' % (x['i'], x['n'], x['d']) for x in hud if any(b == 'drawText' for _, b, _ in x['refs']) and 'Scoreboard' in str(x['refs']) + x['d']]

os.makedirs('reports', exist_ok=True)
open('reports/alvos_mixin.md', 'w', encoding='utf-8').write('\n'.join(saida) + '\n')
