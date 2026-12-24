title @s subtitle {text:"¿Seguro que están muertos?",color:"gray"}
title @s title {text:"SILENCIO",color:"dark_red",bold:true}
execute positioned ~6 ~ ~2 if block ~ ~ ~ minecraft:air run function necropolis:invocar/muerto
execute positioned ~-7 ~ ~-3 if block ~ ~ ~ minecraft:air run function necropolis:invocar/muerto
execute positioned ~2 ~ ~8 if block ~ ~ ~ minecraft:air run function necropolis:invocar/muerto
