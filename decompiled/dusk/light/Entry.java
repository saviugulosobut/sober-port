package dusk.light;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.BeforeTranslucent;

public final class Entry implements ClientModInitializer {
   public void onInitializeClient() {
      WorldRenderEvents.BEFORE_TRANSLUCENT.register((BeforeTranslucent)var0 -> s.drawWorldMask());
   }
}
