tag @s remove nz_nuevo
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:dyed_color=4210752,minecraft:unbreakable={}]
item replace entity @s armor.legs with minecraft:leather_leggings[minecraft:dyed_color=4210752,minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:dyed_color=4210752,minecraft:unbreakable={}]
item replace entity @s weapon.mainhand with minecraft:stick
data merge entity @s {IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,legs:0.0f,feet:0.0f,mainhand:0.0f}}
attribute @s minecraft:max_health base set 140
attribute @s minecraft:scale base set 1.6
attribute @s minecraft:attack_damage base set 7
data merge entity @s {Health:140.0f}
