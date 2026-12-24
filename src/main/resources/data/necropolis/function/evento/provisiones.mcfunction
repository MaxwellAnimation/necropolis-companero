title @s subtitle {text:"Cayó muy cerca de ti",color:"gray"}
title @s title {text:"CAJA DE PROVISIONES",color:"dark_red",bold:true}
execute positioned ~5 ~ ~ if block ~ ~ ~ minecraft:air run setblock ~ ~ ~ minecraft:chest{LootTable:"necropolis:botin"}
playsound minecraft:block.anvil.land block @s ~ ~ ~ 1 0.6
