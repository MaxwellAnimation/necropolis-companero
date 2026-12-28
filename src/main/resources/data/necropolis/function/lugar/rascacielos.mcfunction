fill ~ ~1 ~ ~15 ~36 ~15 minecraft:air
fill ~ ~ ~ ~15 ~ ~15 minecraft:polished_andesite
fill ~3 ~1 ~3 ~12 ~30 ~12 minecraft:light_gray_concrete
fill ~4 ~1 ~4 ~11 ~29 ~11 minecraft:air
fill ~7 ~1 ~3 ~8 ~3 ~3 minecraft:air
fill ~4 ~5 ~4 ~11 ~5 ~11 minecraft:smooth_stone
fill ~5 ~7 ~3 ~10 ~7 ~3 minecraft:glass
fill ~5 ~7 ~12 ~10 ~7 ~12 minecraft:glass
setblock ~10 ~6 ~10 minecraft:cobweb
fill ~4 ~10 ~4 ~11 ~10 ~11 minecraft:smooth_stone
fill ~5 ~12 ~3 ~10 ~12 ~3 minecraft:glass
fill ~5 ~12 ~12 ~10 ~12 ~12 minecraft:glass
setblock ~10 ~11 ~10 minecraft:cobweb
fill ~4 ~15 ~4 ~11 ~15 ~11 minecraft:smooth_stone
fill ~5 ~17 ~3 ~10 ~17 ~3 minecraft:glass
fill ~5 ~17 ~12 ~10 ~17 ~12 minecraft:glass
setblock ~10 ~16 ~10 minecraft:cobweb
fill ~4 ~20 ~4 ~11 ~20 ~11 minecraft:smooth_stone
fill ~5 ~22 ~3 ~10 ~22 ~3 minecraft:glass
fill ~5 ~22 ~12 ~10 ~22 ~12 minecraft:glass
setblock ~10 ~21 ~10 minecraft:cobweb
fill ~4 ~25 ~4 ~11 ~25 ~11 minecraft:smooth_stone
fill ~5 ~27 ~3 ~10 ~27 ~3 minecraft:glass
fill ~5 ~27 ~12 ~10 ~27 ~12 minecraft:glass
setblock ~10 ~26 ~10 minecraft:cobweb
fill ~4 ~1 ~4 ~4 ~30 ~4 minecraft:ladder[facing=south]
setblock ~8 ~31 ~8 minecraft:chest{LootTable:"necropolis:botin"}
setblock ~10 ~16 ~8 minecraft:chest{LootTable:"necropolis:botin"}
summon minecraft:zombie ~8 ~11 ~8
summon minecraft:zombie ~8 ~21 ~8
summon minecraft:zombie ~8 ~1 ~8
summon minecraft:zombie ~5 ~1 ~14
execute positioned ~8 ~1 ~8 unless entity @e[tag=nz_jefe,distance=..200] run function necropolis:invocar/alcalde_jefe
