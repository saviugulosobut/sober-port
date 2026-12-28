# Framegraph, atributos de ambiente e vetores da camera na 1.21.1 (pode rodar varias vezes)
import pathlib
import re

TIPOS = {
    'class_9909': 'Quadro',
    'class_9916': 'Passo',
    'class_9925': 'Alca',
    'class_9960': 'Alvos',
}
# arquivos que so leem campos do estado de render: passam a usar dev.sober.compat.Boneco
BONECO = ('dusk/festive/r.java', 'dusk/festive/w.java', 'dusk/feather/e.java')
ATRIBUTOS = {
    'field_63742': 'neblina',
    'field_63746': 'ceu',
    'field_64340': 'anguloDoSol',
    'field_64346': 'luzDoCeu',
}
CAMERA = {
    'method_19335': 'getHorizontalPlane',
    'method_19336': 'getVerticalPlane',
    'method_35689': 'getDiagonalPlane',
}

for arq in pathlib.Path('src/main/java').rglob('*.java'):
    if 'dev/sober/compat' in arq.as_posix():
        continue
    original = f = arq.read_text(encoding='utf-8')
    for antigo, novo in TIPOS.items():
        f = f.replace(f'import net.minecraft.{antigo};', f'import dev.sober.compat.quadro.{novo};')
        f = re.sub(rf'\b{antigo}\b', novo, f)

    if arq.as_posix().endswith(BONECO):
        f = f.replace('import net.minecraft.class_10055;', 'import dev.sober.compat.Boneco;')
        f = re.sub(r'\bclass_10055\b', 'Boneco', f)

    if arq.as_posix().endswith('dusk/feather/w.java'):
        # envio da imagem pelo NativeImage do jogo
        f = f.replace(
            'var5.writeToTexture(this.textura, var7, var6, 0, 0, 0, var7.getWidth(), var7.getHeight(), 0, 0);',
            'com.mojang.blaze3d.platform.GlStateManager._bindTexture(this.textura.id());\n            var7.upload(var6, 0, 0, false);',
        )

    if arq.as_posix().endswith('dusk/feather/e.java'):
        f = re.sub(r'var0\.field_53532 && var0\.field_53520 != null && var0\.field_53520\.\w+\(\) != null', 'var0.temCapa', f)
        # peitoral (que nao seja elytra) cobre a raiz das asas
        f = re.sub(
            r'class_10192 var1 = \(class_10192\)var0\.method_58694\(DataComponentTypes\.field_54196\);\s*return var1 != null[^\n]*;',
            'return var0.getItem() instanceof net.minecraft.item.ArmorItem armor && armor.getSlotType() == EquipmentSlot.CHEST;',
            f,
        )
        f = f.replace('import net.minecraft.class_10192;\n', '')

    for campo, nome in ATRIBUTOS.items():
        f = re.sub(
            rf'\b\w+\.method_75756\(\)\.method_75689\(class_12206\.{campo}, ',
            f'dev.sober.compat.quadro.Ambiente.{nome}(',
            f,
        )
    if not re.search(r'\bclass_12206\.', f):
        f = f.replace('import net.minecraft.class_12206;\n', '')

    for antigo, novo in CAMERA.items():
        f = f.replace(f'.{antigo}()', f'.{novo}()')

    # @Nullable numa linha antes de um tipo qualificado (w.a) nao compila
    f = re.sub(r'@Nullable\s+(?=(?:(?:private|public|protected|static|final|volatile) )*[a-z]\w*\.[A-Za-z])', '', f)

    if f != original:
        arq.write_text(f, encoding='utf-8')
