#!/usr/bin/env python3
"""Accessors de mixin: nomes intermediarios para nomes Yarn 1.21.1."""
from pathlib import Path

J = Path("src/main/java")
NOMES = {
    "dev/sober/combat/mix/SlotAccess.java": {"field_2787": "focusedSlot"},
    "dev/sober/combat/mix/Sync.java": {"method_2911": "syncSelectedSlot"},
    "dev/sober/mixin/BlockCollisionAccessor.java": {"field_23159": "collidable"},
    "dev/sober/mixin/ChunkGeneratorAccessor.java": {"field_39412": "indexedFeaturesListSupplier"},
    "dev/sober/mixin/ChunkLightProviderAccessor.java": {"field_15793": "lightStorage"},
    "dev/sober/mixin/ChunkToNibbleArrayMapAccessor.java": {"field_15791": "arrays"},
    "dev/sober/mixin/ClientWorldAccessor.java": {"field_21526": "lightningTicksLeft", "field_37951": "pendingUpdateManager"},
    "dev/sober/mixin/GameRendererAccessor.java": {"method_3196": "getFov", "method_3202": "shouldRenderBlockOutline"},
    "dev/sober/mixin/InteractionManagerAccessor.java": {"field_3714": "currentBreakingPos", "field_3715": "currentBreakingProgress",
        "field_3716": "blockBreakingCooldown", "field_3717": "breakingBlock", "method_2911": "syncSelectedSlot"},
    "dev/sober/mixin/LightStorageAccessor.java": {"field_15796": "storage"},
    "dev/sober/mixin/PlayerListHudAccessor.java": {"field_2153": "header", "field_2154": "footer"},
    "dusk/lighthooks/M1605.java": {"field_3663": "cuboids", "field_3661": "children"},
    "dusk/playerhooks/MinecraftClientAccessor.java": {"field_1752": "itemUseCooldown"},
    "dusk/wearhooks/M1439.java": {"method_4046": "addFeature"},
}

def editar(arquivo, trocas):
    p = J / arquivo
    t = p.read_text()
    for velho, novo in trocas.items():
        t = t.replace(velho, novo)
    p.write_text(t)

for arquivo, nomes in NOMES.items():
    editar(arquivo, {'("%s")' % v: '("%s")' % n for v, n in nomes.items()})

# getFov devolve double na 1.21.1
editar("dev/sober/mixin/GameRendererAccessor.java", {"float sober$getFov(": "double sober$getFov("})
editar("dev/sober/util/FoglessLines.java",
    {"float fov = ((GameRendererAccessor)mc.gameRenderer)": "float fov = (float)((GameRendererAccessor)mc.gameRenderer)"})
