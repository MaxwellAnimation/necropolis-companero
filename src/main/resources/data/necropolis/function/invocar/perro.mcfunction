summon minecraft:husk ~ ~ ~ {Tags:["nz_listo","nz_nuevo","nz_perro","nz_salta"],PersistenceRequired:0b,CustomName:"Perro infectado"}
attribute @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:max_health base set 14
attribute @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:scale base set 0.45
attribute @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:movement_speed base set 0.34
attribute @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:attack_damage base set 4
effect give @e[tag=nz_nuevo,limit=1,sort=nearest] minecraft:invisibility infinite 0 true
summon minecraft:item_display ~ ~ ~ {Tags:["nz_parte","nz_recien"],teleport_duration:2,item:{id:"minecraft:stick",count:1,components:{"minecraft:item_model":"necropolis:e_perro"}},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,-0.85f,0.00f],scale:[1.2f,1.2f,1.2f]}}
ride @e[type=minecraft:item_display,tag=nz_recien,limit=1,sort=nearest] mount @e[type=minecraft:husk,tag=nz_nuevo,limit=1,sort=nearest]
tag @e[tag=nz_recien] remove nz_recien
tag @e[tag=nz_nuevo,limit=1,sort=nearest] add nz_espalda
tag @e[tag=nz_nuevo] remove nz_nuevo
