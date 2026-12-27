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
- Camada de GPU parte 1 (`compat/gpu`): `GpuTexture`, `GpuTextureView`, `GpuBuffer`, `GpuBufferSlice`, `Std140Builder`, `Amostrador`, `GpuQuery`, enums. Ainda não ligada a nenhum arquivo.

Erros: sem mudança desde o Backdrop (1791 em 207 arquivos).

## Próximo passo: camada de GPU parte 2
Uso completo em `reports/gpu.txt`.
1. `RenderPipeline` (builder, Snippet, defines, blend, profundidade) e `DepthTestFunction`, `BlendFunction`.
2. Compilação GLSL: resolver `#moj_import` (Fog, DynamicTransforms, Projection), blocos uniformes e samplers. Ler os shaders em `reports/shaders.txt`.
3. `GpuDevice`, `CommandEncoder`, `RenderPass`, restaurando o estado do GL.
4. Script que troca os imports (`class_12137` -> `Amostrador`, `class_10799` -> pipelines).

## Depois
- `SdfText`, texto no `DrawContext`, movimento do jogador (`class_10185`), `MathHelper.sin/cos`, atalhos.
- Recursos inexistentes na 1.21.1 (lança, diálogos): recriar, não remover.
- Mixins, `fabric.mod.json`, access widener, testes no jogo.

## A conferir no jogo
- `AFTER_ENTITIES` no lugar de `BEFORE_TRANSLUCENT`.
- `VIEW_OFFSET_Z_LAYERING` nas linhas com profundidade do `Render3D`.
- Ordem de desenho, filtro das texturas e shader das formas do menu.
- O vidro do `Backdrop` pode borrar também o HUD já desenhado.
