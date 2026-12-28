tag @s add nz_buzo
item replace entity @s armor.head with minecraft:turtle_helmet
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:dyed_color=1908001,minecraft:unbreakable={}]
item replace entity @s armor.legs with minecraft:leather_leggings[minecraft:dyed_color=1908001,minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:dyed_color=1908001,minecraft:unbreakable={}]
data merge entity @s {CustomName:"Buzo",IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,legs:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 22
data merge entity @s {Health:22.0f}
attribute @s minecraft:water_movement_efficiency base set 1
effect give @s minecraft:water_breathing infinite 0 true
effect give @s minecraft:dolphins_grace infinite 0 true
