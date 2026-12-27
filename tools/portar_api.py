# Trocas mecanicas de API para a 1.21.1 (pode rodar varias vezes)
import pathlib
import re

MAC = 'net.minecraft.client.MinecraftClient.IS_SYSTEM_MAC'


def argumentos(f, inicio):
    """Argumentos da chamada cujo '(' termina em inicio, e o indice apos o ')'."""
    nivel, args, ultimo, aspas, i = 0, [], inicio, None, inicio
    while i < len(f):
        c = f[i]
        if aspas:
            if c == '\\':
                i += 1
            elif c == aspas:
                aspas = None
        elif c in '"\'':
            aspas = c
        elif c in '([{':
            nivel += 1
        elif c in ')]}':
            if nivel == 0:
                args.append(f[ultimo:i].strip())
                return args, i + 1
            nivel -= 1
        elif c == ',' and nivel == 0:
            args.append(f[ultimo:i].strip())
            ultimo = i + 1
        i += 1
    return None, None


def tecla_pressionada(f):
    alvo = 'InputUtil.method_15987('
    pos = f.find(alvo)
    while pos >= 0:
        args, fim = argumentos(f, pos + len(alvo))
        if args and len(args) == 2:
            f = f[:pos] + f'InputUtil.isKeyPressed({args[0]}.getHandle(), {args[1]})' + f[fim:]
        pos = f.find(alvo, pos + 1)
    return f


def slot_escolhido(f):
    # so quando a chamada e uma instrucao inteira (seguida de ';')
    alvo = '.method_61496('
    pos = f.find(alvo)
    while pos >= 0:
        args, fim = argumentos(f, pos + len(alvo))
        if args and len(args) == 1 and f[fim:fim + 1] == ';':
            f = f[:pos] + f'.selectedSlot = {args[0]}' + f[fim:]
        pos = f.find(alvo, pos + 1)
    return f


for arq in pathlib.Path('src/main/java').rglob('*.java'):
    if 'dev/sober/compat' in arq.as_posix():
        continue
    original = f = arq.read_text(encoding='utf-8')
    f = re.sub(r'\bMathHelper\.method_15374\(', 'dev.sober.compat.Trig.seno(', f)
    f = re.sub(r'\bMathHelper\.method_15362\(', 'dev.sober.compat.Trig.cosseno(', f)

    # posicao da camera: so em variaveis declaradas como Camera
    for nome in set(re.findall(r'\bCamera (\w+)\b', f)):
        f = re.sub(rf'\b{nome}\.method_71156\(\)', f'{nome}.getPos()', f)
    f = f.replace('getCamera().method_71156()', 'getCamera().getPos()')

    f = re.sub(r'\.method_1234\(([^;{}]*)\);', rf'.resize(\1, {MAC});', f)
    f = re.sub(r'new SimpleFramebuffer\("[^"]*",\s*([^;]*?),\s*(true|false)\)', rf'new SimpleFramebuffer(\1, \2, {MAC})', f)
    f = f.replace('VertexFormats.field_1575', 'VertexFormats.POSITION_TEXTURE_COLOR')
    f = f.replace('withVertexShader("core/position_tex_color")', 'withVertexShader("sober:core/gpu_position_tex_color")')

    if 'getSequentialBuffer' in f:
        f = f.replace('.method_31924()', '.getIndexType()').replace('.method_68274(', '.getBuffer(')

    # entidade, texto, som, teclado e hotbar
    f = f.replace('.method_73189()', '.getPos()')
    f = f.replace('.method_73183()', '.getWorld()')
    f = f.replace('.method_51433(', '.drawText(').replace('.method_51439(', '.drawText(')
    f = f.replace('.method_4873(', '.play(')
    f = f.replace('.method_67532()', '.selectedSlot')
    f = slot_escolhido(f)
    f = tecla_pressionada(f)

    if f != original:
        arq.write_text(f, encoding='utf-8')
