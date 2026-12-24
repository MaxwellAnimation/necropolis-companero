fill ~ ~1 ~ ~15 ~15 ~15 minecraft:air
fill ~ ~ ~ ~15 ~ ~15 minecraft:polished_andesite
fill ~2 ~ ~2 ~13 ~ ~13 minecraft:spruce_planks
fill ~2 ~1 ~2 ~13 ~12 ~13 minecraft:yellow_terracotta
fill ~3 ~1 ~3 ~12 ~11 ~12 minecraft:air
fill ~2 ~12 ~2 ~13 ~12 ~13 minecraft:yellow_terracotta
fill ~7 ~1 ~2 ~8 ~3 ~2 minecraft:air
fill ~4 ~2 ~2 ~5 ~3 ~2 minecraft:glass
fill ~4 ~2 ~13 ~5 ~3 ~13 minecraft:glass
fill ~10 ~2 ~2 ~11 ~3 ~2 minecraft:glass
fill ~10 ~2 ~13 ~11 ~3 ~13 minecraft:glass
setblock ~5 ~11 ~5 minecraft:cobweb
setblock ~10 ~11 ~10 minecraft:cobweb
setblock ~3 ~11 ~12 minecraft:cobweb
fill ~3 ~4 ~3 ~12 ~4 ~12 minecraft:spruce_planks
fill ~4 ~6 ~2 ~5 ~7 ~2 minecraft:glass
fill ~10 ~6 ~2 ~11 ~7 ~2 minecraft:glass
fill ~3 ~8 ~3 ~12 ~8 ~12 minecraft:spruce_planks
fill ~4 ~10 ~2 ~5 ~11 ~2 minecraft:glass
fill ~10 ~10 ~2 ~11 ~11 ~2 minecraft:glass
fill ~3 ~1 ~3 ~3 ~8 ~3 minecraft:ladder[facing=south]
fill ~10 ~1 ~6 ~12 ~1 ~6 minecraft:red_wool
fill ~10 ~1 ~11 ~12 ~1 ~11 minecraft:red_wool
fill ~10 ~5 ~6 ~12 ~5 ~6 minecraft:red_wool
fill ~10 ~5 ~11 ~12 ~5 ~11 minecraft:red_wool
fill ~10 ~9 ~6 ~12 ~9 ~6 minecraft:red_wool
fill ~10 ~9 ~11 ~12 ~9 ~11 minecraft:red_wool
setblock ~4 ~5 ~12 minecraft:chest{LootTable:"necropolis:botin"}
setblock ~4 ~9 ~12 minecraft:chest{LootTable:"necropolis:botin"}
summon minecraft:zombie ~8 ~1 ~8
summon minecraft:zombie ~5 ~1 ~14
execute positioned ~6 ~1 ~8 run function necropolis:invocar/muerto
execute positioned ~8 ~1 ~6 run function necropolis:invocar/muerto
