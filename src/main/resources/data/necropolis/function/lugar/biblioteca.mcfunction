fill ~ ~1 ~ ~15 ~11 ~15 minecraft:air
fill ~ ~ ~ ~15 ~ ~15 minecraft:polished_andesite
fill ~2 ~ ~2 ~13 ~ ~13 minecraft:dark_oak_planks
fill ~2 ~1 ~2 ~13 ~8 ~13 minecraft:stone_bricks
fill ~3 ~1 ~3 ~12 ~7 ~12 minecraft:air
fill ~2 ~8 ~2 ~13 ~8 ~13 minecraft:stone_bricks
fill ~7 ~1 ~2 ~8 ~3 ~2 minecraft:air
fill ~4 ~2 ~2 ~5 ~3 ~2 minecraft:glass
fill ~4 ~2 ~13 ~5 ~3 ~13 minecraft:glass
fill ~10 ~2 ~2 ~11 ~3 ~2 minecraft:glass
fill ~10 ~2 ~13 ~11 ~3 ~13 minecraft:glass
setblock ~5 ~7 ~5 minecraft:cobweb
setblock ~10 ~7 ~10 minecraft:cobweb
setblock ~3 ~7 ~12 minecraft:cobweb
fill ~4 ~1 ~5 ~4 ~5 ~11 minecraft:bookshelf
setblock ~4 ~6 ~8 minecraft:soul_lantern
fill ~7 ~1 ~5 ~7 ~5 ~11 minecraft:bookshelf
setblock ~7 ~6 ~8 minecraft:soul_lantern
fill ~10 ~1 ~5 ~10 ~5 ~11 minecraft:bookshelf
setblock ~10 ~6 ~8 minecraft:soul_lantern
setblock ~12 ~1 ~12 minecraft:lectern
setblock ~3 ~1 ~12 minecraft:chest{LootTable:"necropolis:botin"}
summon minecraft:zombie ~8 ~1 ~8
summon minecraft:zombie ~5 ~1 ~14
execute positioned ~6 ~1 ~8 run function necropolis:invocar/estatua
