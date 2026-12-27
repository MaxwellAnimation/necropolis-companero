execute store result score #a nz_var run random value 1..30
execute if score #a nz_var matches 1 at @s run playsound minecraft:ambient.cave ambient @s ~-5 ~ ~-2 0.9 0.6
execute if score #a nz_var matches 2 at @s run playsound minecraft:entity.warden.heartbeat ambient @s ~-8 ~ ~-1 0.9 0.6
execute if score #a nz_var matches 3 at @s run playsound minecraft:entity.zombie.ambient ambient @s ~-2 ~ ~-3 0.9 0.6
execute if score #a nz_var matches 4 at @s run playsound minecraft:entity.zombie.attack_wooden_door ambient @s ~-2 ~ ~-5 0.9 0.6
execute if score #a nz_var matches 5 at @s run playsound minecraft:entity.ghast.scream ambient @s ~-1 ~ ~-7 0.9 0.6
execute if score #a nz_var matches 6 at @s run playsound minecraft:block.bell.use ambient @s ~9 ~ ~8 0.9 0.6
execute if score #a nz_var matches 7 at @s run playsound minecraft:entity.warden.nearby_close ambient @s ~1 ~ ~-8 0.9 0.6
execute if score #a nz_var matches 8 at @s run playsound minecraft:ambient.soul_sand_valley.mood ambient @s ~-2 ~ ~9 0.9 0.6
execute if score #a nz_var matches 9 run title @s actionbar {text:"Algo te está siguiendo...",color:"dark_red",italic:true}
execute if score #a nz_var matches 10 run effect give @s minecraft:darkness 5 0 true
execute if score #a nz_var matches 11 at @s run playsound minecraft:entity.villager.death ambient @s ~14 ~ ~-9 0.9 0.5
execute if score #a nz_var matches 12 at @s run playsound minecraft:entity.generic.explode ambient @s ~-20 ~ ~12 0.9 0.5
execute if score #a nz_var matches 13 at @s run playsound minecraft:entity.wolf.big.howl ambient @s ~16 ~ ~15 0.9 0.7
execute if score #a nz_var matches 14 at @s run playsound minecraft:entity.firework_rocket.blast_far ambient @s ~-15 ~ ~-14 0.9 0.6
