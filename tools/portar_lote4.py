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
        f = f.replace('.method_9262()', '.getPlayerNames()')
        f = f.replace('.getWorld().getRegistryManager()', '.getPlayerNames()')
    if nome == 'Category.java':
        f = f.replace('   // $VF: synthetic field\n   private static final Category[] $VALUES = $values();\n', '')
    if nome == 'SeedGeodes.java':
        f = re.sub(r'\bgx\b', 'g', f)
    if nome == 'RelogMethod.java':
        f = f.replace('mc.execute(() -> mc.method_73360(Text.literal("SoberClient Relog Method")));',
                      'mc.execute(() -> {\n            if (mc.world != null) mc.world.disconnect();\n            mc.disconnect(new TitleScreen());\n         });')
    if nome == 'Plates.java':
        f = f.replace('PlayerSkinDrawer.draw(var1, var35.getSkinTextures(), 5, 3, 10, var23 | 16777215);',
                      'var1.setShaderColor(1.0F, 1.0F, 1.0F, (var23 >>> 24) / 255.0F);\n               PlayerSkinDrawer.draw(var1, var35.getSkinTextures(), 5, 3, 10);\n               var1.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);')
    if nome in ('s.java', 'w.java') and arq.parent.name == 'light':
        f = f.replace('Model<? super S> ', 'Model ').replace('Model<?> ', 'Model ')
    if nome in ('AdvancedFinder.java', 'SusChunks.java'):
        f = f.replace('method_26216()', CHEIO)
    if nome in ('DropdownScreen.java', 'MenuKit.java'):
        f = f.replace('.method_74187()', '.isFinishedLoading()')
        f = re.sub(r'\b(context|var0)\.method_71278\(\);', lambda m: 'net.minecraft.client.' + DESFOQUE.replace('; MinecraftClient', '; net.minecraft.client.MinecraftClient').replace('getTickDelta(false)', 'getTickDelta(false)').replace('(MinecraftClient.getInstance().getRender', '(net.minecraft.client.MinecraftClient.getInstance().getRender'), f)
    if nome == 'ElytraSwap.java':
        f = re.sub(r'modifiers\.method_57481\((EntityAttributes\.\w+), ', r'dev.sober.compat.Atributos.aplicar(modifiers, \1, ', f)

    if f != original:
        arq.write_text(f, encoding='utf-8')
