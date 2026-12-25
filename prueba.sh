mkdir -p run && echo eula=true > run/eula.txt
printf 'level-type=ciudad_infinita\\:ciudad\nonline-mode=false\nfunction-permission-level=4\npause-when-empty-seconds=0\n' > run/server.properties
( sleep 100
  for c in "forceload add 192 -32 352 80" "scoreboard players list" ; do echo "$c"; sleep 3; done
  sleep 20
  echo "execute positioned 256 63 0 run function necropolis:mundo/generar {x:256,z:0}"; sleep 8
  echo "execute if entity @e[type=ciudad_infinita:vagon]"; sleep 2
  echo "execute as @e[type=ciudad_infinita:vagon] run data get entity @s Pos"; sleep 10
  echo "execute as @e[type=ciudad_infinita:vagon] run data get entity @s Pos"; sleep 2
  echo "execute if block 260 25 12 minecraft:air"; echo "execute if block 260 24 8 minecraft:stone_bricks"; sleep 3
  echo "execute if entity @e[type=ciudad_infinita:asiento]"; sleep 2
  echo "execute as @e[type=ciudad_infinita:vagon] on passengers run tag @s add nz_montado"; sleep 2
  echo "execute if entity @e[tag=nz_montado]"; sleep 2
  echo "execute if block 265 60 20 minecraft:stone_brick_stairs"; echo "execute if block 299 25 20 minecraft:smooth_stone"; echo "execute if block 281 44 20 minecraft:stone_brick_stairs"; sleep 3
  echo "summon minecraft:armor_stand 280 66 20 {Tags:[\"nz_p\"]}"; sleep 1
  echo "execute as @e[tag=nz_p] run function necropolis:luz/alternar"; sleep 1
  echo "execute if entity @e[tag=nz_lamp]"; sleep 2
  for i in $(seq 1 12); do echo "loot spawn 280 80 20 loot necropolis:botin"; sleep 1; done
  echo "execute as @e[type=minecraft:item,nbt={Item:{id:\"minecraft:written_book\"}}] run data get entity @s Item"; sleep 3
  for t in zz_a zz_b; do echo "kill @e[type=minecraft:item]"; sleep 1; echo "loot spawn 280 80 20 loot necropolis:$t"; sleep 1; echo "say caso $t"; echo "execute as @e[type=minecraft:item] run data get entity @s Item"; sleep 2; done
  echo "give @a minecraft:stone"; echo "summon minecraft:item 280 80 20 {Item:{id:\"minecraft:written_book\",count:1,components:{\"minecraft:written_book_content\":{title:\"D\",author:\"A\",pages:[\"uno\"]}}},Tags:[\"zz\"]}"; sleep 2; echo "data get entity @e[tag=zz,limit=1] Item"; sleep 2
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
  echo stop ) | timeout 400 gradle runServer --console=plain > servidor.log 2>&1 || true
grep -nE 'ERROR|WARN|Exception|Failed|Unknown|Test (passed|failed)|has the following|Done \(|Incorrect|Expected' servidor.log | cut -c1-600 | head -150
python3 - <<'P'
import zipfile,glob,os,io
def abrir(z,d=0):
    seen=set()
    for n in z.namelist():
        if n.startswith('data/minecraft/loot_table/') and n.endswith('.json'):
            t=z.read(n).decode()
            for k in ('set_components','set_name','set_potion','set_damage','enchant_randomly'):
                if k in t and k not in seen:
                    seen.add(k); i=t.index(k); print('VAN',n,k,' '.join(t[max(0,i-200):i+200].split()))
        elif d<1 and n.endswith('.jar') and 'server' in n:
            if abrir(zipfile.ZipFile(io.BytesIO(z.read(n))),1): return True
    return bool(seen)
js=glob.glob(os.path.expanduser('~/.gradle/caches/fabric-loom/**/*.jar'),recursive=True)+glob.glob('.gradle/**/*.jar',recursive=True)
print('VAN jars',len(js),js[:8])
for j in js:
    if abrir(zipfile.ZipFile(j)): break
P
