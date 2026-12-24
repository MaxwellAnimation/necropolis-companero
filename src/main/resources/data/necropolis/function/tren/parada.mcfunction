playsound minecraft:block.note_block.bell block @a[distance=..40] ~ ~2 ~ 2 0.7
playsound minecraft:block.iron_door.open block @a[distance=..40] ~ ~2 ~ 2 0.6
title @a[distance=..30] actionbar {text:"Estación: sube por las puertas y haz clic derecho en un asiento",color:"yellow"}
execute store result score #z nz_var if entity @e[type=minecraft:zombie,distance=..24]
execute if score #z nz_var matches ..5 positioned ~-6 ~1.2 ~3 run summon minecraft:zombie
execute if score #z nz_var matches ..5 positioned ~7 ~1.2 ~0 run summon minecraft:zombie
