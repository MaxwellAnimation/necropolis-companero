scoreboard players set @s nz_man 0
scoreboard players remove @s nz_inf 60
execute if score @s nz_inf matches ..-1 run scoreboard players set @s nz_inf 0
title @s actionbar {text:"El antídoto hace efecto",color:"green"}
