execute store result score #e nz_var run random value 1..15
execute if score #e nz_var matches 1 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/horda
execute if score #e nz_var matches 2 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/apagon
execute if score #e nz_var matches 3 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/aranas
execute if score #e nz_var matches 4 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/ceniza
execute if score #e nz_var matches 5 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/provisiones
execute if score #e nz_var matches 6 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/cuervos
execute if score #e nz_var matches 7 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/perros
execute if score #e nz_var matches 8 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/niebla
execute if score #e nz_var matches 9 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/lluvia_acida
execute if score #e nz_var matches 10 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/luna_roja
execute if score #e nz_var matches 11 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/muertos
execute if score #e nz_var matches 12 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/acechador
execute if score #e nz_var matches 13 as @a[gamemode=!creative,gamemode=!spectator] at @s run function necropolis:evento/jefe
execute if score #e nz_var matches 14 run function necropolis:evento/incendio
execute if score #e nz_var matches 15 run function necropolis:evento/temblor
