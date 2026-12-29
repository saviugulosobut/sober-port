package dev.sober;

import com.mojang.logging.LogUtils;
import dev.sober.gui.MenuOptions;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dusk.Cameras;
import dusk.Dusk;
import dusk.PlayerTools;
import dusk.air.o;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import org.slf4j.Logger;

public class SoberClient implements ClientModInitializer {
   public static final Logger LOG = LogUtils.getLogger();
   public static final ModuleManager MODULES = new ModuleManager();
   public static final Config CONFIG = new Config(MODULES);
   public static MenuOptions MENU;

   static boolean migrate() {
      return false;
   }

   public void onInitializeClient() {
      Module.bindClient();
      dev.sober.render.SpearModels.register();
      MENU = new MenuOptions();
      ClickGuiKey.register();
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
         Cameras.tick(var0);
         PlayerTools.tick(var0);
         ClickGuiKey.tick(var0);
         o.tick(var0);
         CONFIG.tick(var0);
         MODULES.pollKeybinds(var0);
      });
      // Depois de todos os entrypoints terem registrado os modulos
      net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
         // O Click GUI precisa estar na lista para aparecer no menu e ter as opcoes salvas
         if (!MODULES.all().contains(MENU)) {
            MODULES.add(MENU);
         }

         // Visual original do menu; o que estiver salvo no config vence
         try {
            MENU.migrate();
            MENU.format.set(MenuOptions.Format.LiquidGlass);
            MENU.blur.set(true);
         } catch (RuntimeException e) {
            LOG.error("Sober: falha ao aplicar o visual do menu", e);
         }

         ResetAll.capture();
         CONFIG.load();
      });
      net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(client -> CONFIG.save());
      Dusk.register(MODULES);
   }
}
