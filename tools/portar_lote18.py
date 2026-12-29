"""Notifications vinha vazio: avisos vao para a tela do jogo (simples, sem animacao)."""
from pathlib import Path

arq = Path('src/main/java/dev/sober/gui/Notifications.java')
s = arq.read_text(encoding='utf-8')

push = 'public static void push(String var0, String var1, Notifications.Type var2) {\n'
toggled = 'public static void toggled(Module var0) {\n'
if push + '   }' in s:
    s = s.replace(push + '   }', push + '''      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player != null) {
         boolean chat = var2 == Notifications.Type.WARNING || var2 == Notifications.Type.ERROR;
         mc.player.sendMessage(net.minecraft.text.Text.literal("[" + var0 + "] " + var1), !chat);
      }
   }''')
if toggled + '   }' in s:
    s = s.replace(toggled + '   }', toggled + '''      if (!(var0 instanceof dev.sober.module.BusModule bus) || bus.notificationsOn()) {
         push(var0.name, var0.isActive() ? "ligado" : "desligado", Notifications.Type.INFO);
      }
   }''')
arq.write_text(s, encoding='utf-8')
