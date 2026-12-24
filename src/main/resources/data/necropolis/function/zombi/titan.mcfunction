tag @s add nz_v_titan
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:equippable={slot:"chest",asset_id:"necropolis:titan"},minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:equippable={slot:"feet",asset_id:"necropolis:titan"},minecraft:unbreakable={}]
data merge entity @s {IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 180
attribute @s minecraft:movement_speed base set 0.18
attribute @s minecraft:attack_damage base set 14
attribute @s minecraft:scale base set 2.5
data merge entity @s {Health:180.0f}
tag @s add nz_p_oscuridad
item replace entity @s armor.head with minecraft:stick[minecraft:item_model="necropolis:c_calavera"]
item replace entity @s weapon.mainhand with minecraft:stick[minecraft:item_model="necropolis:b_mazo"]
item replace entity @s weapon.offhand with minecraft:stick[minecraft:item_model="necropolis:b_mazo"]
data merge entity @s {drop_chances:{head:0.0f,mainhand:0.0f,offhand:0.0f}}
summon minecraft:item_display ~ ~ ~ {Tags:["nz_parte","nz_recien"],teleport_duration:2,item:{id:"minecraft:stick",count:1,components:{"minecraft:item_model":"necropolis:e_espinas"}},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,-2.00f,-0.70f],scale:[2.5f,2.5f,2.5f]}}
ride @e[type=minecraft:item_display,tag=nz_recien,limit=1,sort=nearest] mount @s
tag @e[tag=nz_recien] remove nz_recien
tag @s add nz_espalda
