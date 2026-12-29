# Handlers de mixin com problema

- src/main/java/dusk/camhooks/CameraMixin.java @Inject net.minecraft.client.render.Camera.method_19321: parametros Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF, o alvo recebe Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF
- src/main/java/dusk/impact/PearlGone.java @Inject net.minecraft.client.world.ClientWorld.method_2945: parametros ILnet/minecraft/entity/Entity/RemovalReason;, o alvo recebe ILnet/minecraft/entity/Entity$RemovalReason;
- src/main/java/dusk/wearhooks/M1423.java @Inject net.minecraft.client.render.entity.PlayerEntityRenderer.<init>: parametros Lnet/minecraft/client/render/entity/EntityRendererFactory/Context;Z, o alvo recebe Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;Z
- src/main/java/dusk/wearhooks/M1791.java @Inject net.minecraft.client.render.entity.PlayerEntityRenderer.<init>: parametros Lnet/minecraft/client/render/entity/EntityRendererFactory/Context;Z, o alvo recebe Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;Z
