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
- Shaders `sdf_shape` e `liquid_glass` (duas variantes)

Erros restantes: 1791 em 207 arquivos.

## Próximo passo: camada de GPU
Vários arquivos (`dusk/air/g`, `light/Pipelines`, `cord/Shaders`, `cord/Liquid`, `util/ShaderOverlay`...) usam a API de GPU da 1.21.11. Em vez de reescrever um a um, criar em `dev/sober/compat/gpu` equivalentes sobre OpenGL (LWJGL):
1. Levantar todos os métodos usados de `com.mojang.blaze3d.{pipeline,buffers,systems,textures}`, `RenderPipelines` (class_10799) e samplers (class_12137).
2. `GpuTexture`, `GpuTextureView`, `GpuBuffer`, `GpuBufferSlice`, `Std140Builder`, sampler.
3. `RenderPipeline` (builder, defines, blend, profundidade) com compilação GLSL, resolvendo `#moj_import` e os blocos uniformes.
4. `GpuDevice`, `CommandEncoder`, `RenderPass`, `GpuQuery`, restaurando o estado do GL depois.
5. Trocar os imports por script.

## Depois
- `SdfText`, texto no `DrawContext`, movimento do jogador (`class_10185`), `MathHelper.sin/cos`, atalhos.
- Recursos inexistentes na 1.21.1 (lança, diálogos): recriar, não remover.
- Mixins, `fabric.mod.json`, access widener, testes no jogo.

## A conferir no jogo
- `AFTER_ENTITIES` no lugar de `BEFORE_TRANSLUCENT`.
- `VIEW_OFFSET_Z_LAYERING` nas linhas com profundidade do `Render3D`.
- Ordem de desenho, filtro das texturas e shader das formas do menu.
- O vidro do `Backdrop` pode borrar também o HUD já desenhado.
