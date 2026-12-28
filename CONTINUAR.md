# Port do Sober Client para 1.21.1: onde paramos

Objetivo: portar TUDO do Sober, sem remover nada sem autorização. Partes difíceis primeiro.

## Como funciona
- `src/main/java` e `src/main/resources`: código (nomes Yarn 1.21.1) e recursos originais do .jar.
- Push em `src/`, `tools/` ou no workflow compila no GitHub Actions.
- Relatórios em `reports/` (`tipos.txt`: erros com a linha de código). `alvo.txt` com 0 erros não vale se `resumo.md` mostrar erro de sintaxe.
- Os scripts `tools/portar_*.py` já foram aplicados e rodam de novo a cada build.
- Antes de editar o workflow, ler a versão atual do `main` (duas sessões já se atropelaram).

## Feito (compila; nada foi testado no jogo)
- Matriz 2D, teclado e mouse (`dev/sober/compat`)
- `Render3D`, eventos de desenho no mundo e HUD
- `GuiBatch`, `GuiQuads`, `Smooth`, `Backdrop`, shaders `sdf_shape` e `liquid_glass`
- Camada de GPU e `tools/portar_gpu.py`
- `portar_api.py`, `portar_java.py` e `portar_lote.py`: trocas mecânicas
- Clima (`dusk/air` g, t, u) com `dev/sober/compat/quadro` e `M1788`
- `ToyRenderer`, `ToyHook`, movimento do jogador (`compat/Teclas`)
- Chapéu (`festive` x, r, w, Bounds) e asas (`feather` d, e, w) com `compat/Boneco`
- Atalhos, recorte do `OverlayCanvas`, cores (`compat/Cor`), `Equipment`

Erros: 433 em 108 arquivos.

## Próximo passo
1. `Dialogs` (40 erros; recriar, não remover), `dusk/light` (w, s), `ShaderOverlay`.
2. `Username` (inclui o único erro de tipo genérico em `tipos.txt`), `DropdownScreen`, `Fonts`.
3. Renderers restantes: `dusk/wearhooks` (M1790, Steps), `VisualTrio`.

## Depois
- `SdfText`, texto no `DrawContext`.
- Recursos inexistentes na 1.21.1 (lança, diálogos): recriar, não remover.
- Mixins com alvos `method_XXXX`, `fabric.mod.json`, access widener, testes no jogo.

## A conferir no jogo
- O javac não valida alvos de mixin: `M1788`, `ToyHook`, `SneakPlayerMixin` (o de veículo usa `require = 0`), `tick` dos mixins de `KeyboardInput`.
- `ElytraSwap` olha o movimento atual, não o último enviado. `Teclas.aplicar` ignora "correr".
- Chapéu: encaixe com capacete, cabeça de mob e outros itens (caixas fixas).
- Asas: textura das penas (mipmaps e filtro), brilho, raiz com capa e peitoral.
- Bonecos: prévia no menu e brilho do palco.
- Clima: posição no frame, profundidade do próprio alvo, modo Fabulous, cores e sol.
- `AFTER_ENTITIES` no lugar de `BEFORE_TRANSLUCENT`; `VIEW_OFFSET_Z_LAYERING` no `Render3D`.
- Menu: ordem de desenho, filtro das texturas, shader das formas; o `Backdrop` pode borrar o HUD.
- Recorte do `OverlayCanvas` com escala da tela.
- Log "Sober: falha no shader": GLSL só compila no jogo.
- `Sistema.setShaderFog` mantém a neblina trocada; o cache de pipelines não é limpo no F3+T.
