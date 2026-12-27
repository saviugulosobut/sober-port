# Port do Sober Client para 1.21.1: onde paramos

Objetivo: portar TUDO do Sober, sem remover nada sem autorização. Partes difíceis primeiro.

## Como funciona
- `src/main/java` e `src/main/resources`: código (nomes Yarn 1.21.1) e recursos originais do .jar.
- Push em `src/`, `tools/` ou no workflow compila no GitHub Actions.
- Relatórios em `reports/`. `alvo.txt` com 0 erros não vale se `resumo.md` mostrar erro de sintaxe.
- Os scripts `tools/portar_*.py` já foram aplicados e rodam de novo a cada build.

## Feito (compila; nada foi testado no jogo)
- Matriz 2D, teclado e mouse (`dev/sober/compat`)
- `Render3D`, eventos de desenho no mundo e HUD
- `GuiBatch`, `GuiQuads`, `Smooth`, `Backdrop`
- Shaders `sdf_shape` e `liquid_glass`
- Camada de GPU partes 1 e 2, e `tools/portar_gpu.py`
- `portar_api.py`: trig, câmera, resize, `getPos`, `getWorld`, `drawText`, `play`, hotbar (`selectedSlot`), `isKeyPressed`

Erros: 835 em 161 arquivos (antes 944 em 188).

## Próximo passo
1. Framegraph e estados de render que não existem na 1.21.1 (`class_9909`, `class_9960`, `class_10055`, `class_11659`): ligar o desenho direto nos eventos de mundo e reescrever os renderers. Atinge `dusk/air`, `dusk/light`, `ShaderOverlay`, `VisualTrio`.
2. Movimento do jogador (`class_10185`, 23 erros) e `class_9848` (vira `ColorHelper.Argb`, conferir os métodos usados).
3. `VertexFormatElement.byId` em `dusk/air/Format.java`.

## Depois
- `SdfText`, texto no `DrawContext`, atalhos.
- Recursos inexistentes na 1.21.1 (lança, diálogos): recriar, não remover.
- Mixins, `fabric.mod.json`, access widener, testes no jogo.

## A conferir no jogo
- `AFTER_ENTITIES` no lugar de `BEFORE_TRANSLUCENT`.
- `VIEW_OFFSET_Z_LAYERING` nas linhas com profundidade do `Render3D`.
- Ordem de desenho, filtro das texturas e shader das formas do menu.
- O vidro do `Backdrop` pode borrar também o HUD já desenhado.
- Log "Sober: falha no shader": compilação GLSL só acontece no jogo.
- `Sistema.setShaderFog` mantém a neblina trocada até outra chamada: ver se precisa zerar por frame.
- O cache de pipelines não é limpo no recarregamento de recursos (F3+T).
