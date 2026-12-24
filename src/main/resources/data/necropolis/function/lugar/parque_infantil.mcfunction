fill ~ ~1 ~ ~15 ~16 ~15 minecraft:air
fill ~ ~ ~ ~15 ~ ~15 minecraft:grass_block
fill ~3 ~1 ~3 ~3 ~6 ~3 minecraft:oak_fence
fill ~8 ~1 ~3 ~8 ~6 ~3 minecraft:oak_fence
fill ~3 ~7 ~3 ~8 ~7 ~3 minecraft:oak_planks
fill ~10 ~1 ~10 ~13 ~1 ~13 minecraft:sand
fill ~3 ~3 ~9 ~3 ~3 ~13 minecraft:red_concrete
fill ~3 ~1 ~9 ~3 ~2 ~9 minecraft:ladder[facing=north]
setblock ~12 ~2 ~12 minecraft:carved_pumpkin[facing=north]
setblock ~5 ~1 ~3 minecraft:skeleton_skull
setblock ~13 ~1 ~3 minecraft:chest{LootTable:"necropolis:botin"}
summon minecraft:zombie ~8 ~1 ~8
summon minecraft:zombie ~5 ~1 ~14
execute positioned ~7 ~1 ~7 run function necropolis:invocar/imitador
