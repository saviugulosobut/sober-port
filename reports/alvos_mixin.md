# Alvos de mixin com problema

- src/main/java/dev/sober/mixin/InGameHudMixin.java @WrapOperation: alvo Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)V nao e chamado em net.minecraft.client.gui.hud.InGameHud.method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V. Chamadas: DrawContext.method_51741=draw(Ljava/lang/Runnable;)V | InGameHud.method_1756=getTextRenderer()L~client/font/TextRenderer;
- src/main/java/dev/sober/mixin/feature/TimerMixin.java @Inject: metodo method_60639(J)I nao existe em net.minecraft.client.render.RenderTickCounter.Dynamic. Mesma assinatura: beginRenderTick=beginRenderTick(J)I
- src/main/java/dusk/lighthooks/M1674.java @Inject: metodo method_73477 nao existe em net.minecraft.client.render.OutlineVertexConsumerProvider. Mesma assinatura: 
- src/main/java/dusk/optics/hooks/BlastDebris.java @Inject: metodo method_73228 nao existe em net.minecraft.client.world.ClientWorld. Mesma assinatura: 

## Metodos de InGameHud que desenham o placar

## @Shadow que nao existem
- src/main/java/dusk/lighthooks/M1674.java: field_61740 nao existe em net.minecraft.client.render.OutlineVertexConsumerProvider

## RenderTickCounter.Dynamic
- field_51958=lastFrameDuration F
- field_51959=tickDelta F
- field_51960=lastDuration F
- field_51961=tickDeltaBeforePause F
- field_51962=prevTimeMillis J
- field_51963=timeMillis J
- field_51964=tickTime F
- field_51965=targetMillisPerTick Lit/unimi/dsi/fastutil/floats/FloatUnaryOperator;
- field_51966=paused Z
- field_51967=tickFrozen Z
- <init>=<init> (FJLit/unimi/dsi/fastutil/floats/FloatUnaryOperator;)V
- method_60640=beginRenderTick (JZ)I
- method_60639=beginRenderTick (J)I
- method_60641=setTimeMillis (J)V
- method_60642=tick (Z)V
- method_60643=tickPaused ()V
- method_60645=tickUnpaused ()V
- method_60644=setTickFrozen (Z)V
- getLastFrameDuration=getLastFrameDuration ()F
- getTickDelta=getTickDelta (Z)F
- getLastDuration=getLastDuration ()F

## Placar (InGameHud)
- renderScoreboardSidebar (Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V usa ['getWidth']
- method_55440 ([Lnet/minecraft/client/gui/hud/InGameHud$SidebarEntry;Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/text/Text;I)V usa ['drawText']
- method_55439 (Lnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/number/NumberFormat;Lnet/minecraft/scoreboard/ScoreboardEntry;)Lnet/minecraft/client/gui/hud/InGameHud$SidebarEntry; usa ['getWidth']
