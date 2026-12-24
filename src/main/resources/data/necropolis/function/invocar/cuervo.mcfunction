summon minecraft:vex ~ ~3 ~ {Tags:["nz_cuervo","nz_nuevo"]}
item replace entity @e[tag=nz_nuevo,limit=1,sort=nearest] weapon.mainhand with minecraft:stick[minecraft:item_model="necropolis:c_cuervo"]
effect give @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:invisibility infinite 0 true
data merge entity @e[tag=nz_nuevo,limit=1,sort=nearest] {Health:6.0f,drop_chances:{mainhand:0.0f}}
tag @e[tag=nz_nuevo] remove nz_nuevo
