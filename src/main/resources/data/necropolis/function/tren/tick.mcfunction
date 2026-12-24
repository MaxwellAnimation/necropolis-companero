execute if score #trenes nz_op matches 1 as @e[type=minecraft:marker,tag=nz_raiz] at @s run function necropolis:tren/avanzar
execute as @e[type=minecraft:interaction,tag=nz_puerta] at @s if data entity @s interaction run function necropolis:tren/clic
