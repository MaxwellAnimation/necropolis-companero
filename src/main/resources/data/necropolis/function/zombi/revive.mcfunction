tag @s add nz_revive
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:dyed_color=5592405,minecraft:unbreakable={}]
data merge entity @s {CustomName:"Persistente (quémalo)",IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,legs:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 20
data merge entity @s {Health:20.0f}
