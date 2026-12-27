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
- Camada de GPU parte 1: texturas, buffers, `Std140Builder`, `Amostrador`, `GpuQuery`
- Camada de GPU parte 2: `RenderPipeline`, `Compilador` (GLSL e `#moj_import`), `GpuDevice`, `CommandEncoder`, `RenderPass`, `Sistema`, `Alvo`, e `tools/portar_gpu.py`

Erros: 1103 em 201 arquivos (antes 1791 em 207). Nenhum em `dev/sober/compat`.

## Próximo passo
1. `class_10799` (RenderPipelines do jogo, usado no desenho 2D): trocar pelas chamadas do `DrawContext` da 1.21.1.
2. Erros restantes de GPU nos arquivos que usam a camada (`dusk/air`, `dusk/light`, `ShaderOverlay`): `VertexFormatElement`, `method_1234` (resize), `method_31924` (tipo de índice), projeção.

## Depois
- `SdfText`, texto no `DrawContext`, movimento do jogador (`class_10185`), `MathHelper.sin/cos`, atalhos.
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
