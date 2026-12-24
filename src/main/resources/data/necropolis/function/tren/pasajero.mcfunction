summon minecraft:zombie ~ ~ ~ {Tags:["nz_pas"]}
ride @e[type=minecraft:zombie,tag=nz_pas,limit=1,sort=nearest] mount @s
tag @e[tag=nz_pas] remove nz_pas
