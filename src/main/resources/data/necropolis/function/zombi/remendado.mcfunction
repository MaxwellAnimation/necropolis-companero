tag @s add nz_v_remendado
item replace entity @s armor.head with minecraft:leather_helmet[minecraft:equippable={slot:"head",asset_id:"necropolis:remendado"},minecraft:unbreakable={}]
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:equippable={slot:"chest",asset_id:"necropolis:remendado"},minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:equippable={slot:"feet",asset_id:"necropolis:remendado"},minecraft:unbreakable={}]
data merge entity @s {IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 55
attribute @s minecraft:movement_speed base set 0.21
attribute @s minecraft:attack_damage base set 7
attribute @s minecraft:scale base set 1.3
data merge entity @s {Health:55.0f}
item replace entity @s armor.head with minecraft:stick[minecraft:item_model="necropolis:c_tele"]
item replace entity @s weapon.mainhand with minecraft:stick[minecraft:item_model="necropolis:b_mazo"]
item replace entity @s weapon.offhand with minecraft:stick[minecraft:item_model="necropolis:b_boca"]
data merge entity @s {drop_chances:{head:0.0f,mainhand:0.0f,offhand:0.0f}}
