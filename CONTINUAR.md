# Port do Sober Client para 1.21.1: onde paramos

Objetivo: portar TUDO do Sober, sem remover nada sem autorização. Partes difíceis primeiro.

## Como funciona
- `src/main/java` e `src/main/resources`: código (nomes Yarn 1.21.1) e recursos originais do .jar.
- Push em `src/`, `tools/` ou no workflow compila no GitHub Actions.
- Relatórios em `reports/` (`tipos.txt`: erros com a linha de código). `alvo.txt` com 0 erros não vale se `resumo.md` mostrar erro de sintaxe.
- Os scripts `tools/portar_*.py` já foram aplicados e rodam de novo a cada build.

## Feito (compila; nada foi testado no jogo)
- Matriz 2D, teclado e mouse (`dev/sober/compat`)
- `Render3D`, eventos de desenho no mundo e HUD
- `GuiBatch`, `GuiQuads`, `Smooth`, `Backdrop`, shaders `sdf_shape` e `liquid_glass`
- Camada de GPU e `tools/portar_gpu.py`
- `portar_api.py` e `portar_java.py`: trocas mecânicas
- Clima (`dusk/air` g, t, u) com `dev/sober/compat/quadro` e `M1788`
- `ToyRenderer` e `ToyHook` (modelo para os outros renderers)
- Movimento do jogador: `dev/sober/compat/Teclas` no lugar do `PlayerInput`, `tools/portar_teclas.py`

Erros: 591 em 125 arquivos.

## Próximo passo
1. Renderers sem estado de render (`class_10055`, `class_11659`, `class_10017`): `dusk/feather`, `dusk/festive`, `dusk/wearhooks`, `dusk/light`, `ShaderOverlay`, `VisualTrio`.
2. Equippable (`class_10192`, `field_54196`), `class_9848` (`ColorHelper.Argb`), atalhos (`method_1417`, `method_1433`).
3. `VertexFormatElement.byId` em `dusk/air/Format.java`; vértices em `dusk/cord/Gfx.java`.

## Depois
- `SdfText`, texto no `DrawContext`.
- Recursos inexistentes na 1.21.1 (lança, diálogos): recriar, não remover.
- Mixins com alvos `method_XXXX`, `fabric.mod.json`, access widener, testes no jogo.

## A conferir no jogo
- O javac não valida alvos de mixin: `M1788`, `ToyHook`, `SneakPlayerMixin` (o de veículo usa `require = 0` e falha em silêncio), `tick` dos mixins de `KeyboardInput`.
- `ElytraSwap` olha o movimento atual, não o último enviado ao servidor.
- `Teclas.aplicar` ignora "correr" e recalcula o movimento só se a direção mudar.
- Bonecos: prévia no menu (posição, recorte, iluminação) e brilho do palco.
- Clima: posição no frame, profundidade do próprio alvo, modo Fabulous, cores e sol.
- `AFTER_ENTITIES` no lugar de `BEFORE_TRANSLUCENT`; `VIEW_OFFSET_Z_LAYERING` no `Render3D`.
- Menu: ordem de desenho, filtro das texturas, shader das formas; o `Backdrop` pode borrar o HUD.
- Log "Sober: falha no shader": GLSL só compila no jogo.
- `Sistema.setShaderFog` mantém a neblina trocada; o cache de pipelines não é limpo no F3+T.
