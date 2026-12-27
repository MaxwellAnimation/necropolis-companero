execute as @e[type=#necropolis:zombis,tag=!nz_listo] run function necropolis:zombi/elegir
scoreboard players add #t nz_var 1
scoreboard players add #u nz_var 1
execute if score #t nz_var matches 20.. run function necropolis:segundo
execute if score #u nz_var matches 160.. run function necropolis:ambiente
execute as @e[type=#necropolis:zombis,tag=nz_espalda] at @s on passengers run rotate @s ~ 0
function necropolis:tren/tick
execute as @e[type=#necropolis:zombis,tag=nz_v_arana] at @s run function necropolis:especial/trepar
execute as @e[type=#necropolis:zombis,tag=nz_v_enano] at @s run function necropolis:especial/trepar
execute as @e[type=#necropolis:zombis,tag=nz_v_velocista] at @s run function necropolis:especial/trepar
execute as @e[type=#necropolis:zombis] at @s if block ^ ^ ^0.8 #minecraft:doors run function necropolis:especial/puerta
tag @e[tag=nz_estatua] remove nz_visto
execute as @a[gamemode=!creative,gamemode=!spectator] at @s anchored eyes positioned ^ ^ ^4 run tag @e[tag=nz_estatua,distance=..3] add nz_visto
execute as @a[gamemode=!creative,gamemode=!spectator] at @s anchored eyes positioned ^ ^ ^11 run tag @e[tag=nz_estatua,distance=..5] add nz_visto
execute as @a[gamemode=!creative,gamemode=!spectator] at @s anchored eyes positioned ^ ^ ^24 run tag @e[tag=nz_estatua,distance=..9] add nz_visto
execute as @e[tag=nz_estatua,tag=nz_visto] run data merge entity @s {NoAI:1b}
execute as @e[tag=nz_estatua,tag=!nz_visto] run data merge entity @s {NoAI:0b}
execute as @e[tag=nz_muerto] at @s if entity @a[gamemode=!creative,gamemode=!spectator,distance=..3.5] run function necropolis:especial/despertar
execute as @e[type=minecraft:mannequin,tag=nz_imitador] at @s if entity @a[gamemode=!creative,gamemode=!spectator,distance=..4] run function necropolis:especial/imitar
scoreboard players add #tor nz_var 1
execute if score #tor nz_var matches 10.. as @e[type=minecraft:armor_stand,tag=nz_torreta] at @s if entity @e[type=#necropolis:zombis,distance=..14] run function necropolis:especial/torreta
execute if score #tor nz_var matches 10.. run scoreboard players set #tor nz_var 0
execute as @e[type=#necropolis:zombis] at @s if block ~ ~ ~ minecraft:light_weighted_pressure_plate run damage @s 2 minecraft:cactus
execute as @e[type=minecraft:marker,tag=nz_luz] at @s if block ~ ~ ~ minecraft:light run setblock ~ ~ ~ minecraft:air
kill @e[type=minecraft:marker,tag=nz_luz]
execute as @a[tag=nz_lamp] at @s if items entity @s weapon.* *[minecraft:custom_data~{nz_linterna:1b}] run function necropolis:luz/encender
execute as @a[gamemode=!creative,gamemode=!spectator] at @s if score @s nz_dano matches 1.. run function necropolis:infeccion/mordida
execute as @a if score @s nz_man matches 1.. run function necropolis:infeccion/curar
execute as @a if score @s nz_muertes matches 1.. run scoreboard players set @s nz_inf 0
scoreboard players set @a[scores={nz_muertes=1..}] nz_muertes 0

execute as @e[type=minecraft:item_display,tag=nz_ave,tag=!nz_vuela] at @s if entity @a[distance=..6] run function necropolis:ave/asustar
execute as @e[type=minecraft:item_display,tag=nz_vuela] at @s run function necropolis:ave/volar
