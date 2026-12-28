tag @s add nz_chatarra
item replace entity @s armor.head with minecraft:chainmail_helmet[minecraft:unbreakable={}]
item replace entity @s armor.legs with minecraft:chainmail_leggings[minecraft:unbreakable={}]
item replace entity @s armor.chest with minecraft:iron_chestplate[minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:dyed_color=8991416,minecraft:unbreakable={}]
data merge entity @s {CustomName:"Chatarrero",IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,legs:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 30
data merge entity @s {Health:30.0f}
attribute @s minecraft:movement_speed base set 0.19
