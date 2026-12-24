fill ~ ~1 ~ ~15 ~16 ~15 minecraft:air
fill ~ ~ ~ ~15 ~ ~15 minecraft:grass_block
fill ~1 ~1 ~1 ~6 ~3 ~6 minecraft:iron_bars[east=true,west=true,north=true,south=true]
fill ~2 ~1 ~2 ~5 ~3 ~5 minecraft:air
setblock ~3 ~1 ~3 minecraft:bone_block
fill ~9 ~1 ~1 ~14 ~3 ~6 minecraft:iron_bars[east=true,west=true,north=true,south=true]
fill ~10 ~1 ~2 ~13 ~3 ~5 minecraft:air
setblock ~11 ~1 ~3 minecraft:bone_block
fill ~1 ~1 ~9 ~6 ~3 ~14 minecraft:iron_bars[east=true,west=true,north=true,south=true]
fill ~2 ~1 ~10 ~5 ~3 ~13 minecraft:air
setblock ~3 ~1 ~11 minecraft:bone_block
fill ~9 ~1 ~9 ~14 ~3 ~14 minecraft:iron_bars[east=true,west=true,north=true,south=true]
fill ~10 ~1 ~10 ~13 ~3 ~13 minecraft:air
setblock ~11 ~1 ~11 minecraft:bone_block
fill ~3 ~1 ~6 ~4 ~2 ~6 minecraft:air
summon minecraft:zombie_horse ~3 ~1 ~3
summon minecraft:zombie ~11 ~1 ~11
setblock ~12 ~1 ~3 minecraft:chest{LootTable:"necropolis:botin"}
summon minecraft:zombie ~8 ~1 ~8
summon minecraft:zombie ~5 ~1 ~14
execute positioned ~8 ~1 ~8 run function necropolis:invocar/perro
execute positioned ~7 ~1 ~8 run function necropolis:invocar/perro
