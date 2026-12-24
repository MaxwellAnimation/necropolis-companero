scoreboard players add @s nz_puerta 1
execute if score @s nz_puerta matches 20 run playsound minecraft:entity.zombie.attack_wooden_door hostile @a ~ ~ ~ 1 0.8
execute if score @s nz_puerta matches 60 run playsound minecraft:entity.zombie.attack_wooden_door hostile @a ~ ~ ~ 1 0.8
execute if score @s nz_puerta matches 80.. run setblock ^ ^ ^0.8 minecraft:air destroy
execute if score @s nz_puerta matches 80.. run scoreboard players set @s nz_puerta 0
