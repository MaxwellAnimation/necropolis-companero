scoreboard players add @s nz_t 0
scoreboard players operation #mio nz_var = @s nz_id
execute if score @s nz_t matches 1 run function necropolis:tren/parada
execute if score @s nz_t matches 140 run playsound minecraft:block.note_block.bell block @a[distance=..40] ~ ~2 ~ 2 0.7
execute if score @s nz_t matches ..159 run scoreboard players add @s nz_t 1
execute unless entity @s[tag=nz_oeste] if score @s nz_t matches 480..499 if loaded ~22 ~ ~ if loaded ~-22 ~ ~ run function necropolis:tren/mover_este_lento
execute unless entity @s[tag=nz_oeste] if score @s nz_t matches 180..479 if loaded ~22 ~ ~ if loaded ~-22 ~ ~ run function necropolis:tren/mover_este_rapido
execute unless entity @s[tag=nz_oeste] if score @s nz_t matches 160..179 if loaded ~22 ~ ~ if loaded ~-22 ~ ~ run function necropolis:tren/mover_este_lento
execute if entity @s[tag=nz_oeste] if score @s nz_t matches 480..499 if loaded ~22 ~ ~ if loaded ~-22 ~ ~ run function necropolis:tren/mover_oeste_lento
execute if entity @s[tag=nz_oeste] if score @s nz_t matches 180..479 if loaded ~22 ~ ~ if loaded ~-22 ~ ~ run function necropolis:tren/mover_oeste_rapido
execute if entity @s[tag=nz_oeste] if score @s nz_t matches 160..179 if loaded ~22 ~ ~ if loaded ~-22 ~ ~ run function necropolis:tren/mover_oeste_lento
execute if score @s nz_t matches 500.. run scoreboard players set @s nz_t 0
