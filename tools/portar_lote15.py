"""EventBus.register: "throw failure" (Throwable) nao compila.
Relancar var9 (RuntimeException | Error) mantem o mesmo objeto e os suppressed."""
from pathlib import Path

arq = Path("src/main/java/dev/sober/event/EventBus.java")
texto = arq.read_text(encoding="utf-8")
if "throw failure;" in texto:
    arq.write_text(texto.replace("throw failure;", "throw var9;"), encoding="utf-8")
    print("lote15: EventBus corrigido")
