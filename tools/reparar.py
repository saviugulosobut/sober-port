# Conserta trocas que separaram o receptor, como this.context.metodo()
import pathlib
import re

for arq in pathlib.Path('src/main/java').rglob('*.java'):
    antes = arq.read_text(encoding='utf-8')
    f = re.sub(r'\b((?:\w+\.)+)dev\.sober\.compat\.(Gui2D\.textura|Imagem\.lerArgb|Imagem\.gravarArgb)\((\w+), ', r'dev.sober.compat.\2(\1\3, ', antes)
    f = re.sub(r'\b((?:\w+\.)+)\(int\)(\w+(?:\.getInstance\(\))?\.getWindow\(\))', r'(int)\1\2', f)
    f = re.sub(r'\b((?:\w+\.)+)dev\.sober\.compat\.Matriz2D\.of\((\w+)\)', r'dev.sober.compat.Matriz2D.of(\1\2)', f)
    if f != antes:
        arq.write_text(f, encoding='utf-8')
