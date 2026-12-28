#!/usr/bin/env python3
"""Mascara do brilho: textura da camada sem o RenderSetup da 1.21.11."""
from pathlib import Path

q = Path("src/main/java/dusk/light/q.java")
t = q.read_text()
if "class_12337" in t:
    t = t.replace("import dusk.lighthooks.M1677;\n", "")
    t = t.replace("import net.minecraft.class_12247.class_12337;\n",
        "import dev.sober.compat.gpu.Amostrador;\n"
        "import dev.sober.compat.gpu.FilterMode;\n"
        "import dev.sober.compat.gpu.GpuTexture;\n"
        "import dev.sober.compat.gpu.TextureFormat;\n")
    t = t.replace("class_12337[] var12 = new class_12337[this.runs.size()];",
        "int[] var12 = new int[this.runs.size()];")
    t = t.replace('var12[var13] = (class_12337)((M1677)var14.outline).soberGlow$setup().method_75926().get("Sampler0");',
        "var14.outline.startDrawing();\n"
        "               var12[var13] = RenderSystem.getShaderTexture(0);\n"
        "               var14.outline.endDrawing();")
    t = t.replace("class_12337 var16 = var12[var27];", "int var16 = var12[var27];")
    t = t.replace("if (var16 != null) {", "if (var16 > 0) {")
    t = t.replace('var26.bindTexture("Sampler0", var16.comp_5226(), var16.comp_5227());',
        'var26.bindTexture("Sampler0", new GpuTextureView(GpuTexture.externa(var16, 1, 1, TextureFormat.RGBA8)), Amostrador.de(FilterMode.NEAREST));')
    q.write_text(t)

Path("src/main/java/dusk/lighthooks/M1677.java").unlink(missing_ok=True)
m = Path("src/main/resources/sober-light.mixins.json")
m.write_text(m.read_text().replace('"M1677",', ""))
