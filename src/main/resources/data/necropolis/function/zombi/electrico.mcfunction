tag @s add nz_electrico
item replace entity @s armor.head with minecraft:leather_helmet[minecraft:dyed_color=16776960,minecraft:unbreakable={}]
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:dyed_color=16776960,minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:dyed_color=16776960,minecraft:unbreakable={}]
data merge entity @s {CustomName:"Electricista",IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,legs:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 24
data merge entity @s {Health:24.0f}
