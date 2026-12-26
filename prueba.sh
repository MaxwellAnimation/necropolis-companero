mkdir -p run && echo eula=true > run/eula.txt
printf 'level-type=ciudad_infinita\\:ciudad\nonline-mode=false\nfunction-permission-level=4\npause-when-empty-seconds=0\n' > run/server.properties
( sleep 100
  for c in "forceload add 704 -32 864 80" "scoreboard players list" ; do echo "$c"; sleep 3; done
  sleep 20
  echo "execute positioned 768 63 0 run function necropolis:mundo/generar {x:768,z:0}"; sleep 8
  echo "execute if entity @e[type=ciudad_infinita:vagon]"; sleep 2
  echo "execute as @e[type=ciudad_infinita:vagon] run data get entity @s Pos"; sleep 10
  echo "execute as @e[type=ciudad_infinita:vagon] run data get entity @s Pos"; sleep 2
  echo "execute if block 772 25 12 minecraft:air"; echo "execute if block 772 24 8 minecraft:stone_bricks"; sleep 3
  echo "execute if entity @e[type=ciudad_infinita:asiento]"; sleep 2
  echo "execute as @e[type=ciudad_infinita:vagon] on passengers run tag @s add nz_montado"; sleep 2
  echo "execute if entity @e[tag=nz_montado]"; sleep 2
  echo "execute if block 265 60 20 minecraft:stone_brick_stairs"; echo "execute if block 299 25 20 minecraft:smooth_stone"; echo "execute if block 281 44 20 minecraft:stone_brick_stairs"; sleep 3
  echo "summon minecraft:armor_stand 792 66 20 {Tags:[\"nz_p\"]}"; sleep 1
  echo "execute as @e[tag=nz_p] run function necropolis:luz/alternar"; sleep 1
  echo "execute if entity @e[tag=nz_lamp]"; sleep 2
  for i in $(seq 1 12); do echo "loot spawn 280 80 20 loot necropolis:botin"; sleep 1; done
  echo "execute as @e[type=minecraft:item,nbt={Item:{id:\"minecraft:written_book\"}}] run data get entity @s Item"; sleep 3
  echo "execute at @e[type=ciudad_infinita:vagon] run summon minecraft:armor_stand ~2 ~1.5 ~ {Tags:[\"nz_dentro\"]}"; sleep 12
  echo "execute as @e[tag=nz_dentro] run data get entity @s Pos"; echo "execute as @e[type=ciudad_infinita:vagon] run data get entity @s Pos"; sleep 3
  echo "kill @e[type=ciudad_infinita:vagon]"; sleep 2
  echo "nz_reponer 768 0"; sleep 5
  echo "execute store result score #nv nz_var if entity @e[type=ciudad_infinita:vagon]"; echo "scoreboard players get #nv nz_var"; sleep 2
  echo "forceload add 512 -16 591 79"; sleep 10
  echo "function necropolis:mundo/celda {x:512,z:0}"; sleep 5
  echo "data get storage necropolis:mem"; sleep 2
  echo "execute positioned 530 64 20 run function necropolis:invocar/abominacion"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/alcantarilla"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/alto"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/arana"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/aullador"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/boca"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/bomba_pus"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/bombero"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/brasa"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/ceniza"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/cien_ojos"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/cientifico"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/cirujano"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/cirujano_jefe"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/colegial"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/coloso"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/cortado"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/cristal"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/cuervo"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/decapitado"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/demonio"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/desollado"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/devorador"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/enano"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/enfermera"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/estatica"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/estatua"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/flor_carne"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/fungoide"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/geoda"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/gritona"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/gusano"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/helado"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/hinchado"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/hueso"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/imitador"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/incendiado"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/jirafa"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/madre"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/micelio"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/minero"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/miniojo"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/muerto"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/musgo"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/novia"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/obrero"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/oficinista"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/ojo_errante"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/paciente"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/palido"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/payaso"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/perro"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/policia"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/prisionero"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/prisionero_jaula"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/pulpo"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/putrefacto"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/remendado"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/segador"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/sin_rostro"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/soldado"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/sombra"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/superviviente"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/television"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/titan"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/toxico"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/velocista"; sleep 1
  echo "execute positioned 530 64 20 run function necropolis:invocar/verdugo"; sleep 1
  sleep 15; echo "execute as @e[type=ciudad_infinita:vagon] run data get entity @s Pos"; sleep 2
  for c in "600 0" "900 0" "1200 0" "600 600" "-900 600" "1500 -600" "-1500 -900" "2100 300" "300 1500" "-2100 -300" "3000 3000" "-3000 1200"; do set -- $c; ax=$(( ($1/64)*64 )); az=$(( ($2/64)*64 )); echo "forceload add $((ax-32)) $((az-32)) $((ax+95)) $((az+95))"; sleep 12; echo "function necropolis:mundo/celda {x:$ax,z:$az}"; sleep 3; done
  echo stop ) | timeout 900 gradle runServer --console=plain > servidor.log 2>&1 || true
grep -nE 'Zona |ERROR|WARN|Exception|Failed|Unknown|Test (passed|failed)|has the following|Done \(|Incorrect|Expected' servidor.log | cut -c1-600 | head -600; echo RESUMEN; grep -E "DENTRO|following|Zona |ERROR|Exception|Can.t keep up|Stopping server|crash" servidor.log | cut -c1-300 | tail -40
