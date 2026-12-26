package dusk.cord;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.minecraft.client.gui.DrawContext;

public final class LobbyGlass {
   private static final Liquid scene = new Liquid();
   private static boolean requested;

   public static void lens(DrawContext g, int x, int y, int width, int height) {
      requested = true;
      if (width <= 255 && height <= 255 && width >= 23) {
         dev.sober.compat.Matriz2D.of(g).pushMatrix();
         dev.sober.compat.Matriz2D.of(g).translate(x, y);
         scene.draw(g, 0, width, height, 124);
         dev.sober.compat.Matriz2D.of(g).popMatrix();
      }
   }

   static {
      WorldRenderEvents.END_MAIN.register((EndMain)context -> {
         scene.capture(requested);
         requested = false;
      });
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)mc -> scene.release());
   }
}
