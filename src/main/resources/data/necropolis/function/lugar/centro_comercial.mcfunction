fill ~ ~1 ~ ~15 ~14 ~15 minecraft:air
fill ~ ~ ~ ~15 ~ ~15 minecraft:smooth_stone
fill ~1 ~1 ~1 ~14 ~15 ~14 minecraft:light_gray_concrete outline
fill ~2 ~1 ~2 ~13 ~14 ~13 minecraft:air
fill ~1 ~2 ~1 ~14 ~3 ~14 minecraft:glass_pane replace minecraft:air
fill ~2 ~2 ~2 ~13 ~3 ~13 minecraft:air
fill ~1 ~7 ~1 ~14 ~8 ~14 minecraft:glass_pane replace minecraft:air
fill ~2 ~7 ~2 ~13 ~8 ~13 minecraft:air
fill ~1 ~12 ~1 ~14 ~13 ~14 minecraft:glass_pane replace minecraft:air
fill ~2 ~12 ~2 ~13 ~13 ~13 minecraft:air
fill ~2 ~5 ~2 ~13 ~5 ~13 minecraft:polished_andesite
fill ~2 ~10 ~2 ~13 ~10 ~13 minecraft:polished_andesite
fill ~1 ~15 ~1 ~14 ~15 ~14 minecraft:gray_concrete
fill ~7 ~1 ~1 ~8 ~3 ~1 minecraft:air
setblock ~12 ~0 ~12 minecraft:lodestone
setblock ~12 ~5 ~12 minecraft:lodestone
setblock ~12 ~10 ~12 minecraft:lodestone
fill ~3 ~1 ~4 ~6 ~1 ~4 minecraft:barrel
fill ~9 ~2 ~4 ~11 ~2 ~4 minecraft:red_stained_glass
fill ~9 ~1 ~4 ~11 ~1 ~4 minecraft:smooth_quartz
fill ~3 ~1 ~8 ~6 ~1 ~8 minecraft:barrel
fill ~9 ~2 ~8 ~11 ~2 ~8 minecraft:red_stained_glass
fill ~9 ~1 ~8 ~11 ~1 ~8 minecraft:smooth_quartz
setblock ~3 ~1 ~12 minecraft:chest{LootTable:"necropolis:botin"}
setblock ~7 ~4 ~7 minecraft:sea_lantern
summon minecraft:zombie ~5 ~1 ~10
fill ~3 ~6 ~4 ~6 ~6 ~4 minecraft:barrel
fill ~9 ~7 ~4 ~11 ~7 ~4 minecraft:yellow_stained_glass
fill ~9 ~6 ~4 ~11 ~6 ~4 minecraft:smooth_quartz
fill ~3 ~6 ~8 ~6 ~6 ~8 minecraft:barrel
fill ~9 ~7 ~8 ~11 ~7 ~8 minecraft:yellow_stained_glass
fill ~9 ~6 ~8 ~11 ~6 ~8 minecraft:smooth_quartz
setblock ~3 ~6 ~12 minecraft:chest{LootTable:"necropolis:botin"}
setblock ~7 ~9 ~7 minecraft:sea_lantern
summon minecraft:zombie ~5 ~6 ~10
fill ~3 ~11 ~4 ~6 ~11 ~4 minecraft:barrel
fill ~9 ~12 ~4 ~11 ~12 ~4 minecraft:blue_stained_glass
fill ~9 ~11 ~4 ~11 ~11 ~4 minecraft:smooth_quartz
fill ~3 ~11 ~8 ~6 ~11 ~8 minecraft:barrel
fill ~9 ~12 ~8 ~11 ~12 ~8 minecraft:blue_stained_glass
fill ~9 ~11 ~8 ~11 ~11 ~8 minecraft:smooth_quartz
setblock ~3 ~11 ~12 minecraft:chest{LootTable:"necropolis:botin"}
setblock ~7 ~14 ~7 minecraft:sea_lantern
summon minecraft:zombie ~5 ~11 ~10
execute positioned ~3 ~ ~0 run function necropolis:cartel/poner
