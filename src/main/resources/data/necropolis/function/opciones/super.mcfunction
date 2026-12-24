scoreboard players add #super nz_op 1
execute if score #super nz_op matches 2.. run scoreboard players set #super nz_op 0
execute if score #super nz_op matches 0 as @e[type=minecraft:villager,tag=nz_superviviente] run tp @s ~ -200 ~
function necropolis:menu
