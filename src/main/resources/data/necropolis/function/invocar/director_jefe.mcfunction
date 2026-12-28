summon minecraft:husk ~ ~ ~ {Tags:["nz_listo","nz_jefe","nz_director","nz_nuevo"],PersistenceRequired:1b,CustomName:"El Director",CustomNameVisible:1b}
execute as @e[tag=nz_nuevo,limit=1,sort=nearest] run function necropolis:especial/director_jefe
