execute at @r run summon minecraft:marker ~12 ~ ~6 {Tags:["nz_incendio"]}
execute at @r run summon minecraft:marker ~-9 ~ ~-11 {Tags:["nz_incendio"]}
tellraw @a {text:"¡Hay un incendio cerca!",color:"gold"}
