scoreboard players add @s nz_cd 1
execute if score @s nz_cd matches 8.. run playsound minecraft:entity.ghast.scream hostile @a ~ ~ ~ 1.5 1.6
execute if score @s nz_cd matches 8.. run effect give @e[type=#necropolis:zombis,distance=..24] minecraft:speed 6 1
execute if score @s nz_cd matches 8.. run scoreboard players set @s nz_cd 0
