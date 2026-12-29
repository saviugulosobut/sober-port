package dev.sober;

import com.mojang.logging.LogUtils;
import dev.sober.gui.MenuOptions;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dusk.Cameras;
import dusk.Dusk;
import dusk.PlayerTools;
import dusk.air.o;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

public class SoberClient implements ClientModInitializer {
   public static final Logger LOG = LogUtils.getLogger();
   public static final ModuleManager MODULES = new ModuleManager();
   public static final Config CONFIG = new Config(MODULES);
   public static MenuOptions MENU;
   private boolean screenOpen;

   static boolean migrate() {
      return false;
   }

   public void onInitializeClient() {
      Module.bindClient();
      dev.sober.render.SpearModels.register();
      MENU = new MenuOptions();
      ClickGuiKey.register();
      dusk.bridge.Eventos.register();
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
         Cameras.tick(var0);
         PlayerTools.tick(var0);
         ClickGuiKey.tick(var0);
         o.tick(var0);
         CONFIG.tick(var0);
         MODULES.pollKeybinds(var0);
         // No celular o jogo costuma ser morto sem fechar direito: salva ao sair de uma tela
         boolean open = var0.currentScreen != null;
         if (this.screenOpen && !open && var0.world != null) {
            CONFIG.save();
         }

         this.screenOpen = open;
      });
      // Depois de todos os entrypoints terem registrado os modulos
      net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
         // O Click GUI precisa estar na lista para aparecer no menu e ter as opcoes salvas
         if (!MODULES.all().contains(MENU)) {
            MODULES.add(MENU);
         }

         try {
            MENU.migrate();
         } catch (RuntimeException e) {
            LOG.error("Sober: falha ao preparar o menu", e);
         }

         ResetAll.capture();
         CONFIG.load();
         lightModeOnce();
      });
      net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(client -> CONFIG.save());
      Dusk.register(MODULES);
   }

   /** Desfaz uma vez o visual pesado que uma versao anterior salvou; depois a escolha e do jogador. */
   private static void lightModeOnce() {
      Path mark = FabricLoader.getInstance().getConfigDir().resolve("sober-modo-leve");
      if (!Files.exists(mark)) {
         MENU.format.set(MenuOptions.Format.Standard);
         MENU.blur.set(false);
         MENU.shimmer.set(false);
         CONFIG.save();

         try {
            Files.createFile(mark);
         } catch (IOException e) {
            LOG.warn("Sober: nao consegui marcar o modo leve", e);
         }
      }
   }
}
