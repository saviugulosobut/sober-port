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
- Push em `src/`, `tools/` ou no workflow compila no GitHub Actions e gera o .jar (artefato `sober-port-jar`).
- Relatórios em `reports/`: `compile.log`, `build_fim.txt`, `alvos_mixin.md` (alvos e `@Shadow` conferidos no jar da 1.21.1).
- Os scripts `tools/portar_*.py` rodam de novo a cada build (lotes 8 a 40 rodam sozinhos).
- Antes de editar o workflow, ler a versão atual do `main` (duas sessões já se atropelaram).
- Atualizar este arquivo a cada erro consertado.

## Correções
1 a 7. `portar_lote8.py` a `portar_lote14.py`: `Items`, máscara do brilho, brilho sem submit collector, accessors, `GlassAccess`, `Smooth`, `Config`.
8. `EventBus.register` (`portar_lote15.py`) e 9. `ResetAll.FILES` (`portar_lote16.py`): `compileJava` com 0 erros.
10. Access widener convertido para `named`; `gradle build` gera o .jar.
11. Mixins na 1.21.1: `M1787`, `M1692`, `M1693`, `ClearFog`, `Strength` (brilho do encantamento via `RenderSystem`), `Light` (mapa de luz na CPU), barco, envio de pacotes e placar.
12. `M1674` saiu do `sober-light.mixins.json` (mirava a 1.21.11, sem uso; o arquivo continua). `BlastDebris` ficou com `require = 0` (inativo, não há destroços na 1.21.1).

`TimerMixin` aparece em `alvos_mixin.md`, mas é falso positivo (classe interna).

## Próximo passo
1. Abrir o jogo com o .jar (e Fabric API) e mandar o log se fechar. O conferidor não valida parâmetros dos handlers nem pontos como `ordinal`.
2. NanoVG (`BeatsCard`, `NvgCanvas`): não vem no .jar; no Android precisa de natives.
3. Métodos vazios: decidir com o dono.

## Depois
- Lanças (`SpearSwapModule`): não existem na 1.21.1, decidir com o dono.

## A conferir no jogo
- Fullbright, neblina em água/lava, brilho do encantamento, placar (FakeStats), barco, onda de choque e clima.
- Vidro dos cartões (`Vidro`): posição, orientação da imagem e recorte.
- Modelos de totem e pérola (todos os estilos).
- Máscara do brilho: recorte pela textura (itens, mobs).
- Brilho em mobs, drops, braço e item na mão; efeitos de tela (fogo) podem ficar por baixo do brilho.
- `M1672`, `M1673`, `M1695` e `Speed`: alvos de mixin novos. O acessor `getGuiRenderer`, sem uso, saiu.
- Modo leve (celular fraco): menu `Standard`, `Background Blur` e `Shimmer` desligados (`lookVersion` 7).
- `ClearRain`, `M1786`, `PlateEntity`, `SkyHook` e `TotemPop`: alvos de mixin novos.
- Danças: pose, camadas da skin e armadura; `Steps` zera cabeça, tronco, braços e pernas antes de cada `setAngles`.
- `M1788`, `ToyHook`, `SneakPlayerMixin`, mixins de `KeyboardInput`.
- Lote 2: opções de camelo husk, náutilo e happy ghast viraram condição fixa; `method_71048` virou `context.draw()` (suposição); elytra sem a checagem de blocos que deixam planar.
- `ElytraSwap` olha o movimento atual, não o último enviado. `Teclas.aplicar` ignora "correr".
- Chapéu, asas, bonecos e clima: posição, textura, brilho e cores.
- `AFTER_ENTITIES` no lugar de `BEFORE_TRANSLUCENT`; `VIEW_OFFSET_Z_LAYERING` no `Render3D`.
- Menu: ordem de desenho, filtro das texturas, `Backdrop`, recorte do `OverlayCanvas`.
- Log "Sober: falha no shader"; `Sistema.setShaderFog` mantém a neblina; cache de pipelines no F3+T.
