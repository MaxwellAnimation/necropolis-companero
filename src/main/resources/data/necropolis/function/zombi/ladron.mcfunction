tag @s add nz_ladron
item replace entity @s armor.head with minecraft:leather_helmet[minecraft:dyed_color=1315860,minecraft:unbreakable={}]
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:dyed_color=1315860,minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:dyed_color=1315860,minecraft:unbreakable={}]
data merge entity @s {CustomName:"Ladrón",IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,legs:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 18
data merge entity @s {Health:18.0f}
attribute @s minecraft:movement_speed base set 0.3
