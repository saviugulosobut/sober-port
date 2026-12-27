# Port do Sober Client para 1.21.1: onde paramos

Objetivo: portar TUDO do Sober, sem remover nada sem autorização. Partes difíceis primeiro.

## Como funciona
- `src/main/java` e `src/main/resources`: código (nomes Yarn 1.21.1) e recursos originais do .jar.
- Push em `src/`, `tools/` ou no workflow compila no GitHub Actions.
- Relatórios em `reports/` (`resumo.md`, `alvo.txt`, `trecho.txt`, `shaders.txt`).
- Os scripts `tools/portar_*.py` já foram aplicados e rodam de novo a cada build.
- `alvo.txt` com 0 erros não vale se `resumo.md` mostrar erro de sintaxe.

## Feito (compila; nada foi testado no jogo)
- Matriz 2D, teclado e mouse (`dev/sober/compat`)
- `Render3D`, eventos de desenho no mundo e HUD
- `GuiBatch`, `GuiQuads`, `Smooth`
- Shader `core/sdf_shape` (GLSL 150 + JSON, registrado em `compat/Sombreadores`)

Erros restantes: 1859 em 208 arquivos.

## Pendente
1. Demais shaders (`reports/shaders.txt`), `Backdrop`, `ShaderOverlay`, `SdfText`.
2. Pacote `dusk`: `air/g`, `air/u`, `light/s`, `wave/f`, `air/t`, `cord/Gfx`.
3. Movimento do jogador (`class_10185`), `MathHelper.sin/cos`, atalhos (`matchesKey/matchesMouse`), texto no `DrawContext`.
4. Recursos inexistentes na 1.21.1 (lança, diálogos): recriar, não remover.
5. Mixins, `fabric.mod.json` (versões e entrypoints), access widener.
6. Testes no jogo.

## A conferir no jogo
- `AFTER_ENTITIES` no lugar de `BEFORE_TRANSLUCENT`.
- `VIEW_OFFSET_Z_LAYERING` nas linhas com profundidade do `Render3D`.
- Ordem de desenho, filtro das texturas e o shader das formas do menu.
