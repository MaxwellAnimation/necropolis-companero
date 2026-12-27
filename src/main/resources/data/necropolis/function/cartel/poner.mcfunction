execute store result score #ct nz_var run random value 1..6
execute if score #ct nz_var matches 1 run function necropolis:cartel/c1
execute if score #ct nz_var matches 2 run function necropolis:cartel/c2
execute if score #ct nz_var matches 3 run function necropolis:cartel/c3
execute if score #ct nz_var matches 4 run function necropolis:cartel/c4
execute if score #ct nz_var matches 5 run function necropolis:cartel/c5
execute if score #ct nz_var matches 6 run function necropolis:cartel/c6
