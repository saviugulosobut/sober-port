#!/usr/bin/env python3
"""Confere method= e @At(target=) dos mixins no jar da 1.21.1 (javap + mapeamento Yarn)."""
import glob, json, os, re, subprocess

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
    for l in linhas:
        p = l.split('\t')
        if len(p) > 3 and p[0] == '' and p[1] in ('m', 'f'):
            desc = re.sub(r'L([^;]+);', lambda m: 'L%s;' % primeiro.get(m[1], m[1]), p[2])
            met[(p[3 + n], desc)] = p[3 + i]
    break

jar = next((j for j in achar('jar') if 'minecraft' in os.path.basename(j)
            and 'yarn' in j and 'sources' not in j), None)

def inter_desc(d):
    return re.sub(r'L([^;]+);', lambda m: 'L%s;' % cls.get(m[1], m[1]), d)

cache = {}
def classe(nome):
    if nome in cache:
        return cache[nome]
    out = subprocess.run(['javap', '-p', '-c', '-s', '-classpath', jar, nome], capture_output=True, text=True).stdout
    membros, atual, decl = [], None, None
    for l in out.split('\n'):
        if re.match(r'^  \S', l) and l.endswith(';'):
            if '(' in l:
                nm = l.split('(')[0].split()[-1]
                decl = '<init>' if nm.replace('$', '.') == nome.replace('/', '.').replace('$', '.') else nm
            elif 'static {}' in l:
                decl = '<clinit>'
            else:
                decl = l.rstrip(';').split()[-1]
        elif l.strip().startswith('descriptor:') and decl:
            d = l.split()[-1]
            atual = {'n': decl, 'd': d, 'i': met.get((decl, inter_desc(d)), decl), 'id': inter_desc(d), 'refs': set()}
            membros.append(atual)
        elif atual and re.search(r'// (Method|InterfaceMethod|Field) ', l):
            ref = re.split(r'// (?:Method|InterfaceMethod|Field) ', l)[1].strip()
            dono, _, resto = ref.rpartition('.') if '.' in ref.split(':')[0] else (nome.replace('.', '/'), '', ref)
            nm, _, d = resto.partition(':')
            atual['refs'].add((dono.strip('"'), nm.strip('"'), d))
    cache[nome] = membros
    return membros

def blocos(texto):
    for m in re.finditer(r'@(Inject|Redirect|ModifyArgs?|ModifyVariable|ModifyExpressionValue|ModifyReturnValue|ModifyConstant|WrapOperation|WrapWithCondition)\s*\(', texto):
        k, nivel = m.end(), 1
        while k < len(texto) and nivel:
            nivel += {'(': 1, ')': -1}.get(texto[k], 0) if not dentro(texto, m.end(), k) else 0
            k += 1
        yield m[1], texto[m.end():k - 1]

def dentro(t, ini, k):
    return t[ini:k].count('"') % 2 == 1

saida, listar = ['# Alvos de mixin com problema', ''], set()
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
            partes = s.split('.')
            if partes[0] in imports:
                alvos.append('$'.join([imports[partes[0]]] + partes[1:]))
        alvos += [t.replace('/', '.') for t in re.findall(r'"([\w./$]+)"', m[1])]
        for alvo in alvos:
            if not alvo.startswith('net.minecraft'):
                continue
            membros = classe(alvo)
            if not membros:
                saida.append('- %s: classe %s nao encontrada' % (arq, alvo))
                continue
            for tipo, corpo in blocos(texto):
                mm = re.search(r'method\s*=\s*(\{.*?\}|"[^"]*")', corpo, re.S)
                if not mm:
                    continue
                for s in re.findall(r'"([^"]*)"', mm[1]):
                    s2 = re.sub(r'^L[^;]+;', '', s)
                    nome, par, resto = s2.partition('(')
                    d = par + resto
                    achados = [x for x in membros if nome.rstrip('*') in (x['n'], x['i']) and (not d or d in (x['d'], x['id']))]
                    if not achados:
                        saida.append('- %s @%s: metodo %s nao existe em %s' % (arq, tipo, s, alvo))
                        listar.add(alvo)
                        continue
                    for t in re.findall(r'target\s*=\s*"([^"]+)"', corpo):
                        tm = re.match(r'L([^;]+);([\w<>$]+)[:]?(.*)', t)
                        if not tm:
                            continue
                        ok = False
                        for x in achados:
                            for dono, nm, dd in x['refs']:
                                di = inter_desc(dd)
                                if tm[2] in (nm, met.get((nm, di), nm)) and (not tm[3] or tm[3] in (dd, di)):
                                    ok = True
                        if not ok:
                            refs = sorted({'%s.%s%s' % (a.split('/')[-1], b, c) for x in achados for a, b, c in x['refs'] if a.startswith(('net/', 'com/mojang'))})
                            saida.append('- %s @%s: alvo %s nao e chamado em %s.%s. Chamadas: %s' % (arq, tipo, t, alvo, s, ' | '.join(refs[:60])))
    for alvo in sorted(listar):
        saida += ['', '## ' + alvo, ' ; '.join('%s=%s%s' % (x['i'], x['n'], x['d'].replace('net/minecraft/', '~')) for x in classe(alvo) if '(' in x['d'] and not x['n'].startswith('lambda$'))]

os.makedirs('reports', exist_ok=True)
open('reports/alvos_mixin.md', 'w', encoding='utf-8').write('\n'.join(saida) + '\n')
