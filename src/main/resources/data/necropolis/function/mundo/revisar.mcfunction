execute store result score #cx nz_var run data get entity @s Pos[0]
execute store result score #cz nz_var run data get entity @s Pos[2]
scoreboard players operation #cx nz_var /= #64 nz_var
scoreboard players operation #cz nz_var /= #64 nz_var
scoreboard players operation #x nz_var = #cx nz_var
scoreboard players operation #z nz_var = #cz nz_var
scoreboard players remove #x nz_var 1
scoreboard players remove #z nz_var 1
scoreboard players operation #x nz_var *= #64 nz_var
scoreboard players operation #z nz_var *= #64 nz_var
execute store result storage necropolis:tmp a.x int 1 run scoreboard players get #x nz_var
execute store result storage necropolis:tmp a.z int 1 run scoreboard players get #z nz_var
function necropolis:mundo/celda with storage necropolis:tmp a
scoreboard players operation #x nz_var = #cx nz_var
scoreboard players operation #z nz_var = #cz nz_var
scoreboard players remove #x nz_var 1
scoreboard players add #z nz_var 0
scoreboard players operation #x nz_var *= #64 nz_var
scoreboard players operation #z nz_var *= #64 nz_var
execute store result storage necropolis:tmp a.x int 1 run scoreboard players get #x nz_var
execute store result storage necropolis:tmp a.z int 1 run scoreboard players get #z nz_var
function necropolis:mundo/celda with storage necropolis:tmp a
scoreboard players operation #x nz_var = #cx nz_var
scoreboard players operation #z nz_var = #cz nz_var
scoreboard players remove #x nz_var 1
scoreboard players add #z nz_var 1
scoreboard players operation #x nz_var *= #64 nz_var
scoreboard players operation #z nz_var *= #64 nz_var
execute store result storage necropolis:tmp a.x int 1 run scoreboard players get #x nz_var
execute store result storage necropolis:tmp a.z int 1 run scoreboard players get #z nz_var
function necropolis:mundo/celda with storage necropolis:tmp a
scoreboard players operation #x nz_var = #cx nz_var
scoreboard players operation #z nz_var = #cz nz_var
scoreboard players add #x nz_var 0
scoreboard players remove #z nz_var 1
scoreboard players operation #x nz_var *= #64 nz_var
scoreboard players operation #z nz_var *= #64 nz_var
execute store result storage necropolis:tmp a.x int 1 run scoreboard players get #x nz_var
execute store result storage necropolis:tmp a.z int 1 run scoreboard players get #z nz_var
function necropolis:mundo/celda with storage necropolis:tmp a
scoreboard players operation #x nz_var = #cx nz_var
scoreboard players operation #z nz_var = #cz nz_var
scoreboard players add #x nz_var 0
scoreboard players add #z nz_var 0
scoreboard players operation #x nz_var *= #64 nz_var
scoreboard players operation #z nz_var *= #64 nz_var
execute store result storage necropolis:tmp a.x int 1 run scoreboard players get #x nz_var
execute store result storage necropolis:tmp a.z int 1 run scoreboard players get #z nz_var
function necropolis:mundo/celda with storage necropolis:tmp a
scoreboard players operation #x nz_var = #cx nz_var
scoreboard players operation #z nz_var = #cz nz_var
scoreboard players add #x nz_var 0
scoreboard players add #z nz_var 1
scoreboard players operation #x nz_var *= #64 nz_var
scoreboard players operation #z nz_var *= #64 nz_var
execute store result storage necropolis:tmp a.x int 1 run scoreboard players get #x nz_var
execute store result storage necropolis:tmp a.z int 1 run scoreboard players get #z nz_var
function necropolis:mundo/celda with storage necropolis:tmp a
scoreboard players operation #x nz_var = #cx nz_var
scoreboard players operation #z nz_var = #cz nz_var
scoreboard players add #x nz_var 1
scoreboard players remove #z nz_var 1
scoreboard players operation #x nz_var *= #64 nz_var
scoreboard players operation #z nz_var *= #64 nz_var
execute store result storage necropolis:tmp a.x int 1 run scoreboard players get #x nz_var
execute store result storage necropolis:tmp a.z int 1 run scoreboard players get #z nz_var
function necropolis:mundo/celda with storage necropolis:tmp a
scoreboard players operation #x nz_var = #cx nz_var
scoreboard players operation #z nz_var = #cz nz_var
scoreboard players add #x nz_var 1
scoreboard players add #z nz_var 0
scoreboard players operation #x nz_var *= #64 nz_var
scoreboard players operation #z nz_var *= #64 nz_var
execute store result storage necropolis:tmp a.x int 1 run scoreboard players get #x nz_var
execute store result storage necropolis:tmp a.z int 1 run scoreboard players get #z nz_var
function necropolis:mundo/celda with storage necropolis:tmp a
scoreboard players operation #x nz_var = #cx nz_var
scoreboard players operation #z nz_var = #cz nz_var
scoreboard players add #x nz_var 1
scoreboard players add #z nz_var 1
scoreboard players operation #x nz_var *= #64 nz_var
scoreboard players operation #z nz_var *= #64 nz_var
execute store result storage necropolis:tmp a.x int 1 run scoreboard players get #x nz_var
execute store result storage necropolis:tmp a.z int 1 run scoreboard players get #z nz_var
function necropolis:mundo/celda with storage necropolis:tmp a
