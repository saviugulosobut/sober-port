"""Lancas: o servidor (ViaBackwards) manda como espada chamada "1.21.x ... Spear".
Desenha texturas proprias e troca o modelo so nesses itens."""
import json, struct, zlib
from pathlib import Path

res = Path('src/main/resources')
MATERIAIS = {
    'wooden': (150, 111, 60), 'stone': (140, 140, 140), 'copper': (214, 122, 80), 'iron': (220, 220, 220),
    'golden': (250, 214, 74), 'diamond': (74, 222, 208), 'netherite': (86, 74, 80)}

def png(arq, px):
    def bloco(t, d):
        return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d))
    linhas = b''.join(b'\0' + bytes(c for x in range(32) for c in px.get((x, y), (0, 0, 0, 0))) for y in range(32))
    arq.write_bytes(b'\x89PNG\r\n\x1a\n' + bloco(b'IHDR', struct.pack('>IIBBBBB', 32, 32, 8, 6, 0, 0, 0))
                    + bloco(b'IDAT', zlib.compress(linhas)) + bloco(b'IEND', b''))

def desenho(cor):
    luz = tuple(min(255, c + 45) for c in cor)
    sombra = tuple(c * 2 // 3 for c in cor)
    px = {}
    # u anda do cabo (baixo-esquerda) ate a ponta (cima-direita); v e a largura
    for x in range(32):
        for y in range(32):
            u, v = (x + 31 - y) / 2, (x - (31 - y))
            if 2 <= u < 22 and -1 <= v <= 1:
                px[x, y] = (137, 103, 55, 255) if v < 1 else (96, 70, 36, 255)
            meia = min((u - 20) * 1.6, (30.5 - u) * 0.9)
            if 21 <= u <= 30.5 and abs(v) <= meia + 0.5:
                px[x, y] = (luz if v < 0 else cor if v == 0 else sombra) + (255,)
    borda = {(x + a, y + b) for x, y in px for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))} - set(px)
    for x, y in borda:
        if 0 <= x < 32 and 0 <= y < 32:
            px[x, y] = (40, 28, 20, 255)
    return px

tex, mod = res / 'assets/soberclient/textures/item', res / 'assets/soberclient/models/item'
tex.mkdir(parents=True, exist_ok=True)
mod.mkdir(parents=True, exist_ok=True)

def mao(rot, pos, s):
    return {'rotation': rot, 'translation': pos, 'scale': [s, s, s / 2]}

for nome, cor in MATERIAIS.items():
    png(tex / (nome + '_spear.png'), desenho(cor))
    (mod / (nome + '_spear.json')).write_text(json.dumps({
        'parent': 'minecraft:item/handheld',
        'textures': {'layer0': 'soberclient:item/%s_spear' % nome},
        'display': {
            'thirdperson_righthand': mao([0, -90, 55], [0, 4, 0.5], 1.6),
            'thirdperson_lefthand': mao([0, 90, -55], [0, 4, 0.5], 1.6),
            'firstperson_righthand': mao([0, -90, 25], [1.13, 3.2, 1.13], 1.25),
            'firstperson_lefthand': mao([0, 90, -25], [1.13, 3.2, 1.13], 1.25)}}))

java = Path('src/main/java/dev/sober')
(java / 'render/SpearModels.java').write_text('''package dev.sober.render;

import java.util.List;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;

public final class SpearModels {
   private static final List<String> MATERIALS = List.of("wooden", "stone", "copper", "iron", "golden", "diamond", "netherite");

   private SpearModels() {
   }

   private static Identifier id(String material) {
      return Identifier.of("soberclient", "item/" + material + "_spear");
   }

   public static void register() {
      ModelLoadingPlugin.register(context -> MATERIALS.forEach(m -> context.addModels(id(m))));
   }

   /** Modelo de lanca para a espada disfarcada, ou null para os outros itens. */
   public static BakedModel find(ItemStack stack) {
      if (!stack.isIn(ItemTags.SWORDS)) {
         return null;
      }

      String name = stack.getName().getString();
      if (!name.startsWith("1.21") || !name.endsWith(" Spear")) {
         return null;
      }

      for (String m : MATERIALS) {
         if (name.toLowerCase(java.util.Locale.ROOT).contains(" " + m + " ")) {
            return MinecraftClient.getInstance().getBakedModelManager().getModel(id(m));
         }
      }

      return null;
   }
}
''', encoding='utf-8')

(java / 'mixin/SpearModelMixin.java').write_text('''package dev.sober.mixin;

import dev.sober.render.SpearModels;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemRenderer.class})
public abstract class SpearModelMixin {
   @Inject(
      method = {"method_4019"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void sober$spear(ItemStack stack, World world, LivingEntity entity, int seed, CallbackInfoReturnable<BakedModel> cir) {
      BakedModel spear = SpearModels.find(stack);
      if (spear != null) {
         cir.setReturnValue(spear);
      }
   }
}
''', encoding='utf-8')

arq = res / 'sober-donut.mixins.json'
s = arq.read_text(encoding='utf-8')
if 'SpearModelMixin' not in s:
    arq.write_text(s.replace('"NameProtectMixin"', '"NameProtectMixin",\n    "SpearModelMixin"'), encoding='utf-8')

arq = java / 'SoberClient.java'
s = arq.read_text(encoding='utf-8')
if 'SpearModels' not in s:
    antes = '      Module.bindClient();\n'
    assert antes in s
    arq.write_text(s.replace(antes, antes + '      dev.sober.render.SpearModels.register();\n'), encoding='utf-8')
