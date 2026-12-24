execute facing entity @e[type=#necropolis:zombis,distance=..14,sort=nearest,limit=1] eyes run particle minecraft:crit ^ ^1.4 ^2 0.05 0.05 0.05 0 12 force
playsound minecraft:block.dispenser.launch block @a ~ ~ ~ 1 1.6
damage @e[type=#necropolis:zombis,distance=..14,sort=nearest,limit=1] 6 minecraft:generic
