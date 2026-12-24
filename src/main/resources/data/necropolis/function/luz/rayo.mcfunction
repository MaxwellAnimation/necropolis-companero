scoreboard players add #r nz_var 1
execute if score #r nz_var matches ..14 if block ^ ^ ^1 #minecraft:air positioned ^ ^ ^1 run return run function necropolis:luz/rayo
execute if block ~ ~ ~ minecraft:air run summon minecraft:marker ~ ~ ~ {Tags:["nz_luz"]}
execute if block ~ ~ ~ minecraft:air run setblock ~ ~ ~ minecraft:light[level=15]
