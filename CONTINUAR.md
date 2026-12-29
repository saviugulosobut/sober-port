# Port do Sober Client para 1.21.1: onde paramos

Objetivo: portar TUDO do Sober, sem remover nada sem autorização. Partes difíceis primeiro.

## ATENÇÃO: o .jar original tem métodos vazios
Conferido no bytecode do .jar do Release `v1`: vários métodos são só `return`. Não foi o port nem o descompilador.
- `Config`: `load`, `save`, `apply`, `resetTo`, `backup` (não carrega nem salva configurações).
- `ModuleManager`: `onTick`, `onRender`, `pollKeybinds` e outros eventos.
- `ConfigSlots`: `save`, `delete`, `rename` e outros.
- `ResetAll`: `capture`, `run` (e `moveFiles` devolve `null`).
- Compilar não faz essas partes funcionarem. É preciso um .jar completo ou reescrever (decidir com o dono).

## Como funciona
- `src/main/java` e `src/main/resources`: código (nomes Yarn 1.21.1) e recursos originais do .jar.
- Push em `src/`, `tools/` ou no workflow compila no GitHub Actions.
- Relatórios em `reports/` (`compile.log` tem a lista completa). `alvo.txt` com 0 erros não vale se `resumo.md` mostrar erro de sintaxe.
- Os scripts `tools/portar_*.py` já foram aplicados e rodam de novo a cada build (lotes 8 a 40 rodam sozinhos).
- Antes de editar o workflow, ler a versão atual do `main` (duas sessões já se atropelaram).
- Atualizar este arquivo a cada erro consertado.

## Correções (uma por uma)
1. `Items` (`portar_lote8.py`): totem e pérola trocam o modelo em `ItemRenderer.getModel`; modelos registrados em `Entry`. 69 -> 67 erros (confirmado).
2. `q` (`portar_lote9.py`): a textura da máscara vem de `RenderLayer.startDrawing`; o acessor `M1677` saiu (substituído). 67 -> 60 erros (confirmado).
3. `w`, `s`, `M1670`, `M1671`, `M1672` (`portar_lote10.py`): brilho usa `VertexConsumerProvider` no lugar do submit collector. Os 60 erros de javac sumiram (confirmado); apareceram 25 erros de accessors, que antes estavam escondidos.
4. Accessors (`portar_lote11.py`): 24 alvos `field_XXXX`/`method_XXXX` trocados por nomes Yarn; `getFov` agora devolve `double`. Sobrou 1 erro (confirmado).
5. `GlassAccess` (`portar_lote12.py`): o vidro de `StreamGlass` e `Liquid` é desenhado por `compat/Vidro` (confirmado).
6. `Smooth.brandTexture` (`portar_lote13.py`): "missing return" deixado pelo descompilador (confirmado).
7. `Config` (`portar_lote14.py`): campos sem inicialização ficam `null`, como no .jar (confirmado).
8. `EventBus.register` (`portar_lote15.py`): relança `var9` no lugar de `Throwable failure` (confirmado).
9. `ResetAll.FILES` (`portar_lote16.py`): sem `final`, fica `null`. **`compileJava` com 0 erros** (confirmado).

## Feito (compila; nada foi testado no jogo)
- Matriz 2D, teclado, mouse, `Render3D`, eventos de desenho e HUD
- `GuiBatch`, `GuiQuads`, `Smooth`, `Backdrop`, shaders `sdf_shape` e `liquid_glass`, camada de GPU
- Clima (`dusk/air` g, t, u), `ToyRenderer`, movimento do jogador, chapéu e asas
- `portar_lote.py` a `portar_lote7.py`: atalhos, cores, `Equipment`, barcos, fontes, skins, registros, casts, glint

## Próximo passo
1. Alvos de mixin que o compilador só avisa (`warning:` no `compile.log`) e que quebram ao abrir o jogo: os `Cannot find target method` / `Unable to locate` primeiro, depois `reports/mixins.md`, `method = {"method_XXXX"}` e `M1674` (mira a 1.21.11 e ficou sem uso).
2. `fabric.mod.json` (ainda pede 1.21.11?), access widener e gerar o .jar (`gradle build`).
3. NanoVG (`BeatsCard`, `NvgCanvas`): não vem no jogo; no Android precisa de natives.

## Depois
- Testes no jogo.
- Lanças (`SpearSwapModule`): não existem na 1.21.1, decidir com o dono.

## A conferir no jogo
- Vidro dos cartões (`Vidro`): posição, orientação da imagem e recorte.
- Modelos de totem e pérola (todos os estilos).
- Máscara do brilho: recorte pela textura (itens, mobs).
- Brilho em mobs, drops, braço e item na mão; efeitos de tela (fogo) podem ficar por baixo do brilho.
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
