summon minecraft:husk ~ ~ ~ {Tags:["nz_listo","nz_nuevo","nz_gusano"],PersistenceRequired:0b}
attribute @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:max_health base set 200
attribute @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:scale base set 1.3
attribute @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:movement_speed base set 0.2
attribute @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:attack_damage base set 12
effect give @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:invisibility infinite 0 true
summon minecraft:item_display ~ ~ ~ {Tags:["nz_parte","nz_recien"],teleport_duration:2,item:{id:"minecraft:stick",count:1,components:{"minecraft:item_model":"necropolis:e_gusano"}},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,-1.70f,-1.60f],scale:[3.0f,3.0f,3.0f]}}
ride @e[type=minecraft:item_display,tag=nz_recien,limit=1,sort=nearest] mount @e[type=minecraft:husk,tag=nz_nuevo,limit=1,sort=nearest]
tag @e[tag=nz_recien] remove nz_recien
tag @e[tag=nz_nuevo,limit=1,sort=nearest] add nz_espalda
item replace entity @e[tag=nz_nuevo,limit=1,sort=nearest] armor.head with minecraft:stick[minecraft:item_model="necropolis:c_gusano"]
data merge entity @e[tag=nz_nuevo,limit=1,sort=nearest] {Health:200.0f,PersistenceRequired:1b,drop_chances:{head:0.0f}}
tag @e[tag=nz_nuevo] remove nz_nuevo
