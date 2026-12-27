# Trocas mecanicas de API para a 1.21.1 (pode rodar varias vezes)
import pathlib
import re

MAC = 'net.minecraft.client.MinecraftClient.IS_SYSTEM_MAC'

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

    if f != original:
        arq.write_text(f, encoding='utf-8')
