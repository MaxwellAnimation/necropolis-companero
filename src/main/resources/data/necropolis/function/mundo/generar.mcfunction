$nz_zona $(x) $(z)
$data modify storage necropolis:mem c."$(x)_$(z)" set value 1b
$scoreboard players set #est nz_var $(x)
scoreboard players operation #est nz_var %= #384 nz_var
execute unless score #est nz_var matches 0 run function necropolis:subsuelo/tuneles
execute if score #est nz_var matches 0 run function necropolis:subsuelo/tunel_paso
execute store result score #s nz_var run random value 1..8
execute unless score #est nz_var matches 0 if score #s nz_var matches 1 run function necropolis:subsuelo/bunker
execute unless score #est nz_var matches 0 if score #s nz_var matches 2 run function necropolis:subsuelo/cloaca
execute unless score #est nz_var matches 0 if score #s nz_var matches 3 run function necropolis:subsuelo/morgue
execute unless score #est nz_var matches 0 if score #s nz_var matches 4 run function necropolis:subsuelo/colmena
execute unless score #est nz_var matches 0 if score #s nz_var matches 5 run function necropolis:subsuelo/armeria
execute unless score #est nz_var matches 0 if score #s nz_var matches 6 run function necropolis:subsuelo/cripta
execute unless score #est nz_var matches 0 if score #s nz_var matches 7 run function necropolis:subsuelo/refugio
execute unless score #est nz_var matches 0 if score #s nz_var matches 8 run function necropolis:subsuelo/huevos
$scoreboard players set #gx nz_var $(x)
scoreboard players operation #gx nz_var %= #384 nz_var
$scoreboard players set #gx nz_var $(x)
scoreboard players operation #gx nz_var %= #768 nz_var
execute store result score #l nz_var run random value 1..42
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 1 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/hospital
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 2 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/comisaria
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 3 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/campamento_militar
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 4 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/supermercado
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 5 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/escuela
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 6 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/iglesia_cementerio
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 7 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/gasolinera
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 8 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/laboratorio
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 9 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/bomberos
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 10 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/nido_infectado
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 11 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/carcel
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 12 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/hotel
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 13 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/biblioteca
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 14 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/cine
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 15 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/parque_infantil
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 16 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/helicoptero_caido
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 17 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/choque_multiple
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 18 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/fabrica_toxica
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 19 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/zona_cuarentena
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 20 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/altar_de_la_madre
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 21 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/aeropuerto
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 22 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/puerto
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 23 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/parque_diversiones
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 24 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/estadio
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 25 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/zoologico
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 26 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/acuario
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 27 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/rascacielos
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 28 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/puente_colapsado
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 29 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/central_electrica
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 30 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/barrio_inundado
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 31 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/refugiados
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 32 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/bandidos
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 33 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/centro_comercial
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 34 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/centro_comercial
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 35 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/refugiados
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 36 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/refugiados
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 37 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/mina
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 38 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/mina
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 39 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/base_militar
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 40 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/base_militar
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 41 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/refugio_nuclear
execute if score #zona nz_var matches 0 unless score #est nz_var matches 0 if score #l nz_var matches 42 positioned ~16 ~ ~16 unless entity @a[distance=..34] run function necropolis:lugar/refugio_nuclear
execute store result score #q nz_var run random value 1..6
execute if score #q nz_var matches 1 if score #gusano nz_op matches 1 positioned ~48 ~-23 ~33 unless entity @e[tag=nz_gusano] run function necropolis:invocar/gusano
execute if score #q nz_var matches 2..3 if score #super nz_op matches 1 positioned ~12 ~1 ~14 run function necropolis:invocar/superviviente
