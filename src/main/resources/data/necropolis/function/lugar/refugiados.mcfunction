fill ~ ~1 ~ ~15 ~14 ~15 minecraft:air
fill ~ ~ ~ ~15 ~ ~15 minecraft:coarse_dirt
fill ~ ~1 ~ ~15 ~1 ~15 minecraft:spruce_fence outline
fill ~6 ~1 ~ ~9 ~1 ~ minecraft:air
fill ~2 ~1 ~3 ~2 ~1 ~6 minecraft:green_wool
fill ~3 ~2 ~3 ~3 ~2 ~6 minecraft:green_wool
fill ~4 ~1 ~3 ~4 ~1 ~6 minecraft:green_wool
fill ~11 ~1 ~3 ~11 ~1 ~6 minecraft:blue_wool
fill ~12 ~2 ~3 ~12 ~2 ~6 minecraft:blue_wool
fill ~13 ~1 ~3 ~13 ~1 ~6 minecraft:blue_wool
fill ~2 ~1 ~9 ~2 ~1 ~12 minecraft:brown_wool
fill ~3 ~2 ~9 ~3 ~2 ~12 minecraft:brown_wool
fill ~4 ~1 ~9 ~4 ~1 ~12 minecraft:brown_wool
setblock ~8 ~1 ~8 minecraft:campfire
setblock ~12 ~1 ~11 minecraft:chest{LootTable:"necropolis:botin"}
setblock ~12 ~1 ~12 minecraft:barrel{LootTable:"necropolis:botin"}
setblock ~11 ~1 ~12 minecraft:crafting_table
summon minecraft:villager ~7 ~1 ~7 {Tags:["nz_refugiado"],CustomName:"Refugiado Pedro",PersistenceRequired:1b}
summon minecraft:villager ~9 ~1 ~9 {Tags:["nz_refugiado"],CustomName:"Refugiada Ana",PersistenceRequired:1b}
summon minecraft:villager ~6 ~1 ~10 {Tags:["nz_refugiado"],CustomName:"Refugiado Nico",PersistenceRequired:1b}
execute positioned ~5 ~ ~1 run function necropolis:cartel/poner
execute positioned ~11 ~ ~1 run function necropolis:cartel/poner
