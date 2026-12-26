package dev.sober.modules.sc;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.Setting;

public final class ScModuleList extends ScWidget {
   public final Setting<ScModuleList.Sort> sort;
   public final Setting<Boolean> info;

   public ScModuleList() {
      super("Module List", "Active modules on a glass card.", 6, 6, true, false);
      this.group("Module List");
      this.sort = this.add(new EnumSetting<>("Sort", "How the list is ordered.", ScModuleList.Sort.Length));
      this.info = this.add(new BoolSetting("Module Info", "Shows each module's extra info next to its name.", true));
      this.style();
   }

   public static enum Sort {
      Length,
      Alphabetical;
   }
}
