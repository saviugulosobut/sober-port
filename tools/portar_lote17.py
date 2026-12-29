"""Menu de configs: botoes dos slots (vinham vazios) e nulos que derrubavam o jogo."""
import re
from pathlib import Path

base = Path('src/main/java/dev/sober/gui')
TIP = '(String)((Object[])null)'

arq = base / 'SettingsPane.java'
s = arq.read_text(encoding='utf-8')
s = s.replace(TIP + '[var7]', '""').replace('MenuKit.fit(null, var4 - 110', 'MenuKit.fit("", var4 - 110')
arq.write_text(s, encoding='utf-8')

arq = base / 'DropdownScreen.java'
s = arq.read_text(encoding='utf-8')
if 'renameSlot' not in s:
    def troca(a, b):
        global s
        assert s.count(a) == 1, a
        s = s.replace(a, b)

    troca(TIP + '[var8]', '""')
    troca('" modules  -  " + null', '" modules"')
    troca('this.renaming && 0 == var15', 'this.renaming && this.renameSlot == var15')
    troca('private String renameBuffer = "";', 'private String renameBuffer = "";\n   private int renameSlot;\n   private int deleteSlot = -1;\n   private long deleteAt;')
    troca('this.renameBuffer = ConfigSlots.name(var1);', 'this.renameSlot = var1;\n      this.renameBuffer = ConfigSlots.name(var1);')
    troca('this.renaming = false;\n      configs();', 'this.renaming = false;\n      ConfigSlots.rename(this.renameSlot, this.renameBuffer);')
    novo = '''private void configAction(int action, Object target) {
      int slot = target instanceof Integer i ? i : -1;
      if (action == 6) {
         int free = ConfigSlots.firstEmpty();
         if (free < 0) {
            say("Os 5 slots estao cheios.");
         } else {
            ConfigSlots.save(free);
         }
      } else if (action == 5) {
         int free = ConfigSlots.firstEmpty();
         if (free < 0 || !ConfigSlots.importJson(free, this.client.keyboard.getClipboard())) {
            say("Nao importei: copie um codigo SC- e deixe um slot livre.");
         } else {
            say("Importado. Aperte LOAD para usar.");
         }
      } else if (slot >= 0 && action == 0) {
         ConfigSlots.save(slot);
         say("Salvo.");
      } else if (slot >= 0 && action == 1) {
         ConfigSlots.activate(slot);
         say("Carregado.");
      } else if (slot >= 0 && action == 2) {
         this.client.keyboard.setClipboard(ConfigSlots.export(slot));
         say("Codigo copiado.");
      } else if (slot >= 0 && action == 4) {
         if (this.deleteSlot == slot && System.currentTimeMillis() - this.deleteAt < 3000L) {
            ConfigSlots.delete(slot);
            this.deleteSlot = -1;
         } else {
            this.deleteSlot = slot;
            this.deleteAt = System.currentTimeMillis();
            say("Aperte DELETE de novo para apagar.");
         }
      }
   }

   private void say(String text) {
      if (this.client.player != null) {
         this.client.player.sendMessage(net.minecraft.text.Text.literal("[Sober] " + text), false);
      }
   }
'''
    s, n = re.subn(r'private void configAction\(int var1, Object var2\) \{.*?\n   \}\n', lambda m: novo, s, flags=re.S)
    assert n == 1
    arq.write_text(s, encoding='utf-8')
