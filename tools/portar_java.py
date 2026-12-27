# Correcoes de Java que nao dependem do jogo (pode rodar varias vezes)
import pathlib
import re

from portar_api import argumentos

# pacotes de movimento: a 1.21.1 nao tem o ultimo argumento (colisao horizontal)
PACOTES = {'PositionAndOnGround': 5, 'LookAndOnGround': 4, 'OnGroundOnly': 2, 'Full': 7}


def pacotes(f):
    for nome, quantos in PACOTES.items():
        prefixo = r'(?:[\w.]*PlayerMoveC2SPacket\.)'
        if nome != 'Full':
            prefixo += '?'
        for m in reversed(list(re.finditer(rf'new {prefixo}{nome}\(', f))):
            args, fim = argumentos(f, m.end())
            if args and len(args) == quantos:
                f = f[:m.end()] + ', '.join(args[:-1]) + ')' + f[fim:]
    return f


def lacos():
    """Laco `for` em que o descompilador perdeu o tipo da colecao (lido de reports/tipos.txt)."""
    relatorio = pathlib.Path('reports/tipos.txt')
    if not relatorio.exists():
        return
    linhas = relatorio.read_text(encoding='utf-8').splitlines()
    for i, linha in enumerate(linhas[:-1]):
        erro = re.match(r'(src/\S+?\.java):\d+: error: incompatible types: Object cannot be converted to', linha)
        if not erro:
            continue
        codigo = linhas[i + 1].strip()
        laco = re.fullmatch(r'for \(([\w.\[\]]+) (\w+) : (.+)\) \{', codigo)
        arq = pathlib.Path(erro.group(1))
        if not laco or '(Iterable)' in codigo or not arq.exists():
            continue
        tipo, nome, colecao = laco.groups()
        novo = f'for ({tipo} {nome} : (Iterable<{tipo}>)(Iterable){colecao}) {{'
        f = arq.read_text(encoding='utf-8')
        arq.write_text(f.replace(codigo, novo), encoding='utf-8')


for arq in pathlib.Path('src/main/java').rglob('*.java'):
    if 'dev/sober/compat' in arq.as_posix():
        continue
    original = f = arq.read_text(encoding='utf-8')
    f = pacotes(f)
    # @Nullable antes de tipo qualificado (w.a) nao compila
    f = re.sub(r'@(?:org\.jspecify\.annotations\.)?Nullable\s+(?=[a-z]\w*\.[A-Za-z])', '', f)
    if '@Mixin' in f:
        # dentro de mixin o javac so aceita converter ou comparar `this` passando por Object
        f = re.sub(r'\((?!Object\))([A-Z][\w.]*)\)\s?this\b', r'(\1)(Object)this', f)
        f = re.sub(r'(?<![\w.)])this (==|!=) ', r'(Object)this \1 ', f)
        f = re.sub(r' (==|!=) this\b(?!\.)', r' \1 (Object)this', f)
    if f != original:
        arq.write_text(f, encoding='utf-8')

lacos()
