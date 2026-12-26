mkdir -p run && echo eula=true > run/eula.txt
printf 'level-type=ciudad_infinita\\:ciudad\nonline-mode=false\nfunction-permission-level=4\npause-when-empty-seconds=0\n' > run/server.properties
( sleep 100
  echo "forceload add 0 -64 127 63"; sleep 20
  echo "execute if block 100 64 -1 minecraft:rail"; echo "execute if block 100 25 11 minecraft:rail"; sleep 3
  echo stop ) | timeout 900 gradle runServer --console=plain > servidor.log 2>&1 || true
grep -nE 'Zona |ERROR|WARN|Exception|Failed|Unknown|Test (passed|failed)|has the following|Done \(|Incorrect|Expected' servidor.log | cut -c1-600 | head -600; echo RESUMEN; grep -E "DENTRO|following|Zona |ERROR|Exception|Can.t keep up|Stopping server|crash" servidor.log | cut -c1-300 | tail -40
