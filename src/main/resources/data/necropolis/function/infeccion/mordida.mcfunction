scoreboard players set @s nz_dano 0
execute if score #infeccion nz_op matches 1 if entity @e[type=#necropolis:zombis,distance=..3.5] run scoreboard players add @s nz_inf 7
