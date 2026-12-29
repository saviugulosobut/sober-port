"""Metodos que vieram vazios no .jar: som do clima e modo celular."""
from pathlib import Path

java = Path('src/main/java')

def trocar(nome, antes, depois):
    arq = java / nome
    s = arq.read_text(encoding='utf-8')
    if antes in s:
        arq.write_text(s.replace(antes, depois), encoding='utf-8')
    else:
        assert depois in s, nome

trocar('dusk/air/o.java',
       'private static boolean allowed(MinecraftClient var0) {\n      return false;\n   }',
       'private static boolean allowed(MinecraftClient var0) {\n      return var0.world != null && var0.player != null && Atmosphere.WEATHER.enabled() && Atmosphere.WEATHER.sound.enabled();\n   }')

m = 'dev/sober/util/MobilePerformance.java'
trocar(m, 'private static final boolean ANDROID = false;',
       'private static final boolean ANDROID = System.getenv("ANDROID_ROOT") != null\n      || System.getenv("POJAV_NATIVEDIR") != null;')
trocar(m, 'public static boolean isAndroid() {\n      return false;', 'public static boolean isAndroid() {\n      return ANDROID;')
trocar(m, 'public static boolean active() {\n      return false;', 'public static boolean active() {\n      return ANDROID;')

# Relatorio: quem usa o evento de entidade surgindo
usa = [str(a) for a in java.rglob('*.java') if 'boolean onEntitySpawn(' in a.read_text(encoding='utf-8')]
Path('reports/entidade.md').write_text('\n'.join(sorted(usa)) + '\n', encoding='utf-8')
