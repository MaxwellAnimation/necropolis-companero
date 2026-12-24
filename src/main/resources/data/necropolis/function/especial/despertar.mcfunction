effect clear @s minecraft:invisibility
tag @s remove nz_muerto
data merge entity @s {NoAI:0b,Silent:0b}
execute on passengers run kill @s
tag @s remove nz_listo
playsound minecraft:entity.zombie_villager.converted hostile @a ~ ~ ~ 1 0.6
