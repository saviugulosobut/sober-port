# Etapa 1: troca a matriz 2D da 1.21.11 pela camada dev.sober.compat.Matriz2D
import pathlib
import re

NOME = 'dev.sober.compat.Matriz2D'
for arq in pathlib.Path('src/main/java').rglob('*.java'):
    if arq.parent.name == 'compat':
        continue
    antes = arq.read_text(encoding='utf-8')
    novo = re.sub(r'^import org\.joml\.Matrix3x2fStack;\n', '', antes, flags=re.M)
    novo = re.sub(r'\b((?:this\.)?\w+)\.method_51448\(\)', NOME + r'.of(\1)', novo)
    novo = re.sub(r'new Matrix3x2f\(' + re.escape(NOME) + r'\.of\(((?:this\.)?\w+)\)\)', NOME + r'.of(\1).copia()', novo)
    novo = re.sub(r'\bMatrix3x2fStack\b', NOME, novo)
    if novo != antes:
        arq.write_text(novo, encoding='utf-8')
