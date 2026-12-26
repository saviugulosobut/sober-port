# Etapa 5: camadas de desenho do Render3D para a 1.21.1
import pathlib
import re

arq = pathlib.Path('src/main/java/dev/sober/render/Render3D.java')
f = arq.read_text(encoding='utf-8')
if 'RenderPipeline' in f:
    f = re.sub(r'^import (com\.mojang\.blaze3d\.|net\.minecraft\.class_)[\w.]+;\n', '', f, flags=re.M)
    f = f.replace('import dev.sober.SoberClient;\n', 'import dev.sober.SoberClient;\nimport dev.sober.compat.Camadas;\nimport dev.sober.compat.Imagem;\n')
    f = re.sub(r'   private static final RenderPipeline \w+ = RenderPipeline\.builder.*?\.build\(\);\n', '', f, flags=re.S)

    ini = f.index('var1[var5] = RenderLayer.method_75940(')
    fim = f.index('            var3.close();', ini)
    f = f[:ini] + 'var1[var5] = Camadas.textura("sober_decal_" + var4 + "_" + var6, var7, false, false, true);\n            }\n\n' + f[fim:]

    ini = f.index('   static {')
    f = f[:ini] + '''   static {
      for (int var0 = 0; var0 < GLOW_KINDS.length; var0++) {
         for (int var1 = 0; var1 < 4; var1++) {
            Identifier var2 = Identifier.of("sober", "dynamic/glow_" + GLOW_KINDS[var0]);
            boolean var3 = (var1 & 2) != 0;
            boolean var4 = (var1 & 1) != 0;
            GLOW[var0 * 4 + var1] = Camadas.textura(
               "sober_glow_" + GLOW_KINDS[var0] + (var3 ? "_xray" : "") + (var4 ? "_tint" : ""), var2, var3, !var4, true);
         }
      }

      for (int var5 = 0; var5 < LOGO_SIZES.length; var5++) {
         Identifier var6 = Identifier.of("sober", "dynamic/logo_mask_" + LOGO_SIZES[var5]);
         LOGOS[var5] = Camadas.textura("sober_logo_" + LOGO_SIZES[var5], var6, true, false, true);
      }

      DEPTH_QUADS = Camadas.cor("sober_depth_quads", false, false, false);
      QUADS = Camadas.cor("sober_quads", true, true, false);
      LINE_QUADS = Camadas.cor("sober_line_quads", true, true, false);
      DEPTH_LINE_QUADS = Camadas.cor("sober_depth_line_quads", false, true, true);
   }
}
'''
    f = f.replace('.method_73477(', '.getBuffer(')
    f = re.sub(r'(\w+)\.method_61940\(', r'Imagem.lerArgb(\1, ', f)
    f = re.sub(r'(\w+)\.method_61941\(', r'Imagem.gravarArgb(\1, ', f)
    arq.write_text(f, encoding='utf-8')
