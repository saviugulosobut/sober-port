# Confere parametros dos handlers, @Accessor/@Invoker e classes listadas nos mixins.json
import glob, json, os, re

g = {}
exec(open('tools/alvos_mixin.py', encoding='utf-8').read(), g)
classe, blocos = g['classe'], g['blocos']
PRIM = dict(zip('void boolean byte char short int long float double'.split(), 'VZBCSIJFD'))
saida = ['# Handlers de mixin com problema', '']

for j in glob.glob('src/main/resources/*.mixins.json'):
    d = json.load(open(j, encoding='utf-8'))
    for nome in d.get('client', []) + d.get('mixins', []):
        if not os.path.exists('src/main/java/%s/%s.java' % (d['package'].replace('.', '/'), nome.replace('.', '/'))):
            saida.append('- %s: classe %s nao existe' % (j, nome))

def partes(s):
    r, n, a = [], 0, ''
    for c in s:
        n += (c in '<({') - (c in '>)}')
        if c == ',' and not n:
            r.append(a)
            a = ''
        else:
            a += c
    return r + [a] if a.strip() else r

def args(desc):
    return re.findall(r'\[*(?:L[^;]+;|[ZBCSIJFD])', desc[1:desc.index(')')])

for arq in sorted(glob.glob('src/main/java/**/*.java', recursive=True)):
    texto = open(arq, encoding='utf-8').read()
    m = re.search(r'@Mixin\s*\((.*?)\)\s*\n', texto, re.S)
    if not m:
        continue
    imports = {x.split('.')[-1]: x for x in re.findall(r'^import ([\w.]+);', texto, re.M)}

    def tipo(t):
        t = re.sub(r'@[\w.]+(\([^)]*\))?|\bfinal\b', '', t)
        while '<' in t:
            t = re.sub(r'<[^<>]*>', '', t)
        t = t.strip().replace('...', '[]')
        dim = t.count('[]')
        t = t.replace('[]', '').strip()
        if t in PRIM:
            return '[' * dim + PRIM[t]
        p = t.split('.')
        if p[0] in imports:
            t = imports[p[0]] + ''.join('$' + x for x in p[1:])
        elif not p[0].islower():
            t = 'java.lang.' + t.replace('.', '$')
        return '[' * dim + 'L%s;' % t.replace('.', '/')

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
        if not membros:
            saida.append('- %s: classe alvo %s nao encontrada' % (arq, alvo))
            continue

        for a in re.finditer(r'@(Accessor|Invoker)\s*(?:\(\s*(?:value\s*=\s*)?"([^"]*)"[^)]*\))?([^;{]*?)\b([\w$]+)\s*\(', texto):
            kind, nome, _, metodo = a.groups()
            if not nome:
                nome = re.sub(r'^(?:\w+\$)?(get|set|is|call|invoke)', '', metodo)
                nome = nome[:1].lower() + nome[1:]
            nome = nome.split('(')[0]
            metodos = kind == 'Invoker'
            if nome != '<init>' and not any(nome in (x['n'], x['i']) and ('(' in x['d']) == metodos for x in membros):
                saida.append('- %s @%s: %s nao existe em %s' % (arq, kind, nome, alvo))

        for tp, corpo in blocos(texto):
            pos = texto.index(corpo) + len(corpo) + 1
            h = re.compile(r'(?:\s*@[\w.]+(?:\([^)]*\))?)*([^(;{]*?)([\w$]+)\s*\(').match(texto, pos)
            mm = re.search(r'method\s*=\s*(\{.*?\}|"[^"]*")', corpo, re.S)
            if not h or not mm:
                continue
            k, n = h.end(), 1
            while n:
                n += (texto[k] == '(') - (texto[k] == ')')
                k += 1
            ps = [tipo(' '.join(p.split()[:-1])) for p in partes(texto[h.end():k - 1])]
            for s in re.findall(r'"([^"]*)"', mm[1]):
                nome, par, resto = re.sub(r'^L[^;]+;', '', s).partition('(')
                d, nome = par + resto, nome.rstrip('*')
                achados = [x for x in membros if '(' in x['d'] and (not nome or nome in (x['n'], x['i'])) and (not d or d in (x['d'], x['id']))]
                if not achados:
                    continue  # ja listado em alvos_mixin.md
                erros = []
                for x in achados:
                    alvo_args, ret, erro = args(x['d']), x['d'].split(')')[1], None
                    if tp == 'Inject':
                        ci = next((i for i, p in enumerate(ps) if '/callback/CallbackInfo' in p), None)
                        if ci is None:
                            erro = 'sem CallbackInfo'
                        elif ps[:ci] and ps[:ci] != alvo_args:
                            erro = 'parametros %s, o alvo recebe %s' % (''.join(ps[:ci]), ''.join(alvo_args))
                        elif ('Returnable' in ps[ci]) != (ret != 'V'):
                            erro = 'CallbackInfo errado para retorno %s' % ret
                    elif tp == 'ModifyReturnValue' and ps[:1] != [ret]:
                        erro = 'primeiro parametro deve ser %s' % ret
                    elif tp in ('Redirect', 'WrapOperation', 'WrapWithCondition'):
                        t = re.search(r'target\s*=\s*"L([^;]+);[\w$<>]+(\([^"]*)"', corpo)
                        if t:
                            quer = [args(t[2])]
                            quer.append(['L%s;' % t[1]] + quer[0])
                            tem = [g['inter_desc'](p) for p in ps]
                            if not any(tem[:len(q)] == [g['inter_desc'](p) for p in q] for q in quer[::-1]):
                                erro = 'parametros %s nao batem com a chamada %s' % (''.join(ps), t[2])
                    erros.append(erro)
                if all(erros):
                    saida.append('- %s @%s %s.%s: %s' % (arq, tp, alvo, s, erros[0]))

os.makedirs('reports', exist_ok=True)
open('reports/handlers.md', 'w', encoding='utf-8').write('\n'.join(saida) + '\n')
