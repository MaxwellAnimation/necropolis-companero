fill ~ ~1 ~ ~15 ~9 ~15 minecraft:air
fill ~ ~ ~ ~15 ~ ~15 minecraft:polished_andesite
fill ~2 ~ ~2 ~13 ~ ~13 minecraft:oak_planks
fill ~2 ~1 ~2 ~13 ~6 ~13 minecraft:bricks
fill ~3 ~1 ~3 ~12 ~5 ~12 minecraft:air
fill ~2 ~6 ~2 ~13 ~6 ~13 minecraft:bricks
fill ~7 ~1 ~2 ~8 ~3 ~2 minecraft:air
fill ~4 ~2 ~2 ~5 ~3 ~2 minecraft:glass
fill ~4 ~2 ~13 ~5 ~3 ~13 minecraft:glass
fill ~10 ~2 ~2 ~11 ~3 ~2 minecraft:glass
fill ~10 ~2 ~13 ~11 ~3 ~13 minecraft:glass
setblock ~5 ~5 ~5 minecraft:cobweb
setblock ~10 ~5 ~10 minecraft:cobweb
setblock ~3 ~5 ~12 minecraft:cobweb
setblock ~4 ~1 ~6 minecraft:oak_slab[type=top]
setblock ~4 ~1 ~7 minecraft:oak_stairs[facing=north]
setblock ~4 ~1 ~8 minecraft:oak_slab[type=top]
setblock ~4 ~1 ~9 minecraft:oak_stairs[facing=north]
setblock ~4 ~1 ~10 minecraft:oak_slab[type=top]
setblock ~4 ~1 ~11 minecraft:oak_stairs[facing=north]
setblock ~7 ~1 ~6 minecraft:oak_slab[type=top]
setblock ~7 ~1 ~7 minecraft:oak_stairs[facing=north]
setblock ~7 ~1 ~8 minecraft:oak_slab[type=top]
setblock ~7 ~1 ~9 minecraft:oak_stairs[facing=north]
setblock ~7 ~1 ~10 minecraft:oak_slab[type=top]
setblock ~7 ~1 ~11 minecraft:oak_stairs[facing=north]
setblock ~10 ~1 ~6 minecraft:oak_slab[type=top]
setblock ~10 ~1 ~7 minecraft:oak_stairs[facing=north]
setblock ~10 ~1 ~8 minecraft:oak_slab[type=top]
setblock ~10 ~1 ~9 minecraft:oak_stairs[facing=north]
setblock ~10 ~1 ~10 minecraft:oak_slab[type=top]
setblock ~10 ~1 ~11 minecraft:oak_stairs[facing=north]
fill ~4 ~2 ~3 ~11 ~4 ~3 minecraft:green_concrete
setblock ~12 ~1 ~3 minecraft:chest{LootTable:"minecraft:chests/village/village_plains_house"}
setblock ~5 ~6 ~8 minecraft:redstone_lamp
setblock ~10 ~6 ~8 minecraft:sea_lantern
summon minecraft:zombie ~8 ~1 ~8
summon minecraft:zombie ~5 ~1 ~14
summon minecraft:zombie ~10 ~1 ~14
execute positioned ~8 ~1 ~8 unless entity @e[tag=nz_jefe,distance=..200] run function necropolis:invocar/director_jefe
