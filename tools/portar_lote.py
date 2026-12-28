# Atalhos, recorte de tela e tipos perdidos pelo descompilador (pode rodar varias vezes)
import pathlib
import re

raiz = pathlib.Path('src/main/java')


def editar(nome, funcao):
    arq = raiz / nome
    antes = arq.read_text(encoding='utf-8')
    depois = funcao(antes)
    if depois != antes:
        arq.write_text(depois, encoding='utf-8')


# KeyBinding da 1.21.1 recebe os codigos, nao o objeto de entrada
for arq in raiz.rglob('*.java'):
    f = arq.read_text(encoding='utf-8')
    novo = re.sub(r'\.method_1417\((\w+)\)', r'.matchesKey(\1.comp_4795(), \1.comp_4796())', f)
    novo = re.sub(r'\.method_1433\((\w+)\)', r'.matchesMouse(\1.method_74245())', novo)
    if novo != f:
        arq.write_text(novo, encoding='utf-8')


def recorte(f):
    f = re.sub(
        r'this\.context\.scissorStack\.push\(new ScreenRect\(left, top, right - left, bottom - top\)\.method_65185\([^;]*;',
        'org.joml.Matrix4f m = this.context.getMatrices().peek().getPositionMatrix();\n'
        '      org.joml.Vector3f a = m.transformPosition(left, top, 0.0F, new org.joml.Vector3f());\n'
        '      org.joml.Vector3f b = m.transformPosition(right, bottom, 0.0F, new org.joml.Vector3f());\n'
        '      this.context.enableScissor(Math.round(a.x), Math.round(a.y), Math.round(b.x), Math.round(b.y));',
        f)
    f = f.replace('this.context.scissorStack.pop();', 'this.context.disableScissor();')
    return f.replace('import net.minecraft.client.gui.ScreenRect;\n', '')


editar('dev/sober/gui/OverlayCanvas.java', recorte)
editar('dusk/feather/m.java', lambda f: f.replace(
    'return var0.toArray(new float[0][]);', 'return (float[][])var0.toArray(new float[0][]);'))
editar('dev/sober/modules/Product.java', lambda f: f.replace(
    '((RegistryEntry)entry.getKey()).getKey()', '((RegistryEntry<?>)entry.getKey()).getKey()'))
editar('dev/sober/gui/ScWidgets.java', lambda f: f.replace(
    '-rowWidth(var1x, var7)', '-rowWidth((dev.sober.module.Module)var1x, var7)'))

# Levantamento para o proximo lote: onde estao os simbolos que faltam
alvos = re.compile(r'class_9848\.|class_10192|field_54196|VertexFormatElement\.byId')
achados = []
for arq in sorted(raiz.rglob('*.java')):
    for n, linha in enumerate(arq.read_text(encoding='utf-8').splitlines(), 1):
        if alvos.search(linha) and not linha.startswith('import'):
            achados.append(f'{arq.as_posix()[14:]}:{n}: {linha.strip()[:200]}')
pathlib.Path('reports/simbolos.txt').write_text('\n'.join(achados) + '\n', encoding='utf-8')
