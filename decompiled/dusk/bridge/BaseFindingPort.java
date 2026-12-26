package dusk.bridge;

import dev.sober.SoberClient;
import dev.sober.gui.ScWidgets;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.modules.LightFinder;
import dev.sober.modules.PlayerESP;
import dev.sober.modules.SpawnerBeam;
import dev.sober.modules.SusChunks;
import dev.sober.modules.sc.NameProtect;
import dev.sober.modules.sc.ScWidget;
import dev.sober.render.Render3D;
import dev.sober.util.LightLeak;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Load;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class BaseFindingPort implements ClientModInitializer {
   static final List<Module> PORTED = new ArrayList<>();
   private static Render3D renderer;

   public void onInitializeClient() {
      port(new PlayerESP());
      port(new LightFinder());
      port(new SusChunks());
      port(new SpawnerBeam());
      removeOldHud();

      for (ScWidget var2 : ScWidgets.create()) {
         Addons.add(var2);
      }

      NameProtect var3 = new NameProtect();
      Addons.add(var3);
      ScWidgets.remember(var3);
      ScWidgets.load();
      WorldRenderEvents.END_MAIN.register((EndMain)var0 -> render());
      ClientChunkEvents.CHUNK_LOAD.register((Load)(var0, var1) -> {
         for (Module var3x : PORTED) {
            if (var3x.isActive()) {
               try {
                  var3x.onChunkLoad(var1);
               } catch (RuntimeException var5) {
                  report(var3x, var5);
               }
            }
         }
      });
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> LightLeak.clear());
      HudElementRegistry.addLast(Identifier.of("sober", "ported_sus_chunks"), (var0, var1) -> {
         try {
            SusChunks.renderHud(var0);
         } catch (RuntimeException var3x) {
         }
      });
      HudElementRegistry.addLast(Identifier.of("sober", "sc_hud"), (var0, var1) -> {
         try {
            ScWidgets.render(var0);
         } catch (RuntimeException var3x) {
            System.err.println("[Sober] SC HUD failed: " + var3x);
         }
      });
   }

   private static void removeOldHud() {
      try {
         Field var0 = ModuleManager.class.getDeclaredField("modules");
         var0.setAccessible(true);
         List var1 = (List)var0.get(SoberClient.MODULES);
         var1.removeIf(var0x -> {
            String var1x = var0x.getClass().getName();
            if (var1x.equals("dusk.StreamHud$Player") || var1x.equals("dusk.StreamHud$Songs")) {
               try {
                  if (var0x.isActive()) {
                     var0x.setEnabled(false);
                  }
               } catch (RuntimeException var4) {
               }

               return true;
            } else if (var1x.startsWith("dusk.cord.ClientWidgets$") && !var1x.equals("dusk.cord.ClientWidgets$Creamy")) {
               try {
                  var0x.setEnabledSilently(false);
               } catch (RuntimeException var3) {
               }

               return true;
            } else {
               return false;
            }
         });
      } catch (RuntimeException | ReflectiveOperationException var2) {
         System.err.println("[Sober] could not remove the old HUD: " + var2);
      }

      disableOldWidgets();
   }

   private static void disableOldWidgets() {
      try {
         Class var0 = Class.forName("dusk.cord.ClientWidgets");
         Field var1 = var0.getDeclaredField("active");
         var1.setAccessible(true);
         Object var2 = var1.get(null);
         if (var2 == null) {
            return;
         }

         for (String var6 : new String[]{"hud", "fps", "coords", "cps", "keyboard"}) {
            Field var7 = var0.getDeclaredField(var6);
            var7.setAccessible(true);
            Object var8 = var7.get(var2);
            if (var8 instanceof Module var9) {
               var9.setEnabledSilently(false);
            }

            if (var6.equals("hud") && var8 != null) {
               Field var16 = var8.getClass().getDeclaredField("tiles");
               var16.setAccessible(true);
               if (var16.get(var8) instanceof Map var11) {
                  for (Object var14 : var11.values()) {
                     if (var14 instanceof Module var12) {
                        var12.setEnabledSilently(false);
                     }
                  }
               }
            }
         }
      } catch (RuntimeException | ReflectiveOperationException var15) {
         System.err.println("[Sober] could not switch off the old HUD widgets: " + var15);
      }
   }

   private static void port(Module var0) {
      PORTED.add(var0);
      Addons.add(var0);
   }

   private static void render() {
      MinecraftClient var0 = MinecraftClient.getInstance();
      if (var0.world != null && var0.player != null) {
         boolean var1 = false;

         for (Module var3 : PORTED) {
            if (var3.isActive()) {
               var1 = true;
               break;
            }
         }

         if (var1) {
            try {
               if (renderer == null) {
                  renderer = new Render3D();
               }

               Camera var8 = var0.gameRenderer.getCamera();
               renderer.begin(var8.getCameraPos(), var8.getPitch(), var8.getYaw());

               for (Module var4 : PORTED) {
                  if (var4.isActive()) {
                     try {
                        var4.onRender(renderer);
                     } catch (RuntimeException var6) {
                        report(var4, var6);
                     }
                  }
               }

               renderer.end();
            } catch (RuntimeException var7) {
               System.err.println("[Sober] ported render failed: " + var7);
            }
         }
      }
   }

   public static void onBlockUpdate(BlockPos var0, BlockState var1, BlockState var2) {
      for (Module var4 : PORTED) {
         if (var4.isActive()) {
            try {
               var4.onBlockUpdate(var0, var1, var2);
            } catch (RuntimeException var6) {
               report(var4, var6);
            }
         }
      }
   }

   private static void report(Module var0, RuntimeException var1) {
      System.err.println("[Sober] " + var0.name + " failed: " + var1);
   }
}
