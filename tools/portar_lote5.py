#!/usr/bin/env python3
"""Lote 5: erros simples. Pode rodar mais de uma vez."""
from pathlib import Path

JAVA = Path('src/main/java')
TROCAS = {
    'FieldKit.java': [
        # conserta as duas linhas que a 1a versão trocou sem precisar
        ('near(p, lx.range.get())', 'near(p, l.range.get())'),
        ('Math.max(radius, lx.range.get())', 'Math.max(radius, l.range.get())'),
        ('posx -> !near(posx, l.range.get())', 'posx -> !near(posx, lx.range.get())'),
        ('|| l.match(mc.world.getBlockState(posx))', '|| lx.match(mc.world.getBlockState(posx))')],
    'Plates.java': [('comparingDouble(var0 -> -var0.dist)', 'comparingDouble((Plates.Card var0) -> -var0.dist)')],
    'SeedCarvers.java': [
        ('chunk.method_28510()', 'chunk.getOrCreateCarvingMask(net.minecraft.world.gen.GenerationStep.Carver.AIR)'),
        ('.method_30976()', '.getCarversForStep(net.minecraft.world.gen.GenerationStep.Carver.AIR)'),
        ('import net.minecraft.class_11897;\n', ''),
        ('class_11897.method_74159(registries)', 'registries.get(net.minecraft.registry.RegistryKeys.BIOME)')],
    'UiSounds.java': [('SoundEvents.field_54891', 'SoundEvents.BLOCK_BUBBLE_COLUMN_BUBBLE_POP')],
    'DropdownScreen.java': [(
        'this.client.getSkinProvider().method_73544(this.client.getGameProfile(), false);',
        '() -> this.client.getSkinProvider().getSkinTextures(this.client.getGameProfile());')],
}
for arq in JAVA.rglob('*.java'):
    texto = novo = arq.read_text(encoding='utf-8')
    for de, para in TROCAS.get(arq.name, []):
        novo = novo.replace(de, para)
    if novo != texto:
        arq.write_text(novo, encoding='utf-8')
        print('lote5:', arq.name)
