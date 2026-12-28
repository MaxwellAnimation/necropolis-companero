summon minecraft:husk ~ ~ ~ {Tags:["nz_listo","nz_jefe","nz_alcalde","nz_nuevo"],PersistenceRequired:1b,CustomName:"El Alcalde",CustomNameVisible:1b}
execute as @e[tag=nz_nuevo,limit=1,sort=nearest] run function necropolis:especial/alcalde_jefe
