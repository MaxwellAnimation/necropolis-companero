mkdir -p run && echo eula=true > run/eula.txt
for n in 1 2 3 4 5; do
rm -rf run/world run/crash-reports
printf 'level-type=ciudad_infinita\\:ciudad\nlevel-seed=%s\nonline-mode=false\nfunction-permission-level=4\npause-when-empty-seconds=0\n' $((n*7919)) > run/server.properties
( sleep 60
  echo "forceload add 192 -32 352 80"; sleep 15
  echo "execute positioned 256 63 0 run function necropolis:mundo/generar {x:256,z:0}"; sleep 8
  echo "execute at @e[type=ciudad_infinita:vagon] run summon minecraft:armor_stand ~2 ~2 ~ {Tags:[\"nz_dentro\"]}"; sleep 15
  echo "execute as @e[tag=nz_dentro] at @s run data get entity @s Pos"; echo "execute as @e[type=ciudad_infinita:vagon] run data get entity @s Pos"; sleep 3
  for a in "512 -16" "768 0" "-640 -640" "640 640"; do set -- $a; echo "forceload add $1 $2 $(($1+150)) $(($2+100))"; sleep 10; echo "function necropolis:mundo/celda {x:$1,z:0}"; sleep 3; done
  sleep 5; echo stop ) | timeout 250 gradle runServer --console=plain > servidor.log 2>&1 || true
echo "SEMILLA $n"; grep -E "following|Zona |Encountered|NullPointer" servidor.log | cut -c1-200
if ls run/crash-reports/*.txt >/dev/null 2>&1; then echo CRASH; grep -A45 -m1 'NullPointer\|Exception' run/crash-reports/*.txt | head -60; break; fi
done
