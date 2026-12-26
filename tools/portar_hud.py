# Ajuste: registros de HUD com lambda
import pathlib
import re

V1 = 'net.fabricmc.fabric.api.client.rendering.v1.'
for arq in pathlib.Path('src/main/java').rglob('*.java'):
    antes = arq.read_text(encoding='utf-8')
    f = re.sub(r'HudElementRegistry\.addLast\(\s*Identifier\.of\([^()]*\),\s*', 'HudRenderCallback.EVENT.register(', antes)
    if f != antes and 'HudElementRegistry.' not in f:
        f = f.replace('import ' + V1 + 'hud.HudElementRegistry;', 'import ' + V1 + 'HudRenderCallback;')
    if f != antes:
        arq.write_text(f, encoding='utf-8')
