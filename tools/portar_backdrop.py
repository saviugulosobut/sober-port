# Efeito de vidro (Backdrop) para a 1.21.1
import pathlib
import re

shaders = pathlib.Path('src/main/resources/assets/sober/shaders/core')
vidro = shaders / 'liquid_glass.fsh'
f = vidro.read_text(encoding='utf-8')
if '#version 330' in f:
    f = f.replace('#version 330', '#version 150')
    f = f.replace('#moj_import <minecraft:dynamictransforms.glsl>', 'uniform vec4 ColorModulator;')
    vidro.write_text(f, encoding='utf-8')
    (shaders / 'liquid_glass_dense.fsh').write_text(f.replace('#version 150', '#version 150\n#define YS_DENSE'), encoding='utf-8')
    base = (shaders / 'sdf_shape.json').read_text(encoding='utf-8')
    for nome in ('liquid_glass', 'liquid_glass_dense'):
        (shaders / f'{nome}.json').write_text(base.replace('sober:sdf_shape', f'sober:{nome}'), encoding='utf-8')

lote = pathlib.Path('src/main/java/dev/sober/gui/GuiBatch.java')
f = lote.read_text(encoding='utf-8')
if 'submitShader' not in f:
    f = f.replace('this.submit(context, null, color, false);', 'this.submit(context, null, color, null);')
    f = f.replace('this.submit(context, texture, color, false);', 'this.submit(context, texture, color, null);')
    f = f.replace('this.submit(context, texture, color, true);', 'this.submit(context, texture, color, Sombreadores::sdf);')
    f = f.replace('   private void submit(DrawContext context, Identifier texture, int color, boolean sdf) {',
                  '   void submitShader(DrawContext context, java.util.function.Supplier<net.minecraft.client.gl.ShaderProgram> shader, Identifier texture, int color) {\n'
                  '      this.submit(context, texture, color, shader);\n   }\n\n'
                  '   private void submit(DrawContext context, Identifier texture, int color, java.util.function.Supplier<net.minecraft.client.gl.ShaderProgram> shader) {')
    f = f.replace('if (sdf) {', 'if (shader != null) {').replace('setShader(Sombreadores::sdf);', 'setShader(shader);')
    lote.write_text(f, encoding='utf-8')

arq = pathlib.Path('src/main/java/dev/sober/gui/Backdrop.java')
f = arq.read_text(encoding='utf-8')
if 'RenderPipeline' in f:
    f = re.sub(r'^import (com\.mojang\.blaze3d\.|net\.minecraft\.class_|java\.util\.OptionalInt)[\w.]*;\n', '', f, flags=re.M)
    f = f.replace('import dev.sober.SoberClient;\n', 'import dev.sober.SoberClient;\nimport dev.sober.compat.Copia;\nimport dev.sober.compat.Sombreadores;\n')
    f = re.sub(r'   private static final RenderPipeline GLASS.*?private static int glassState;\n', '', f, flags=re.S)
    ini = f.index('   private static SimpleFramebuffer sized(')
    fim = f.index('   public static boolean glass(DrawContext')
    f = f[:ini] + '''   private static boolean glassReady() {
      return Sombreadores.vidro() != null && Sombreadores.vidroDenso() != null;
   }

''' + f[fim:]
    f = f.replace('var1.method_71639() != null', 'var1.getColorAttachment() > 0')
    f = re.sub(r'\.use\((\w+(?:\[\d\])?)\.method_30277\(\), \1\.method_71639\(\)\)', r'.use(\1.getColorAttachment())', f)
    f = re.sub(r'blit\((\w+), (\w+\[\w+\])\.method_71639\(\)\)', r'Copia.desenhar(\1, \2)', f)
    f = re.sub(r'sized\(\s*([\w\[\]]+), "[^"]*" \+ \w+, ', r'Copia.ajustar(\1, ', f)
    f = f.replace('.method_71639()', '.getColorAttachment()')
    f = re.sub(r'\bGpuTextureView (var\d+)', r'int \1', f)
    f = f.replace('var20.submitTextured(var0, var9 ? GLASS_DENSE : GLASS, ID,',
                  'var20.submitShader(var0, var9 ? Sombreadores::vidroDenso : Sombreadores::vidro, ID,')
    ini = f.index('   private static final class Texture extends AbstractTexture {')
    f = f[:ini] + '''   private static final class Texture extends AbstractTexture {
      private int attachment;

      void use(int id) {
         this.attachment = id;
      }

      @Override
      public int getGlId() {
         return this.attachment;
      }

      @Override
      public void load(net.minecraft.resource.ResourceManager manager) {
      }

      @Override
      public void clearGlId() {
      }

      @Override
      public void close() {
      }
   }
}
'''
    arq.write_text(f, encoding='utf-8')
