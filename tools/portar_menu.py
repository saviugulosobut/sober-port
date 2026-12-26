# Base do menu: Smooth e chamadas de textura/imagem usadas no projeto todo
import pathlib
import re

raiz = pathlib.Path('src/main/java')
for arq in raiz.rglob('*.java'):
    if arq.parent.name == 'compat':
        continue
    antes = arq.read_text(encoding='utf-8')
    f = re.sub(r'\b(\w+)\.method_25293\(\s*class_10799\.field_56883,\s*', r'dev.sober.compat.Gui2D.textura(\1, ', antes)
    f = re.sub(r'(?<![\w.])(\w+(?:\.\w+)?)\.method_61940\(', r'dev.sober.compat.Imagem.lerArgb(\1, ', f)
    f = re.sub(r'(?<![\w.])(\w+(?:\.\w+)?)\.method_61941\(', r'dev.sober.compat.Imagem.gravarArgb(\1, ', f)
    f = re.sub(r'((?:MinecraftClient\.getInstance\(\)|\w+)\.getWindow\(\))\.method_4495\(\)', r'(int)\1.getScaleFactor()', f)
    if arq.parent.as_posix().endswith('dev/sober/gui'):
        f = re.sub(r'(\.(?:submitTextured|submit)\(\w+, )(?:class_10799\.field_56883|SDF), ', r'\1', f)
    if f != antes:
        arq.write_text(f, encoding='utf-8')

arq = raiz / 'dev/sober/gui/Smooth.java'
f = arq.read_text(encoding='utf-8')
if 'RenderPipeline' in f:
    f = re.sub(r'^import (com\.mojang\.blaze3d\.(pipeline|textures)|net\.minecraft\.class_)[\w.]*;\n', '', f, flags=re.M)
    f = re.sub(r'   private static final RenderPipeline SDF = .*?\.build\(\);\n', '', f, flags=re.S)
    # PENDENTE: portar o shader core/sdf_shape; ate la vale o desenho por textura do proprio Sober
    ini = f.index('   private static boolean sdfReady() {')
    fim = f.index('   private static boolean sdf(DrawContext')
    f = (f[:ini] + '   private static boolean sdfReady() {\n      // PENDENTE: shader SDF ainda nao portado para a 1.21.1\n'
         + '      return sdfState > 0;\n   }\n\n' + f[fim:])
    ini = f.index('   private static final class LinearTexture')
    f = f[:ini] + '}\n'
    f = f.replace('MinecraftClient.getInstance().getTextureManager().registerTexture(var0, new Smooth.LinearTexture(var0::toString, var1));',
                  '''NativeImageBackedTexture texture = new NativeImageBackedTexture(var1);
      MinecraftClient.getInstance().getTextureManager().registerTexture(var0, texture);
      texture.setFilter(true, false);
      texture.bindTexture();
      RenderSystem.texParameter(3553, 10242, 33071);
      RenderSystem.texParameter(3553, 10243, 33071);''')
    f = f.replace('import java.util.function.Supplier;\n', '')
    arq.write_text(f, encoding='utf-8')
