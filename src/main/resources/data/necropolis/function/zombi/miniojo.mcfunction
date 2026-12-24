tag @s add nz_v_miniojo
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:equippable={slot:"chest",asset_id:"necropolis:miniojo"},minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:equippable={slot:"feet",asset_id:"necropolis:miniojo"},minecraft:unbreakable={}]
data merge entity @s {IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 8
attribute @s minecraft:movement_speed base set 0.38
attribute @s minecraft:attack_damage base set 2
attribute @s minecraft:scale base set 0.45
data merge entity @s {Health:8.0f}
item replace entity @s armor.head with minecraft:stick[minecraft:item_model="necropolis:c_ojo_gigante"]
data merge entity @s {drop_chances:{head:0.0f,mainhand:0.0f,offhand:0.0f}}
summon minecraft:item_display ~ ~ ~ {Tags:["nz_parte","nz_recien"],teleport_duration:2,item:{id:"minecraft:stick",count:1,components:{"minecraft:item_model":"necropolis:e_patas"}},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,-0.36f,-0.13f],scale:[0.45f,0.45f,0.45f]}}
ride @e[type=minecraft:item_display,tag=nz_recien,limit=1,sort=nearest] mount @s
tag @e[tag=nz_recien] remove nz_recien
tag @s add nz_espalda
