summon minecraft:husk ~ ~ ~ {Tags:["nz_listo","nz_nuevo","nz_estatua"],PersistenceRequired:1b,Silent:1b}
execute as @e[tag=nz_nuevo,limit=1,sort=nearest] at @s run function necropolis:zombi/sin_rostro
attribute @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:movement_speed base set 0.42
tag @e[tag=nz_nuevo] remove nz_nuevo
