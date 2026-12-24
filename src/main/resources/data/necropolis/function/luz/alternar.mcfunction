execute store success score #luz nz_var run tag @s remove nz_lamp
execute if score #luz nz_var matches 0 run tag @s add nz_lamp
playsound minecraft:block.lever.click player @a[distance=..8] ~ ~ ~ 0.6 1.6
