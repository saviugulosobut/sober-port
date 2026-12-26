# Remove artefatos do descompilador, conferidos no bytecode original
import re

caminho = 'src/main/java/dev/sober/gui/DropdownScreen.java'
fonte = open(caminho, encoding='utf-8').read()
novo = re.sub(r'(configs\(\);)\n\s*var\d+;(?=\n)', r'\1', fonte)
open(caminho, 'w', encoding='utf-8').write(novo)
