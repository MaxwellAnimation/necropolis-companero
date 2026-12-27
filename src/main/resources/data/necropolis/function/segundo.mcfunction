scoreboard players set #t nz_var 0
function necropolis:poderes
execute as @a[gamemode=!spectator] at @s run function necropolis:mundo/revisar
tag @e[type=minecraft:item_display,tag=nz_parte] add nz_huerfana
execute as @e[type=minecraft:item_display,tag=nz_parte] on vehicle on passengers run tag @s remove nz_huerfana
kill @e[type=minecraft:item_display,tag=nz_huerfana]
scoreboard players add #v nz_var 1
execute if score #v nz_var matches 240.. if score #eventos nz_op matches 1 run function necropolis:evento/elegir
execute if score #v nz_var matches 240.. run scoreboard players set #v nz_var 0
execute as @a[gamemode=!creative,gamemode=!spectator] if score #infeccion nz_op matches 1 if score @s nz_inf matches 1.. run title @s actionbar [{text:"☣ Infección: ",color:"dark_green"},{score:{name:"@s",objective:"nz_inf"},color:"green"},{text:"%",color:"green"}]
execute as @a[gamemode=!creative,gamemode=!spectator] if score #infeccion nz_op matches 1 if score @s nz_inf matches 100.. run effect give @s minecraft:wither 3 0
execute as @a[gamemode=!creative,gamemode=!spectator] if score #infeccion nz_op matches 1 if score @s nz_inf matches 100.. run effect give @s minecraft:nausea 6 0
execute if score #sirena nz_var matches 1.. run function necropolis:evento/sirena
execute if score #niebla nz_var matches 1.. as @a at @s run particle minecraft:white_ash ~ ~1 ~ 10 3 10 0 2500 force @s
execute if score #niebla nz_var matches 1.. as @a at @s run particle minecraft:cloud ~ ~1 ~ 12 1 12 0.01 120 force @s
scoreboard players remove #niebla nz_var 1
execute if score #acida nz_var matches 1.. as @a at @s run particle minecraft:dust{color:[0.5,1.0,0.1],scale:1.0} ~ ~5 ~ 10 2 10 0 500 force @s
execute if score #acida nz_var matches 1.. as @a[gamemode=!creative,gamemode=!spectator] at @s if block ~ ~2 ~ minecraft:air if block ~ ~3 ~ minecraft:air if block ~ ~4 ~ minecraft:air if block ~ ~5 ~ minecraft:air run damage @s 1 minecraft:magic
scoreboard players remove #acida nz_var 1
execute if score #luna nz_var matches 1.. as @a at @s run particle minecraft:dust{color:[0.8,0.0,0.0],scale:2.0} ~ ~8 ~ 14 4 14 0 250 force @s
execute if score #luna nz_var matches 1.. run effect give @e[type=#necropolis:zombis] minecraft:speed 3 0 true
scoreboard players remove #luna nz_var 1
execute as @a[tag=!nz_inicio] at @s run function necropolis:inicio
scoreboard players add #horda nz_var 1
execute if score #horda nz_var matches 8340 run tellraw @a {text:"Se siente algo... la gran horda llega en un minuto.",color:"dark_red"}
execute if score #horda nz_var matches 8400.. run function necropolis:evento/gran_horda
