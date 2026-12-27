execute align xyz positioned ~0.5 ~0.08 ~0.5 run summon minecraft:item_display ~ ~ ~ {Tags:["nz_ave","nz_nueva"],teleport_duration:2,item:{id:"minecraft:stick",count:1,components:{"minecraft:item_model":"necropolis:c_cuervo"}},transformation:{translation:[0f,0f,0f],scale:[0.6f,0.6f,0.6f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}
execute store result entity @e[tag=nz_nueva,limit=1] Rotation[0] float 1 run random value 0..359
tag @e[tag=nz_nueva] remove nz_nueva
