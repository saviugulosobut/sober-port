# Movimento do jogador (PlayerInput) e checagens de elytra na 1.21.1 (pode rodar varias vezes)
import pathlib
import re

TECLAS = 'dev.sober.compat.Teclas'
RECEPTOR = r'(\b[\w.]+)'


def atribuicoes(f):
    """`x.field_54155 = valor;` vira Teclas.aplicar(x, valor)."""
    padrao = re.compile(RECEPTOR + r'\.field_54155\s*=(?!=)\s*')
    m = padrao.search(f)
    while m:
        nivel, i = 0, m.end()
        while i < len(f) and not (f[i] == ';' and nivel == 0):
            nivel += f[i] in '([{'
            nivel -= f[i] in ')]}'
            i += 1
        f = f[:m.start()] + f'{TECLAS}.aplicar({m.group(1)}, {f[m.end():i].strip()})' + f[i:]
        m = padrao.search(f)
    return f


for arq in pathlib.Path('src/main/java').rglob('*.java'):
    if 'dev/sober/compat' in arq.as_posix():
        continue
    original = f = arq.read_text(encoding='utf-8')

    f = re.sub(r'\(\(ClientPlayerStateAccessor\)\s?(\w+)\)\.sober\$lastSentInput\(\)', rf'{TECLAS}.de(\1.input)', f)
    f = f.replace('sent.sober$lastSentInput()', f'{TECLAS}.de(player.input)')
    f = atribuicoes(f)
    f = re.sub(RECEPTOR + r'\.field_54155\b', rf'{TECLAS}.de(\1)', f)
    f = f.replace('class_10185.field_54098', f'{TECLAS}.VAZIO')
    f = f.replace('import net.minecraft.class_10185;', f'import {TECLAS};')
    f = re.sub(r'\bclass_10185\b', 'Teclas', f)
    if '@Mixin({KeyboardInput.class})' in f:
        f = f.replace('"method_3129"', '"tick"')

    f = f.replace('.contains(DataComponentTypes.field_54197)', '.isOf(net.minecraft.item.Items.ELYTRA)')
    f = re.sub(
        r'LivingEntity\.method_63624\((\w+), EquipmentSlot\.CHEST\)',
        r'(\1.isOf(net.minecraft.item.Items.ELYTRA) && net.minecraft.item.ElytraItem.isUsable(\1))',
        f,
    )
    f = f.replace('.method_68878()', '.isCreative()')

    if f != original:
        arq.write_text(f, encoding='utf-8')
