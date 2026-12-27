scoreboard players set #horda nz_var 0
tellraw @a {text:"¡LA GRAN HORDA! (cada 7 días)",color:"dark_red",bold:true}
execute as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/horda
execute as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/horda
execute as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/sirena
