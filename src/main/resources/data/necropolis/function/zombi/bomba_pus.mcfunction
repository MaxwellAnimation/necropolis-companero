tag @s add nz_v_bomba_pus
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:equippable={slot:"chest",asset_id:"necropolis:bomba_pus"},minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:equippable={slot:"feet",asset_id:"necropolis:bomba_pus"},minecraft:unbreakable={}]
data merge entity @s {IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 40
attribute @s minecraft:movement_speed base set 0.20
attribute @s minecraft:attack_damage base set 2
attribute @s minecraft:scale base set 1.35
data merge entity @s {Health:40.0f}
tag @s add nz_p_explota
item replace entity @s armor.head with minecraft:stick[minecraft:item_model="necropolis:c_pustulas"]
data merge entity @s {drop_chances:{head:0.0f,mainhand:0.0f,offhand:0.0f}}
summon minecraft:item_display ~ ~ ~ {Tags:["nz_parte","nz_recien"],teleport_duration:2,item:{id:"minecraft:stick",count:1,components:{"minecraft:item_model":"necropolis:e_saco"}},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,-1.08f,-0.38f],scale:[1.35f,1.35f,1.35f]}}
ride @e[type=minecraft:item_display,tag=nz_recien,limit=1,sort=nearest] mount @s
tag @e[tag=nz_recien] remove nz_recien
tag @s add nz_espalda
