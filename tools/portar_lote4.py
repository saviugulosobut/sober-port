# Quarto lote: imports que sobraram, projecao, desfoque, atributos (pode rodar varias vezes)
import pathlib
import re

CHEIO = 'isOpaqueFullCube(net.minecraft.world.EmptyBlockView.INSTANCE, net.minecraft.util.math.BlockPos.ORIGIN)'
DESFOQUE = ('MinecraftClient.getInstance().gameRenderer.renderBlur(MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false));'
            ' MinecraftClient.getInstance().getFramebuffer().beginWrite(false);')

for arq in pathlib.Path('src/main/java').rglob('*.java'):
    nome = arq.name
    if 'dev/sober/compat' in arq.as_posix():
        continue
    original = f = arq.read_text(encoding='utf-8')

    f = f.replace('import net.minecraft.class_11719.Identifier;\n', '')
    f = f.replace('import net.minecraft.class_304.class_11900;\n', '')
    f = re.sub(r'[\w.()]*gameRenderer\.method_70778\(', 'dev.sober.compat.Projecao.projetar(', f)
    f = f.replace('PlayerSkinDrawer.method_44443(', 'PlayerSkinDrawer.draw(')

    if nome == 'Gfx.java':
        f = f.replace('.method_60827(', '.begin(')
    if nome == 'FakePay.java':
        f = f.replace('.method_9262()', '.getWorld().getRegistryManager()')
    if nome in ('AdvancedFinder.java', 'SusChunks.java'):
        f = f.replace('method_26216()', CHEIO)
    if nome in ('DropdownScreen.java', 'MenuKit.java'):
        f = f.replace('.method_74187()', '.isFinishedLoading()')
        f = re.sub(r'\b(context|var0)\.method_71278\(\);', lambda m: 'net.minecraft.client.' + DESFOQUE.replace('; MinecraftClient', '; net.minecraft.client.MinecraftClient').replace('getTickDelta(false)', 'getTickDelta(false)').replace('(MinecraftClient.getInstance().getRender', '(net.minecraft.client.MinecraftClient.getInstance().getRender'), f)
    if nome == 'ElytraSwap.java':
        f = re.sub(r'modifiers\.method_57481\((EntityAttributes\.\w+), ', r'dev.sober.compat.Atributos.aplicar(modifiers, \1, ', f)

    if f != original:
        arq.write_text(f, encoding='utf-8')
