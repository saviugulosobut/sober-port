"""ResetAll.FILES e final sem valor (os metodos sao vazios no jar).
Sem o final o campo fica null e compila, como no lote 14."""
from pathlib import Path

arq = Path("src/main/java/dev/sober/ResetAll.java")
texto = arq.read_text(encoding="utf-8")
antes = "private static final String[] FILES;"
if antes in texto:
    arq.write_text(texto.replace(antes, "private static String[] FILES;"), encoding="utf-8")
    print("lote16: ResetAll corrigido")
