# Port do Sober Client para 1.21.1: onde paramos

Objetivo: portar TUDO do Sober, sem remover nada sem autorização. Partes difíceis primeiro.

## LEIA ANTES: decisões do dono
- **O servidor dele TEM LANÇAS.** Não dizer que "não existem na 1.21.1": o cliente é 1.21.1, mas o servidor manda a lança (ViaBackwards) como espada chamada "1.21.x ... Spear". Todo recurso de lança deve funcionar com esse item.
- **Modo leve.** O celular dele trava: menu `Standard`, sem `Background Blur` e sem `Shimmer`. Não voltar o visual pesado como padrão.
- **NanoVG funciona no celular dele** (testado por ele na 1.21.11). Não tratar como impedimento.
- Ele testa no jogo depois; seguir completando o que falta.

## Lanças (feito, falta testar)
- `SpearSwapModule`: tag de espada + "Spear" no nome; Lunge lido da descrição. Só procura na hotbar.
- `tools/portar_lote19.py`: texturas, modelos, `SpearModels` e `SpearModelMixin`.

## ATENÇÃO: o .jar original tem métodos vazios
Vários métodos do .jar do Release `v1` são só `return` (o `decompiled/` tem os mesmos).
- Já reescritos: `Config`, `ConfigSlots`, `ResetAll`, teclas do `ModuleManager`, `Notifications` (cartões no HUD, versão leve, sem som), modo celular e som do clima (lote41).
- Ainda vazios e visíveis: `ScreenStyle` quase inteiro (visual pesado das telas) e `ModuleChat.toggleLine` (sem chamada).
- Eventos: os `ModuleManager.on*` continuam vazios DE PROPÓSITO. Cada grupo tem o seu: `Addons.tick`, `BaseFindingPort`, `dusk/bridge/Eventos.java`, EventBus (módulos Anubis) e eventos Fabric próprios (`dusk.*`). Não chamar em dobro.
- Sem chamada conhecida: `onEntitySpawn` (ver se algum módulo sobrescreve antes de criar o mixin).

## Como funciona
- `src/main/java` e `src/main/resources`: código (nomes Yarn 1.21.1) e recursos originais do .jar.
- Push em `build.gradle`, `src/`, `tools/` ou no workflow compila no GitHub Actions (artefato `sober-port-jar`).
- Relatórios em `reports/`: `compile.log`, `build_fim.txt`, `alvos_mixin.md`.
- Os scripts `tools/portar_*.py` rodam de novo a cada build (lotes 8 a 99; antes parava no 40 e o 41 nunca rodava).
- Antes de editar o workflow, ler a versão atual do `main`.
- Atualizar este arquivo a cada erro consertado ou decisão do dono.

## Correções
1 a 7. `portar_lote8.py` a `portar_lote14.py`: `Items`, máscara do brilho, brilho sem submit collector, accessors, `GlassAccess`, `Smooth`, `Config`.
8 e 9. `EventBus.register` (lote15) e `ResetAll.FILES` (lote16).
10. Access widener em `named`; `gradle build` gera o .jar.
11. Mixins na 1.21.1: `M1787`, `M1692`, `M1693`, `ClearFog`, `Strength`, `Light`, barco, pacotes e placar.
12. `M1674` saiu do `sober-light.mixins.json`. `BlastDebris` com `require = 0`.
13. Teclas dos módulos; `MenuOptions` na lista; config salva ao fechar tela; modo leve.
14. `Eventos.java`.
15. NanoVG (`BeatsCard`, `NvgCanvas`) com `include` no `build.gradle`; natives vêm do launcher.
16. `TimerMixin`: método agora é `beginRenderTick(J)I`. O aviso que sobra em `alvos_mixin.md` é de alvo FIELD, que o conferidor parece não validar (confirmar no jogo).

Avisos do compilador em mixins não provam erro; conferir em `alvos_mixin.md`.

## Falta
1. Testar no jogo (com Fabric API) e mandar o log se fechar. O conferidor não valida parâmetros dos handlers nem `ordinal`.
2. Testar Spear Swap, o modelo da lança, o cartão do NanoVG, os avisos, o Timer do Speed e o som do clima.
3. Decidir com o dono se vale reescrever o `ScreenStyle` (pesa no celular).

## A conferir no jogo
- Fullbright, neblina em água/lava, brilho do encantamento, placar (FakeStats), barco, onda de choque e clima.
- Vidro dos cartões (`Vidro`): posição, orientação e recorte.
- Modelos de totem e pérola (todos os estilos).
- Máscara do brilho em itens, mobs, drops, braço e item na mão; efeitos de tela (fogo) podem ficar por baixo.
- `M1672`, `M1673`, `M1695`, `Speed`, `ClearRain`, `M1786`, `PlateEntity`, `SkyHook`, `TotemPop`: alvos novos.
- Danças: pose, camadas da skin e armadura; `Steps`.
- `M1788`, `ToyHook`, `SneakPlayerMixin`, mixins de `KeyboardInput`.
- Lote 2: camelo husk, náutilo e happy ghast viraram condição fixa; `method_71048` virou `context.draw()` (suposição); elytra sem checagem de blocos que deixam planar.
- `ElytraSwap` olha o movimento atual. `Teclas.aplicar` ignora "correr".
- Chapéu, asas, bonecos e clima: posição, textura, brilho e cores.
- `AFTER_ENTITIES` no lugar de `BEFORE_TRANSLUCENT`; `VIEW_OFFSET_Z_LAYERING` no `Render3D`.
- Menu: ordem de desenho, filtro das texturas, `Backdrop`, recorte do `OverlayCanvas`.
- Log "Sober: falha no shader"; `Sistema.setShaderFog`; cache de pipelines no F3+T.
