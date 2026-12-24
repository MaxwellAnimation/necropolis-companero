summon minecraft:zombie ~ ~ ~ {Tags:["nz_listo","nz_nuevo"]}
execute as @e[type=minecraft:zombie,tag=nz_nuevo,limit=1,sort=nearest] run function necropolis:zombi/prisionero_jaula
tag @e[tag=nz_nuevo] remove nz_nuevo
