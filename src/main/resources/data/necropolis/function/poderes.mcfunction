execute as @e[type=#necropolis:zombis,tag=nz_p_oscuridad] at @s if entity @a[distance=..7,gamemode=!creative,gamemode=!spectator] run effect give @a[distance=..7] minecraft:darkness 4 0 true
execute as @e[type=#necropolis:zombis,tag=nz_p_veneno] at @s if entity @a[distance=..3,gamemode=!creative,gamemode=!spectator] as @a[distance=..3] unless items entity @s armor.head *[minecraft:custom_data~{nz_mascara:true}] run effect give @s minecraft:poison 3 0
execute as @e[type=#necropolis:zombis,tag=nz_p_frio] at @s if entity @a[distance=..4,gamemode=!creative,gamemode=!spectator] run effect give @a[distance=..4] minecraft:slowness 3 1
execute as @e[type=#necropolis:zombis,tag=nz_p_fuego] at @s if entity @a[distance=..2,gamemode=!creative,gamemode=!spectator] run damage @p 1 minecraft:on_fire
execute as @e[type=#necropolis:zombis,tag=nz_p_grito] at @s if entity @a[distance=..16,gamemode=!creative,gamemode=!spectator] run function necropolis:poder/grito
execute as @e[type=#necropolis:zombis,tag=nz_p_explota] at @s if entity @a[distance=..3,gamemode=!creative,gamemode=!spectator] run function necropolis:poder/explota
execute as @e[type=#necropolis:zombis,tag=nz_p_enjambre] at @s if entity @a[distance=..14,gamemode=!creative,gamemode=!spectator] run function necropolis:poder/enjambre
