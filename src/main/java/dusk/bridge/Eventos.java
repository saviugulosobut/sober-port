package dusk.bridge;

import dev.sober.module.Module;
import dev.sober.render.Render3D;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.BlockPos;

/**
 * Desenho, chunk e bloco para os modulos do Addons. Os de BaseFindingPort.PORTED
 * ja recebem esses eventos, por isso ficam de fora.
 */
public final class Eventos {
   private static final Map<Class<?>, Boolean> DESENHA = new HashMap<>();
   private static Render3D renderer;

   private Eventos() {
   }

   public static void register() {
      WorldRenderEvents.LAST.register(context -> render());
      ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> each(m -> m.onChunkLoad(chunk)));
   }

   public static void blockUpdate(BlockPos pos, BlockState before, BlockState after) {
      each(m -> m.onBlockUpdate(pos, before, after));
   }

   private static boolean wants(Module m) {
      return !BaseFindingPort.PORTED.contains(m) && m.isActive();
   }

   private static void each(Consumer<Module> action) {
      for (Module m : Addons.items) {
         if (wants(m)) {
            try {
               action.accept(m);
            } catch (RuntimeException e) {
               System.err.println("[Sober] " + m.name + " failed: " + e);
            }
         }
      }
   }

   /** So quem realmente desenha, para nao gastar quadro a toa no celular. */
   private static boolean draws(Module m) {
      return DESENHA.computeIfAbsent(m.getClass(), type -> {
         try {
            return type.getMethod("onRender", Render3D.class).getDeclaringClass() != Module.class;
         } catch (NoSuchMethodException e) {
            return false;
         }
      });
   }

   private static void render() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world == null || mc.player == null || Addons.items.stream().noneMatch(m -> wants(m) && draws(m))) {
         return;
      }

      try {
         if (renderer == null) {
            renderer = new Render3D();
         }

         Camera camera = mc.gameRenderer.getCamera();
         renderer.begin(camera.getPos(), camera.getPitch(), camera.getYaw());
         each(m -> {
            if (draws(m)) {
               m.onRender(renderer);
            }
         });
         renderer.end();
      } catch (RuntimeException e) {
         System.err.println("[Sober] addon render failed: " + e);
      }
   }
}
