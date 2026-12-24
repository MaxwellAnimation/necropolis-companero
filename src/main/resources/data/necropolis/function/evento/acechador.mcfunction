title @s subtitle {text:"Algo te mira",color:"gray"}
title @s title {text:"NO PARPADEES",color:"dark_red",bold:true}
execute positioned ~16 ~ ~ if block ~ ~ ~ minecraft:air unless entity @e[tag=nz_estatua,distance=..60] run function necropolis:invocar/estatua
