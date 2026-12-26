package dusk.light;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AfterEntities;

public final class Entry implements ClientModInitializer {
   public void onInitializeClient() {
      WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)var0 -> s.drawWorldMask());
   }
}
