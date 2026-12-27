fill ~ ~1 ~ ~15 ~12 ~15 minecraft:air
fill ~ ~ ~ ~15 ~ ~15 minecraft:polished_andesite
fill ~2 ~ ~2 ~13 ~ ~13 minecraft:light_gray_concrete
fill ~2 ~1 ~2 ~13 ~9 ~13 minecraft:white_concrete
fill ~3 ~1 ~3 ~12 ~8 ~12 minecraft:air
fill ~2 ~9 ~2 ~13 ~9 ~13 minecraft:white_concrete
fill ~7 ~1 ~2 ~8 ~3 ~2 minecraft:air
fill ~4 ~2 ~2 ~5 ~3 ~2 minecraft:glass
fill ~4 ~2 ~13 ~5 ~3 ~13 minecraft:glass
fill ~10 ~2 ~2 ~11 ~3 ~2 minecraft:glass
fill ~10 ~2 ~13 ~11 ~3 ~13 minecraft:glass
setblock ~5 ~8 ~5 minecraft:cobweb
setblock ~10 ~8 ~10 minecraft:cobweb
setblock ~3 ~8 ~12 minecraft:cobweb
fill ~3 ~5 ~3 ~12 ~5 ~12 minecraft:smooth_stone
fill ~3 ~1 ~3 ~3 ~5 ~3 minecraft:ladder[facing=south]
fill ~6 ~6 ~2 ~9 ~8 ~2 minecraft:white_concrete
fill ~7 ~6 ~2 ~8 ~8 ~2 minecraft:red_concrete
fill ~6 ~7 ~2 ~9 ~7 ~2 minecraft:red_concrete
fill ~10 ~1 ~6 ~12 ~1 ~6 minecraft:white_wool
setblock ~12 ~2 ~6 minecraft:light_gray_carpet
fill ~10 ~1 ~9 ~12 ~1 ~9 minecraft:white_wool
setblock ~12 ~2 ~9 minecraft:light_gray_carpet
fill ~10 ~1 ~11 ~12 ~1 ~11 minecraft:white_wool
setblock ~12 ~2 ~11 minecraft:light_gray_carpet
fill ~10 ~6 ~6 ~12 ~6 ~6 minecraft:white_wool
setblock ~12 ~7 ~6 minecraft:light_gray_carpet
fill ~10 ~6 ~9 ~12 ~6 ~9 minecraft:white_wool
setblock ~12 ~7 ~9 minecraft:light_gray_carpet
fill ~10 ~6 ~11 ~12 ~6 ~11 minecraft:white_wool
setblock ~12 ~7 ~11 minecraft:light_gray_carpet
setblock ~3 ~1 ~12 minecraft:chest{LootTable:"minecraft:chests/simple_dungeon"}
setblock ~4 ~1 ~12 minecraft:brewing_stand
setblock ~5 ~1 ~12 minecraft:cauldron
setblock ~3 ~6 ~12 minecraft:chest{LootTable:"minecraft:chests/stronghold_corridor"}
fill ~5 ~ ~5 ~7 ~ ~9 minecraft:red_concrete_powder
setblock ~5 ~9 ~8 minecraft:redstone_lamp
setblock ~10 ~9 ~8 minecraft:sea_lantern
summon minecraft:zombie ~8 ~1 ~8
summon minecraft:zombie ~5 ~1 ~14
setblock ~11 ~1 ~12 minecraft:chest{LootTable:"necropolis:botin"}
execute positioned ~6 ~1 ~8 run function necropolis:invocar/cirujano_jefe
execute positioned ~8 ~1 ~8 unless entity @e[tag=nz_jefe,distance=..200] run function necropolis:invocar/cirujano_jefe
