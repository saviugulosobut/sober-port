# Liga o shader SDF das formas do menu
import json
import pathlib

fsh = pathlib.Path('src/main/resources/assets/sober/shaders/core/sdf_shape.fsh')
f = fsh.read_text(encoding='utf-8')
if '#version 330' in f:
    f = f.replace('#version 330', '#version 150')
    f = f.replace('#moj_import <minecraft:dynamictransforms.glsl>', 'uniform vec4 ColorModulator;')
    fsh.write_text(f, encoding='utf-8')

smooth = pathlib.Path('src/main/java/dev/sober/gui/Smooth.java')
f = smooth.read_text(encoding='utf-8')
ini = f.index('   private static boolean sdfReady() {')
fim = f.index('   private static boolean sdf(DrawContext')
f = f[:ini] + '   private static boolean sdfReady() {\n      return dev.sober.compat.Sombreadores.sdf() != null;\n   }\n\n' + f[fim:]
ini = f.index('   private static boolean sdf(DrawContext')
f = f[:ini] + f[ini:].replace('.submitTextured(var0, CIRCLE, var8);', '.submitSdf(var0, CIRCLE, var8);', 1)
smooth.write_text(f, encoding='utf-8')

mod = pathlib.Path('src/main/resources/fabric.mod.json')
dados = json.loads(mod.read_text(encoding='utf-8'))
clientes = dados.setdefault('entrypoints', {}).setdefault('client', [])
if 'dev.sober.compat.Sombreadores' not in clientes:
    clientes.insert(0, 'dev.sober.compat.Sombreadores')
    mod.write_text(json.dumps(dados, indent=2, ensure_ascii=False) + '\n', encoding='utf-8')
