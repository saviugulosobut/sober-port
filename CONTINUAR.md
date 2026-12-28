# Port do Sober Client para 1.21.1: onde paramos

Objetivo: portar TUDO do Sober, sem remover nada sem autorização. Partes difíceis primeiro.

## Como funciona
- `src/main/java` e `src/main/resources`: código (nomes Yarn 1.21.1) e recursos originais do .jar.
- Push em `src/`, `tools/` ou no workflow compila no GitHub Actions.
- Relatórios em `reports/` (`compile.log` tem a lista completa). `alvo.txt` com 0 erros não vale se `resumo.md` mostrar erro de sintaxe.
- Os scripts `tools/portar_*.py` já foram aplicados e rodam de novo a cada build.
- Antes de editar o workflow, ler a versão atual do `main` (duas sessões já se atropelaram).

## Feito (compila; nada foi testado no jogo)
- Matriz 2D, teclado, mouse, `Render3D`, eventos de desenho e HUD
- `GuiBatch`, `GuiQuads`, `Smooth`, `Backdrop`, shaders `sdf_shape` e `liquid_glass`, camada de GPU
- Clima (`dusk/air` g, t, u), `ToyRenderer`, movimento do jogador, chapéu e asas
- `portar_lote.py`, `portar_lote2.py`, `portar_lote3.py`: atalhos, cores, `Equipment`, barcos, fontes, skins, registros, casts

Erros do javac no último relatório: 141. Depois dele: `M1672`, `M1673`, `M1695`, `Speed` e `GameRendererAccessor` (ainda sem compilar).

## Próximo passo
1. Sobras fáceis: imports `class_11719.Identifier` (Fonts, Plates, RegionMap) e `class_304.class_11900` (ClickGuiKey), `Tessellator.method_60827` = `begin` (Gfx), `PlayerSkinDrawer.method_44443` = `draw`.
2. `Dialogs` (recriar, não remover), `dusk/light` (w, s), `ShaderOverlay`, gizmos (`GlyphCanvas`, `FoglessLines`).
3. `gameRenderer.method_70778` (mundo para tela) precisa de uma classe compat.
4. Lanças (`SpearSwapModule`): não existem na 1.21.1, decidir com o dono.

## Depois
- Mixins com alvos `method_XXXX`, `fabric.mod.json`, access widener, testes no jogo.

## A conferir no jogo
- `M1672`, `M1673`, `M1695` (brilho e onda de choque) e `Speed` (velocidade do encantamento): alvos de mixin novos. O acessor `getGuiRenderer`, sem uso, saiu (não existe na 1.21.1).
- Modo leve (celular fraco): menu `Standard`, `Background Blur` e `Shimmer` desligados (`lookVersion` 7); dá para religar no menu.
- `ClearRain`, `M1786` (chuva e neve) e `PlateEntity` (esconder nomes): alvos de mixin novos.
- `SkyHook` (cor do céu, panorama) e `TotemPop` (tamanho do totem): alvos de mixin novos.
- Danças: pose, camadas da skin e armadura; `Steps` zera cabeça, tronco, braços e pernas antes de cada `setAngles`.
- O javac não valida alvos de mixin: `M1788`, `ToyHook`, `SneakPlayerMixin`, mixins de `KeyboardInput` e de barco (agora em `BoatEntity`).
- Lote 2: opções de camelo husk, náutilo e happy ghast viraram condição fixa (essas entidades não existem na 1.21.1); `method_71048` virou `context.draw()` (suposição); elytra sem a checagem de blocos que deixam planar.
- `ElytraSwap` olha o movimento atual, não o último enviado. `Teclas.aplicar` ignora "correr".
- Chapéu, asas, bonecos e clima: posição, textura, brilho e cores.
- `AFTER_ENTITIES` no lugar de `BEFORE_TRANSLUCENT`; `VIEW_OFFSET_Z_LAYERING` no `Render3D`.
- Menu: ordem de desenho, filtro das texturas, `Backdrop`, recorte do `OverlayCanvas`.
- Log "Sober: falha no shader"; `Sistema.setShaderFog` mantém a neblina; cache de pipelines no F3+T.
