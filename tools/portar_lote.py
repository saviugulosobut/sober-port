# Atalhos, recorte, tipos genericos, cores e itens equipaveis (pode rodar varias vezes)
import pathlib
import re

raiz = pathlib.Path('src/main/java')


def editar(nome, funcao):
    arq = raiz / nome
    antes = arq.read_text(encoding='utf-8')
    depois = funcao(antes)
    if depois != antes:
        arq.write_text(depois, encoding='utf-8')


CORES = {'61320': 'alfa', '61327': 'vermelho', '61329': 'verde', '61331': 'azul',
         '61334': 'opaco', '75601': 'opacidade', '61319': 'misturar'}

for arq in raiz.rglob('*.java'):
    f = arq.read_text(encoding='utf-8')
    # KeyBinding da 1.21.1 recebe os codigos, nao o objeto de entrada
    novo = re.sub(r'\.method_1417\((\w+)\)', r'.matchesKey(\1.comp_4795(), \1.comp_4796())', f)
    novo = re.sub(r'\.method_1433\((\w+)\)', r'.matchesMouse(\1.method_74245())', novo)
    # ColorHelper nova
    for numero, nome in CORES.items():
        novo = novo.replace(f'class_9848.method_{numero}(', f'dev.sober.compat.Cor.{nome}(')
    if 'class_9848.' not in novo:
        novo = novo.replace('import net.minecraft.class_9848;\n', '')
    # 1.21.1 nao tem o componente equippable: usa a interface Equipment
    if 'class_10192' in novo:
        novo, n = re.subn(
            r'class_10192 (\w+) = \(class_10192\)(.+?)\.method_58694\(DataComponentTypes\.field_54196\);',
            r'net.minecraft.item.Equipment \1 = net.minecraft.item.Equipment.fromStack(\2);', novo)
        if n:
            novo = re.sub(r'(\w+)\.comp_3174\(\)', r'\1.getSlotType()', novo)
            if 'class_10192 ' not in novo:
                novo = novo.replace('import net.minecraft.class_10192;\n', '')
    novo = novo.replace('getInventory().method_67533()', 'getInventory().main')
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
editar('dusk/air/Format.java', lambda f: f.replace('VertexFormatElement.byId(', 'VertexFormatElement.get('))

# Levantamento para o proximo lote: onde estao os simbolos que faltam
alvos = re.compile(r'class_9848\.|class_10192|field_54196|VertexFormatElement\.byId')
achados = []
for arq in sorted(raiz.rglob('*.java')):
    for n, linha in enumerate(arq.read_text(encoding='utf-8').splitlines(), 1):
        if alvos.search(linha) and not linha.startswith('import'):
            achados.append(f'{arq.as_posix()[14:]}:{n}: {linha.strip()[:200]}')
pathlib.Path('reports/simbolos.txt').write_text('\n'.join(achados) + '\n', encoding='utf-8')
