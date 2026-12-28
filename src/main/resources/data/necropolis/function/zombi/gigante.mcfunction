tag @s add nz_gigante
item replace entity @s armor.chest with minecraft:leather_chestplate[minecraft:dyed_color=6045747,minecraft:unbreakable={}]
item replace entity @s armor.legs with minecraft:leather_leggings[minecraft:dyed_color=6045747,minecraft:unbreakable={}]
item replace entity @s armor.feet with minecraft:leather_boots[minecraft:dyed_color=6045747,minecraft:unbreakable={}]
data merge entity @s {CustomName:"Cargador",IsBaby:0b,CanPickUpLoot:0b,drop_chances:{head:0.0f,chest:0.0f,legs:0.0f,feet:0.0f}}
attribute @s minecraft:max_health base set 50
data merge entity @s {Health:50.0f}
attribute @s minecraft:scale base set 1.8
attribute @s minecraft:movement_speed base set 0.18
attribute @s minecraft:attack_damage base set 7
summon minecraft:zombie ~ ~ ~ {Tags:["nz_listo","nz_jinete"],IsBaby:1b,CustomName:"Jinete"}
ride @e[type=minecraft:zombie,tag=nz_jinete,limit=1,sort=nearest] mount @s
tag @e[tag=nz_jinete] remove nz_jinete
