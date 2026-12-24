title @s subtitle {text:"Corre.",color:"gray"}
title @s title {text:"EL TITÁN DESPIERTA",color:"dark_red",bold:true}
playsound minecraft:entity.wither.spawn hostile @s ~ ~ ~ 1 0.5
execute positioned ~18 ~ ~ if block ~ ~ ~ minecraft:air unless entity @e[type=minecraft:zombie,tag=nz_v_titan,distance=..80] run function necropolis:invocar/titan
