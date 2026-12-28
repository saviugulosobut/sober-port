package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.modules.AutoTool;
import dev.sober.modules.FastUse;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import java.util.Properties;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

public final class PlayerTools {
   static final PlayerTools.Fire fire = new PlayerTools.Fire();
   static final PlayerTools.Roles roles = new PlayerTools.Roles();
   static final AutoTool tool = new AutoTool();
   static final FastUse fast = new FastUse();
   static final Module[] items = new Module[]{tool, fast, fire, roles};
   static boolean loading;
   static final int[] keys;
   static final boolean[] down;
   static final boolean[] active;
   static boolean joined;

   static void register(ModuleManager var0) {
      for (Module var4 : items) {
         var0.add(var4);
      }
   }

   public static float offset(float var0) {
      return fire.isActive() ? var0 - (100 - fire.height.get()) * 0.0038F : var0;
   }

   public static Text label(PlayerListEntry var0, Text var1) {
      if (roles.isActive() && var1 != null) {
         ClientPlayerEntity var2 = MinecraftClient.getInstance().player;
         if (var2 != null && var0.getProfile().getId().equals(var2.getUuid())) {
            PlayerTools.Rank var3 = roles.rank.get();

            int var4 = switch (var3) {
               case Developer -> 13012223;
               case Owner -> 16737637;
               case Staff -> 5627903;
               case Admin -> 16750683;
               case Moderator -> 5890209;
               case Helper -> 7710719;
            };
            return Text.literal("").append(Text.literal("[Preview · " + var3 + "] ").withColor(var4)).append(var1);
         } else {
            return var1;
         }
      } else {
         return var1;
      }
   }

   static void load(Properties var0) {
      loading = true;

      try {
         for (Module var4 : items) {
            String var5 = "player." + var4.name + ".";

            try {
               var4.setKey(Integer.parseInt(var0.getProperty(var5 + "key", "-1")));
            } catch (NumberFormatException var15) {
            }

            for (Setting var7 : var4.getSettings()) {
               String var8 = var0.getProperty(var5 + var7.name);
               if (var8 != null) {
                  try {
                     var7.load(JsonParser.parseString(var8));
                  } catch (RuntimeException var14) {
                  }
               }
            }

            var4.setEnabledSilently(Boolean.parseBoolean(var0.getProperty(var5 + "enabled", "false")));
         }
      } finally {
         loading = false;
      }
   }

   static void save(Properties var0) {
      for (int var1 = 0; var1 < items.length; var1++) {
         Module var2 = items[var1];
         String var3 = "player." + var2.name + ".";
         var0.setProperty(var3 + "key", var2.getKey() + "");
         var0.setProperty(var3 + "enabled", var2.isActive() + "");

         for (Setting var5 : var2.getSettings()) {
            var0.setProperty(var3 + var5.name, var5.save().toString());
         }
      }
   }

   public static void tick(MinecraftClient var0) {
      if (var0.player != null && var0.world != null) {
         joined = true;
         boolean var1 = false;

         for (int var2 = 0; var2 < items.length; var2++) {
            Module var3 = items[var2];
            int var4 = var3.getKey();
            boolean var5 = var4 >= 32 && var4 <= 348 && InputUtil.isKeyPressed(var0.getWindow().getHandle(), var4);
            if (keys[var2] != var4) {
               keys[var2] = var4;
               var1 = true;
            } else if (var5 && !down[var2] && var0.currentScreen == null && var0.isWindowFocused()) {
               var3.toggle();
            }

            down[var2] = var5;
            if (active[var2] != var3.isActive()) {
               active[var2] = var3.isActive();
               var1 = true;
            }
         }

         if (var1) {
            Dusk.save();
         }

         if (var0.currentScreen == null && var0.isWindowFocused()) {
            if (tool.isActive()) {
               tool.onTick();
            }

            if (fast.isActive()) {
               fast.onTick();
            }
         }
      } else {
         if (joined) {
            tool.onGameLeft();
         }

         joined = false;
      }
   }

   static {
      for (Module var3 : items) {
         for (Setting var5 : var3.getSettings()) {
            var5.onChanged(var0 -> {
               if (!loading) {
                  Dusk.save();
               }
            });
         }
      }

      keys = new int[4];
      down = new boolean[4];
      active = new boolean[4];
   }

   public static final class Fire extends Module {
      final IntSetting height = new IntSetting("Fire height (%)", "Height of the first-person flames. 100 is vanilla.", 30, 0, 100);

      Fire() {
         super("Low Fire", "Lower the fire overlay without changing fire in the world.", Category.VISUALS);
         this.add(this.height);
      }
   }

   static enum Rank {
      Developer,
      Owner,
      Staff,
      Admin,
      Moderator,
      Helper;
   }

   public static final class Roles extends Module {
      final EnumSetting<PlayerTools.Rank> rank = new EnumSetting<>("Role", "Only your own Tab entry changes.", PlayerTools.Rank.Developer);

      Roles() {
         super("Fake Roles", "Preview a local role beside your name in Tab.", Category.DONUT);
         this.add(this.rank);
      }
   }
}
