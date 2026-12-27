scoreboard objectives add nz_var dummy
scoreboard objectives add nz_cd dummy
scoreboard players set #64 nz_var 64
scoreboard players set #t nz_var 0
scoreboard players set #u nz_var 0
scoreboard players set #v nz_var 0
scoreboard objectives add nz_id dummy
scoreboard objectives add nz_t dummy
scoreboard players add #id nz_var 0
scoreboard players set #128 nz_var 128
scoreboard players set #256 nz_var 256
scoreboard players set #384 nz_var 384
scoreboard players set #768 nz_var 768
scoreboard objectives add nz_op dummy
scoreboard objectives add nz_puerta dummy
scoreboard objectives add nz_inf dummy
scoreboard objectives add nz_dano minecraft.custom:minecraft.damage_taken
scoreboard objectives add nz_man minecraft.used:minecraft.golden_apple
scoreboard objectives add nz_muertes deathCount
execute unless score #super nz_op matches 0.. run scoreboard players set #super nz_op 1
execute unless score #eventos nz_op matches 0.. run scoreboard players set #eventos nz_op 1
execute unless score #infeccion nz_op matches 0.. run scoreboard players set #infeccion nz_op 1
execute unless score #gusano nz_op matches 0.. run scoreboard players set #gusano nz_op 1
execute unless score #trenes nz_op matches 0.. run scoreboard players set #trenes nz_op 1
scoreboard players add #sirena nz_var 0
scoreboard players add #niebla nz_var 0
scoreboard players add #acida nz_var 0
scoreboard players add #luna nz_var 0
scoreboard players add #tor nz_var 0

scoreboard objectives add nz_sed dummy
scoreboard objectives add nz_pila dummy
scoreboard objectives add nz_bebio minecraft.used:minecraft.potion
scoreboard objectives add nz_leche minecraft.used:minecraft.milk_bucket
execute unless score #duro nz_op matches 0.. run scoreboard players set #duro nz_op 1
