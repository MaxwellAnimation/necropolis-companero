execute as @a at @s run playsound minecraft:block.note_block.didgeridoo hostile @s ~ ~ ~ 3 1.4
execute as @a at @s run playsound minecraft:block.bell.resonate hostile @s ~ ~ ~ 2 0.6
title @a actionbar {text:"⚠ SIRENA DE EMERGENCIA ⚠",color:"red",bold:true}
scoreboard players remove #sirena nz_var 1
execute if score #sirena nz_var matches 0 run function necropolis:evento/lanzar
