# Theme, Gfx e below_name (pode rodar mais de uma vez)
def sub(f, a, b):
    p = 'src/main/java/' + f
    s = open(p, encoding='utf-8').read()
    if b and b in s:
        return
    if a in s:
        open(p, 'w', encoding='utf-8').write(s.replace(a, b, 1))


T='dev/sober/gui/Theme.java'
sub(T,'import net.minecraft.class_342.class_11734;\n','')
sub(T,'public static class_11734 fieldFormatter()','public static java.util.function.BiFunction<String, Integer, net.minecraft.text.OrderedText> fieldFormatter()')
P='dusk/Plates.java'
sub(P,'instanceof AbstractClientPlayerEntity var17 ? var17.method_74193() : null;','instanceof AbstractClientPlayerEntity var17 ? belowName(var17) : null;')
sub(P,'   void paint(DrawContext var1, Entity var2,','''   /** Texto "abaixo do nome" do placar, como o jogo 1.21.1 monta. */
   private static Text belowName(AbstractClientPlayerEntity player) {
      var board = player.getScoreboard();
      var objective = board.getObjectiveForSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.BELOW_NAME);
      if (objective == null) {
         return null;
      }

      var score = net.minecraft.scoreboard.ReadableScoreboardScore.getFormattedScore(
         board.getScore(player, objective),
         objective.getNumberFormatOr(net.minecraft.scoreboard.number.StyledNumberFormat.EMPTY));
      return Text.empty().append(score).append(net.minecraft.screen.ScreenTexts.SPACE).append(objective.getDisplayName());
   }

   void paint(DrawContext var1, Entity var2,''')
G='dusk/cord/Gfx.java'
sub(G,'GpuBuffer vertices = pipeline.getVertexFormat().uploadImmediateVertexBuffer(mesh.getBuffer());','GpuBuffer vertices = Sistema.getDevice().createBuffer(() -> "Sober vertices", GpuBuffer.VERTEX, mesh.getBuffer());')
sub(G,'''            if (pass != null) {
               pass.close();
            }
         } catch''','''            if (pass != null) {
               pass.close();
            }

            vertices.close();
         } catch''')
