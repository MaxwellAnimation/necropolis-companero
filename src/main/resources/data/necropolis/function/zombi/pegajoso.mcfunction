tag @s add nz_pegajoso
item replace entity @s armor.head with minecraft:leather_helmet[minecraft:dyed_color=5635925,minecraft:unbreakable={}]
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:dyed_color=5635925,minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:dyed_color=5635925,minecraft:unbreakable={}]
data merge entity @s {CustomName:"Pegajoso",IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,legs:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 28
data merge entity @s {Health:28.0f}
effect give @s minecraft:glowing infinite 0 true
effect clear @s minecraft:glowing
