# Eventos de desenho: Fabric API 1.21.11 -> 1.21.1
import pathlib
import re

V1 = 'net.fabricmc.fabric.api.client.rendering.v1.'
for arq in pathlib.Path('src/main/java').rglob('*.java'):
    antes = arq.read_text(encoding='utf-8')
    f = antes
    f = f.replace(V1 + 'world.WorldRenderEvents.EndMain;', V1 + 'WorldRenderEvents.Last;')
    f = f.replace(V1 + 'world.WorldRenderEvents.BeforeTranslucent;', V1 + 'WorldRenderEvents.AfterEntities;')
    f = f.replace(V1 + 'world.WorldRenderEvents;', V1 + 'WorldRenderEvents;')
    f = f.replace('WorldRenderEvents.END_MAIN', 'WorldRenderEvents.LAST')
    f = f.replace('(EndMain)', '(Last)')
    # A 1.21.1 nao tem BEFORE_TRANSLUCENT; AFTER_ENTITIES roda antes da camada translucida
    f = f.replace('WorldRenderEvents.BEFORE_TRANSLUCENT', 'WorldRenderEvents.AFTER_ENTITIES')
    f = f.replace('(BeforeTranslucent)', '(AfterEntities)')
    f = f.replace('ctx.worldState().field_63082.field_63078', 'ctx.camera().getPos()')
    novo = re.sub(r'HudElementRegistry\.addLast\(\s*Identifier\.of\([^()]*\),\s*(\w+::\w+)\)', r'HudRenderCallback.EVENT.register(\1)', f)
    if novo != f and 'HudElementRegistry.' not in novo:
        novo = re.sub(r'import net\.fabricmc\.fabric\.api\.client\.rendering\.v1\.hud\.HudElementRegistry;', 'import ' + V1 + 'HudRenderCallback;', novo)
    if novo != antes:
        arq.write_text(novo, encoding='utf-8')
