mkdir -p run && echo eula=true > run/eula.txt
printf 'level-type=ciudad_infinita\\:ciudad\nonline-mode=false\nfunction-permission-level=4\n' > run/server.properties
( sleep 100
  for c in "forceload add 192 -32 352 80" "scoreboard players list" ; do echo "$c"; sleep 3; done
  sleep 20
  echo "execute positioned 256 63 0 run function necropolis:mundo/generar {x:256,z:0}"; sleep 8
  echo "execute if entity @e[tag=nz_raiz]"; sleep 2
  echo "execute as @e[tag=nz_raiz] run data get entity @s Pos"; sleep 10
  echo "execute as @e[tag=nz_raiz] run data get entity @s Pos"; sleep 2
  echo "execute if block 260 25 12 minecraft:air"; echo "execute if block 260 24 8 minecraft:stone_bricks"; sleep 3
  echo stop ) | timeout 400 gradle runServer --console=plain > servidor.log 2>&1 || true
grep -nE 'ERROR|WARN|Exception|Failed|Unknown|Test (passed|failed)|has the following|Done \(|Incorrect|Expected' servidor.log | cut -c1-600 | head -150
