scoreboard players add @s nz_cd 1
execute if score @s nz_cd matches 12.. unless entity @e[type=minecraft:zombie,tag=nz_v_enano,distance=..10] run function necropolis:invocar/enano
execute if score @s nz_cd matches 12.. run scoreboard players set @s nz_cd 0
