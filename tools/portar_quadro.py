# Troca os tipos do framegraph pelas classes de dev/sober/compat/quadro (pode rodar varias vezes)
import pathlib
import re

TIPOS = {
    'class_9909': 'Quadro',
    'class_9916': 'Passo',
    'class_9925': 'Alca',
    'class_9960': 'Alvos',
}

for arq in pathlib.Path('src/main/java').rglob('*.java'):
    if 'dev/sober/compat' in arq.as_posix():
        continue
    original = f = arq.read_text(encoding='utf-8')
    for antigo, novo in TIPOS.items():
        f = f.replace(f'import net.minecraft.{antigo};', f'import dev.sober.compat.quadro.{novo};')
        f = re.sub(rf'\b{antigo}\b', novo, f)
    if f != original:
        arq.write_text(f, encoding='utf-8')
