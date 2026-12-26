# Remove artefatos do descompilador, conferidos no bytecode original
import re

caminho = 'decompiled/dev/sober/gui/DropdownScreen.java'
fonte = open(caminho, encoding='utf-8').read()
novo = re.sub(r'(configs\(\);)\n\s*var3;(?=\n)', r'\1', fonte)
open(caminho, 'w', encoding='utf-8').write(novo)
