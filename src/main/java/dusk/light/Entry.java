package dusk.light;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AfterEntities;

public final class Entry implements ClientModInitializer {
   public void onInitializeClient() {
      ModelLoadingPlugin.register(ctx -> {
         for (int i = 0; i <= 37; i++) {
            ctx.addModels(Identifier.of("dusk", "item/v2_" + i));
         }
      });
      WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)var0 -> s.drawWorldMask());
   }
}
