package prueba;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseRailBlock;

public class Prueba implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext juego) {
        var constructor = juego.worldBuilder();
        constructor.adjustSettings(estado -> {
            for (var tipo : estado.getNormalPresetList()) {
                if (String.valueOf(tipo.preset()).contains("ciudad_infinita")) estado.setWorldType(tipo);
            }
        });
        try (TestSingleplayerContext mundo = constructor.create()) {
            var s = mundo.getServer();
            juego.waitTicks(100);
            s.runCommand("gamemode creative @a");
            s.runCommand("difficulty peaceful");
            juego.waitTicks(200);
            juego.tryClickScreenButton("gui.jeg.magazine_mode.confirm");
            juego.waitTicks(10);

            // Armas en la mano: primera persona y vista de frente.
            aqui(s, "tp @s 30 66 9 -90 5");
            juego.waitTicks(100);
            for (String[] arma : new String[][]{{"iron_axe", "o_hacha"}, {"iron_sword", "o_machete"}, {"stone_sword", "o_bate"}}) {
                aqui(s, "item replace entity @s weapon.mainhand with minecraft:" + arma[0] + "[minecraft:item_model=\"necropolis:" + arma[1] + "\"]");
                juego.runOnClient(c -> c.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
                juego.waitTicks(30);
                juego.takeScreenshot(arma[1] + "_primera");
                juego.runOnClient(c -> c.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
                juego.waitTicks(20);
                juego.takeScreenshot(arma[1] + "_frente");
            }
            juego.runOnClient(c -> c.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));

            s.runCommand("difficulty easy");
            // Tanda 1: sed, comida, cura, pilas, cuervos, luces.
            System.setProperty("nz.rapido", "true");
            aqui(s, "tp @s 30 66 9 -90 20");
            s.runCommand("time set noon");
            s.runCommand("gamemode survival @a");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:ghast_tear[minecraft:custom_data={nz_cura:true}]");
            aqui(s, "item replace entity @s hotbar.1 with minecraft:bread 10");
            aqui(s, "scoreboard players set @s nz_inf 50");
            juego.waitTicks(30);
            juego.getInput().pressKey(o -> o.keyUse);
            juego.waitTicks(200);
            aqui(s, "execute if score @s nz_inf matches 0 run say PRUEBA CURA OK");
            aqui(s, "execute if score @s nz_sed matches ..99 run say PRUEBA SED BAJA OK");
            aqui(s, "execute if items entity @s container.* minecraft:rotten_flesh run say PRUEBA PODRIDA OK");
            for (String cosa : new String[]{"cura", "pilas", "mascara"}) aqui(s, "recipe give @s necropolis:" + cosa);
            aqui(s, "scoreboard players set @s nz_sed 30");
            aqui(s, "function necropolis:ave/posar");
            aqui(s, "execute if entity @e[tag=nz_ave,distance=..20] run say PRUEBA CUERVOS OK");
            juego.waitTicks(10);
            juego.takeScreenshot("cuervos_y_sed");
            aqui(s, "tp @s 37 66 12");
            juego.waitTicks(15);
            aqui(s, "execute if entity @e[tag=nz_vuela] run say PRUEBA CUERVOS VUELAN OK");
            juego.takeScreenshot("cuervos_vuelan");
            aqui(s, "item replace entity @s armor.head with minecraft:leather_helmet[minecraft:custom_data={nz_mascara:true},minecraft:dyed_color=2503224]");
            aqui(s, "summon minecraft:zombie ~2 ~ ~ {NoAI:1b,Tags:[\"nz_prueba\"]}");
            juego.waitTicks(10);
            s.runCommand("kill @e[tag=nz_prueba]");
            juego.waitTicks(20);
            aqui(s, "execute if entity @e[tag=nz_sangre,distance=..8] run say PRUEBA SANGRE OK");
            aqui(s, "tp @s ~ ~ ~ -90 50");
            juego.waitTicks(10);
            juego.takeScreenshot("sangre");
            aqui(s, "function necropolis:menu");
            System.setProperty("nz.rapido", "false");
            aqui(s, "item replace entity @s armor.head with minecraft:air");
            aqui(s, "scoreboard players set @s nz_sed 100");
            s.runCommand("gamemode creative @a");

            s.runCommand("difficulty easy");
            // Tanda 2: divisible, jefe por fases, lugares, alambre, temblor, logros.
            aqui(s, "tp @s 30 66 9 -90 20");
            aqui(s, "summon minecraft:zombie ~4 ~-2 ~ {NoAI:1b,Tags:[\"nz_listo\",\"nz_divide\"]}");
            juego.waitTicks(10);
            s.runCommand("kill @e[tag=nz_divide]");
            juego.waitTicks(20);
            aqui(s, "execute if entity @e[tag=nz_mitad] run say PRUEBA DIVIDE OK");
            s.runCommand("kill @e[tag=nz_mitad]");
            aqui(s, "function necropolis:invocar/cirujano_jefe");
            juego.waitTicks(20);
            s.runCommand("data merge entity @e[tag=nz_jefe,limit=1] {Health:30f,NoAI:1b}");
            juego.waitTicks(30);
            aqui(s, "execute if entity @e[tag=nz_fase3] run say PRUEBA FASE OK");
            juego.takeScreenshot("jefe");
            s.runCommand("kill @e[tag=nz_jefe]");
            for (String lugar : new String[]{"centro_comercial", "refugiados", "bandidos"}) {
                aqui(s, "tp @s 30 72 2000");
                juego.waitTicks(60);
                aqui(s, "execute positioned 40 63 1992 run function necropolis:lugar/" + lugar);
                aqui(s, "tp @s 36 72 1984 -40 30");
                juego.waitTicks(60);
                juego.takeScreenshot("lugar_" + lugar);
                s.runCommand("kill @e[type=!minecraft:player,x=40,y=63,z=1992,dx=16,dy=16,dz=16]");
            }
            aqui(s, "function necropolis:evento/temblor");
            juego.waitTicks(60);
            aqui(s, "function necropolis:evento/incendio");
            aqui(s, "function necropolis:evento/gran_horda");
            juego.waitTicks(40);
            juego.takeScreenshot("eventos");
            aqui(s, "execute if entity @s[advancements={necropolis:inicio=true,necropolis:jefe=false}] run say PRUEBA LOGROS OK");
            aqui(s, "function necropolis:kit");
            s.runCommand("kill @e[type=#necropolis:zombis]");
            s.runCommand("kill @e[tag=nz_incendio]");

            // Barra de sed: se ve y sube al tomar agua.
            aqui(s, "tp @s 30 64 9 -90 10");
            s.runCommand("gamemode survival @a");
            aqui(s, "scoreboard players set @s nz_sed 35");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:potion[potion_contents={potion:\"minecraft:water\"}]");
            juego.waitTicks(40);
            juego.takeScreenshot("sed_antes");
            juego.getInput().holdKeyFor(o -> o.keyUse, 45);
            juego.waitTicks(40);
            aqui(s, "execute if score @s nz_sed matches 70..80 run say PRUEBA TOMAR AGUA OK");
            juego.takeScreenshot("sed_despues");
            aqui(s, "scoreboard players set @s nz_sed 100");

            // Clases y reputación.
            aqui(s, "tp @s 30 66 9 -90 10");
            s.runCommand("gamemode survival @a");
            juego.waitTicks(30);
            aqui(s, "scoreboard players set @s nz_elegir 2");
            juego.waitTicks(50);
            aqui(s, "execute if score @s nz_clase matches 2 run say PRUEBA CLASE OK");
            aqui(s, "execute store result score #v nz_var run attribute @s minecraft:max_health get");
            aqui(s, "execute if score #v nz_var matches 24 run say PRUEBA MEJORA OK");
            aqui(s, "execute if items entity @s container.* jeg:pistol_ammo run say PRUEBA KIT OK");
            aqui(s, "tp @s 30 64 9 -90 10");
            juego.waitTicks(20);
            aqui(s, "summon minecraft:villager ~2 ~ ~ {NoAI:1b,Tags:[\"nz_refugiado\"]}");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:bread 3");
            juego.waitTicks(30);
            juego.getInput().pressKey(o -> o.keyUse);
            juego.waitTicks(20);
            aqui(s, "execute if score @s nz_rep matches 8 run say PRUEBA REPUTACION SUBE OK");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:air");
            aqui(s, "give @s minecraft:iron_ingot 10");
            juego.waitTicks(10);
            juego.getInput().pressKey(o -> o.keyUse);
            juego.waitTicks(20);
            juego.takeScreenshot("tienda");
            aqui(s, "scoreboard players set @s nz_elegir 11");
            juego.waitTicks(30);
            aqui(s, "execute store result score #h nz_var run clear @s minecraft:iron_ingot 0");
            aqui(s, "execute if score #h nz_var matches 8 run say PRUEBA COMPRA OK");
            for (int i = 0; i < 3; i++) {
                aqui(s, "damage @e[tag=nz_refugiado,limit=1] 1 minecraft:player_attack by @s");
                juego.waitTicks(15);
            }
            juego.waitTicks(30);
            aqui(s, "execute if score @s nz_rep matches ..-30 if entity @e[tag=nz_bandido,distance=..16] run say PRUEBA REPUTACION BAJA OK");
            s.runCommand("kill @e[tag=nz_bandido]");
            s.runCommand("gamemode creative @a");

            // Variantes de zombis: deben aparecer ciegos y divisibles.
            for (int i = 0; i < 60; i++) aqui(s, "summon minecraft:zombie ~3 ~-2 ~3 {NoAI:1b}");
            juego.waitTicks(20);
            aqui(s, "execute if entity @e[tag=nz_ciego] run say PRUEBA CIEGO OK");
            aqui(s, "execute if entity @e[tag=nz_divide] run say PRUEBA VARIANTE DIVIDE OK");
            s.runCommand("kill @e[type=#necropolis:zombis]");
            s.runCommand("difficulty peaceful");

            // Lista 2, tanda 1: infectados nuevos, jefes con botín y ladrón.
            s.runCommand("difficulty easy");
            aqui(s, "tp @s 30 64 9 -90 10");
            juego.waitTicks(20);
            for (String v : new String[]{"buzo", "electrico", "chatarra", "pegajoso", "gigante"}) {
                aqui(s, "summon minecraft:zombie ~5 ~ ~ {NoAI:1b,Tags:[\"nz_listo\",\"nz_n\"]}");
                aqui(s, "execute as @e[tag=nz_n] at @s run function necropolis:zombi/" + v);
                juego.waitTicks(10);
                juego.takeScreenshot("z_" + v);
                s.runCommand("kill @e[type=#necropolis:zombis]");
                juego.waitTicks(25);
            }
            aqui(s, "summon minecraft:zombie ~4 ~ ~ {NoAI:1b,Tags:[\"nz_listo\",\"nz_revive\"]}");
            juego.waitTicks(10);
            s.runCommand("kill @e[tag=nz_revive]");
            juego.waitTicks(140);
            aqui(s, "execute if entity @e[tag=nz_revivido] run say PRUEBA REVIVE OK");
            s.runCommand("kill @e[type=#necropolis:zombis]");
            for (String jefe : new String[]{"alcalde_jefe", "director_jefe"}) {
                aqui(s, "execute positioned ~5 ~ ~ run function necropolis:invocar/" + jefe);
                juego.waitTicks(20);
                juego.takeScreenshot(jefe);
                s.runCommand("kill @e[tag=nz_jefe]");
                juego.waitTicks(10);
            }
            aqui(s, "execute if entity @e[type=minecraft:item,nbt={Item:{id:\"minecraft:totem_of_undying\"}}] run say PRUEBA BOTIN OK");
            s.runCommand("kill @e[type=minecraft:item]");
            s.runCommand("gamemode survival @a");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:diamond 1");
            aqui(s, "effect give @s minecraft:resistance 30 4 true");
            aqui(s, "summon minecraft:zombie ~1.5 ~ ~ {Tags:[\"nz_listo\",\"nz_ladron\"]}");
            juego.waitTicks(40);
            aqui(s, "execute if entity @e[tag=nz_ladron,nbt={equipment:{offhand:{id:\"minecraft:diamond\"}}}] run say PRUEBA LADRON OK");
            s.runCommand("kill @e[type=#necropolis:zombis]");
            s.runCommand("kill @e[type=minecraft:item]");
            s.runCommand("gamemode creative @a");
            s.runCommand("difficulty peaceful");

            // Lista 2, tanda 2: refugio, torre, alarma y asalto, visita, traidor y objetos.
            s.runCommand("difficulty easy");
            s.runCommand("gamemode survival @a");
            aqui(s, "tp @s 30 64 9 -90 45");
            aqui(s, "effect give @s minecraft:resistance 60 4 true");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:stick[custom_data={nz_bandera:1b}]");
            juego.waitTicks(30);
            juego.getInput().pressKey(o -> o.keyUse);
            juego.waitTicks(20);
            aqui(s, "execute if score @s nz_base matches 1 run say PRUEBA REFUGIO OK");
            System.setProperty("nz.ataque", "true");
            juego.waitTicks(80);
            aqui(s, "execute if entity @e[tag=nz_asalto] run say PRUEBA ASALTO OK");
            s.runCommand("kill @e[type=#necropolis:zombis]");
            System.setProperty("nz.visita", "true");
            juego.waitTicks(80);
            aqui(s, "execute if entity @e[tag=nz_visita,distance=..10] run say PRUEBA VISITA OK");
            aqui(s, "tp @s ~ ~ ~ -40 10");
            juego.waitTicks(10);
            juego.takeScreenshot("visita");
            aqui(s, "scoreboard players set @s nz_elegir 21");
            juego.waitTicks(40);
            aqui(s, "execute if entity @e[tag=nz_vive] run say PRUEBA ACEPTAR OK");
            aqui(s, "tag @e[tag=nz_vive] add nz_traidor");
            System.setProperty("nz.traicion", "true");
            juego.waitTicks(220);
            aqui(s, "execute if entity @e[tag=nz_bandido] run say PRUEBA TRAIDOR OK");
            s.runCommand("kill @e[tag=nz_bandido]");
            aqui(s, "tp @s 30 64 9 -90 45");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:stick[custom_data={nz_torre:1b}]");
            juego.waitTicks(20);
            juego.getInput().pressKey(o -> o.keyUse);
            juego.waitTicks(20);
            aqui(s, "tp @s 24 68 9 -90 -10");
            juego.waitTicks(10);
            juego.takeScreenshot("torre");
            aqui(s, "function necropolis:kit_base");
            aqui(s, "execute if items entity @s container.* minecraft:spyglass run say PRUEBA KIT BASE OK");
            s.runCommand("gamemode creative @a");
            s.runCommand("difficulty peaceful");

            // Tabla de días récord.
            s.runCommand("kill @e[type=!player]");
            juego.runOnClient(c -> { if (!c.player.isAlive()) c.player.respawn(); });
            juego.waitTicks(60);
            s.runCommand("difficulty easy");
            s.runCommand("gamemode survival @a");
            aqui(s, "effect give @s minecraft:resistance 60 4 true");
            aqui(s, "effect give @s minecraft:instant_health 1 4 true");
            aqui(s, "tp @s 30 64 9 -90 0");
            juego.waitTicks(30);
            aqui(s, "scoreboard players set @s nz_vivo 2399");
            juego.waitTicks(40);
            aqui(s, "execute if score @s nz_record matches 2 run say PRUEBA RECORD OK");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:paper[custom_data={nz_tabla:1b}]");
            juego.waitTicks(20);
            juego.getInput().pressKey(o -> o.keyUse);
            juego.waitTicks(30);
            juego.takeScreenshot("tabla_record");
            aqui(s, "damage @s 1000 minecraft:generic_kill");
            juego.waitTicks(20);
            aqui(s, "execute if score @s nz_vivo matches 0 if score @s nz_record matches 2 run say PRUEBA RECORD MUERTE OK");
            juego.runOnClient(c -> c.player.respawn());
            juego.waitTicks(60);
            s.runCommand("gamemode creative @a");
            s.runCommand("difficulty peaceful");

            // Lista 2, tanda 3: lugares, estadísticas, música y compañeros.
            s.runCommand("kill @e[type=!player]");
            juego.waitTicks(20);
            s.runCommand("difficulty easy");
            s.runCommand("gamemode creative @a");
            aqui(s, "tp @s 30 90 40");
            juego.waitTicks(100);
            aqui(s, "execute positioned 16 63 32 run function necropolis:lugar/base_militar");
            aqui(s, "execute positioned 48 63 32 run function necropolis:lugar/mina");
            aqui(s, "execute positioned 0 63 32 run function necropolis:lugar/refugio_nuclear");
            juego.waitTicks(10);
            aqui(s, "execute if block 51 13 34 minecraft:ladder if block 59 13 46 minecraft:chest run say PRUEBA MINA OK");
            aqui(s, "execute if block 7 48 39 minecraft:ladder if block 12 48 44 minecraft:chest run say PRUEBA NUCLEAR OK");
            aqui(s, "execute if block 19 64 43 minecraft:chest run say PRUEBA MILITAR OK");
            s.runCommand("kill @e[type=!player]");
            aqui(s, "tp @s 24 78 22 0 30");
            juego.waitTicks(40);
            juego.takeScreenshot("base_militar");
            s.runCommand("gamemode survival @a");
            aqui(s, "tp @s 30 64 9 -90 10");
            aqui(s, "effect give @s minecraft:resistance 120 4 true");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:book[custom_data={nz_stats:1b}]");
            juego.waitTicks(20);
            juego.getInput().pressKey(o -> o.keyUse);
            juego.waitTicks(20);
            juego.takeScreenshot("estadisticas");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:air");
            aqui(s, "playsound necropolis:musica.ciudad record @s");
            juego.runOnClient(c -> c.player.connection.sendCommand("companero"));
            juego.waitTicks(30);
            juego.runOnClient(c -> c.player.connection.sendCommand("companero"));
            juego.waitTicks(30);
            juego.runOnClient(c -> c.player.connection.sendCommand("companero personalidad 3"));
            juego.waitTicks(40);
            aqui(s, "execute store result score @s nz_elegir if entity @e[type=necropolis_companero:superviviente]");
            aqui(s, "execute if score @s nz_elegir matches 2.. run say PRUEBA VARIOS OK");
            aqui(s, "execute if entity @e[type=necropolis_companero:superviviente,nbt={Personalidad:2}] run say PRUEBA PERSONALIDAD OK");
            aqui(s, "tp @s ~ ~ ~ -90 10");
            juego.waitTicks(20);
            juego.takeScreenshot("companeros");
            s.runCommand("kill @e[type=necropolis_companero:superviviente]");
            s.runCommand("gamemode creative @a");
            s.runCommand("difficulty peaceful");

            // Metro fantasma.
            System.setProperty("nz.fantasma", "true");
            s.runCommand("gamemode creative @a");
            aqui(s, "tp @s 2000 27 17 90 8");
            juego.waitTicks(300);
            aqui(s, "execute if entity @e[tag=nz_tren,nbt={Glowing:1b}] run say PRUEBA FANTASMA OK");
            juego.takeScreenshot("metro_fantasma");
            System.setProperty("nz.fantasma", "false");

            // Compañero: cumple las mismas órdenes que le da la IA.
            aqui(s, "tp @s 30 66 9 -90 20");
            aqui(s, "companero");
            juego.waitTicks(40);
            aqui(s, "companero orden [IR 40 64 9]");
            juego.waitTicks(100);
            aqui(s, "execute if entity @e[type=necropolis_companero:superviviente,x=40,y=64,z=9,distance=..3] run say PRUEBA ORDEN IR OK");
            aqui(s, "companero orden [QUEDARSE] [SALUDAR]");
            aqui(s, "tp @s 24 66 9");
            juego.waitTicks(100);
            aqui(s, "execute if entity @e[type=necropolis_companero:superviviente,x=40,y=64,z=9,distance=..3] run say PRUEBA ORDEN QUEDARSE OK");
            aqui(s, "companero orden [SEGUIR] [CORRER]");
            juego.waitTicks(120);
            aqui(s, "execute if entity @e[type=necropolis_companero:superviviente,distance=..6] run say PRUEBA ORDEN SEGUIR OK");
            juego.takeScreenshot("companero_ordenes");
            s.runCommand("kill @e[type=necropolis_companero:superviviente]");

            // Linterna: clic derecho en cada modo y con cada tipo de linterna.
            aqui(s, "tp @s 30 66 9 -90 25");
            s.runCommand("time set midnight");
            juego.waitTicks(100);
            String base = "minecraft:stick[minecraft:item_model=\"necropolis:o_linterna\",minecraft:custom_data=";
            for (String modo : new String[]{"survival", "creative", "adventure"}) {
                for (String dato : new String[]{"{nz_linterna:1b}", "{nz_linterna:true}"}) {
                    s.runCommand("gamemode " + modo + " @a");
                    aqui(s, "tag @s remove nz_lamp");
                    aqui(s, "item replace entity @s weapon.mainhand with " + base + dato + "]");
                    juego.waitTicks(20);
                    juego.getInput().pressKey(o -> o.keyUse);
                    juego.waitTicks(20);
                    System.out.println("PRUEBA LINTERNA " + modo + " " + dato + " luces_cliente=" + luces(juego));
                    aqui(s, "execute if entity @s[tag=nz_lamp] run say PRUEBA LAMPARA ENCENDIDA");
                    juego.takeScreenshot("luz_" + modo);
                }
            }
            // Vías: ¿hay riel en toda la distancia visible?
            rieles(juego, "AL APARECER");
            // ¿Cuántas veces pasa un tren de superficie en 60 segundos?
            aqui(s, "tp @s 30 66 9 -120 12");
            for (int i = 0; i < 12; i++) {
                juego.waitTicks(100);
                trenes(juego, "CALLE " + i);
                System.out.println("PRUEBA CUENTA calle " + cuenta(s));
                if (i == 2) juego.takeScreenshot("calle");
            }
            esperarTren(juego, 48, 64, "calle_tren_en_anden", s, "tp @s 24 68 9 -115 15");
            aqui(s, "tp @s 0 75 -1 -90 25");
            juego.waitTicks(60);
            juego.takeScreenshot("via_larga");
            rieles(juego, "VIA");
            aqui(s, "tp @s 2 65 26.5 -90 25");
            juego.waitTicks(60);
            juego.takeScreenshot("entrada");
            aqui(s, "tp @s 22 47 26.5 -90 30");
            juego.waitTicks(30);
            juego.takeScreenshot("escalera");
            aqui(s, "tp @s 3 27 21 -83 8");
            juego.waitTicks(60);
            juego.takeScreenshot("sala_metro");
            aqui(s, "tp @s 61 27 17 100 8");
            juego.waitTicks(30);
            juego.takeScreenshot("sala_metro_otro_lado");
            for (int i = 0; i < 6; i++) {
                juego.waitTicks(100);
                trenes(juego, "METRO " + i);
                System.out.println("PRUEBA CUENTA metro " + cuenta(s));
            }
            esperarTren(juego, 24, 25, "metro_en_anden", s, "tp @s 40 27 19 135 8");
            // subir al metro: de pie y sentado
            aqui(s, "execute as @e[type=ciudad_infinita:vagon,sort=nearest,limit=1] at @s run tp @p ~2 ~1.1 ~ -90 10");
            for (int i = 0; i < 6; i++) {
                juego.waitTicks(50);
                relativo(juego, "DE PIE " + i);
            }
            juego.takeScreenshot("de_pie");
            aqui(s, "ride @s mount @e[type=ciudad_infinita:asiento,limit=1,sort=nearest]");
            for (int i = 0; i < 7; i++) {
                juego.waitTicks(100);
                relativo(juego, "SENTADO " + i);
                rieles(juego, "VIAJANDO " + i);
            }
            juego.takeScreenshot("sentado");
            // Palanca de maquinista: detenido y luego en marcha.
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:lever[custom_data={nz_palanca:1b}]");
            juego.runOnClient(c -> c.player.setXRot(-70));
            juego.waitTicks(10);
            juego.getInput().pressKey(o -> o.keyUse);
            juego.waitTicks(100);
            relativo(juego, "PALANCA DETENIDO A");
            juego.waitTicks(100);
            relativo(juego, "PALANCA DETENIDO B");
            juego.getInput().pressKey(o -> o.keyUse);
            juego.waitTicks(100);
            relativo(juego, "PALANCA LENTO");
            juego.takeScreenshot("palanca");
            aqui(s, "item replace entity @s weapon.mainhand with minecraft:air");
            aqui(s, "ride @s dismount");

            // Vías en el servidor, avanzando mucho en las dos direcciones.
            for (int x : new int[]{0, 384, 700, 1100, 1550, -384, -900}) {
                aqui(s, "tp @s " + x + " 80 9");
                juego.waitTicks(200);
                String resultado = vias(s, x);
                System.out.println("PRUEBA SERVIDOR en x=" + x + " " + resultado);
                if (resultado.contains("desde=")) {
                    juego.waitTicks(200);
                    System.out.println("PRUEBA SERVIDOR en x=" + x + " 10 s despues " + vias(s, x));
                }
                if (x == 0 || x == 384) System.out.println("PRUEBA ESTACION x=" + x + " " + estacion(s, x));
            }
            // Dos trenes puestos a propósito uno encima del otro: deben separarse solos.
            aqui(s, "tp @s 110 75 70 -180 30");
            juego.waitTicks(100);
            for (int x : new int[]{100, 112}) {
                s.runCommand("execute in minecraft:overworld positioned " + x + ".5 64 64.5 run function necropolis:tren/crear_superficie");
            }
            double menor = 1000;
            for (int i = 0; i < 40; i++) {
                juego.waitTicks(20);
                double hueco = hueco(s);
                if (i >= 20) menor = Math.min(menor, hueco);
                if (i % 5 == 0) System.out.println("PRUEBA HUECO s=" + i + " " + hueco);
                if (i == 25) juego.takeScreenshot("dos_trenes");
            }
            System.out.println("PRUEBA HUECO MINIMO " + menor);
            System.out.println("PRUEBA ALTURAS " + s.computeOnServer(servidor -> {
                String texto = "";
                for (var e : servidor.overworld().getAllEntities()) {
                    if (e.getType().toString().contains("vagon")) texto += " y=" + e.getY();
                }
                return texto;
            }) + " " + vias(s, 100));
        }
    }

    private String vias(TestServerContext s, int centro) {
        return s.computeOnServer(servidor -> {
            var mundo = servidor.overworld();
            String texto = "";
            for (int[] linea : new int[][]{{64, -1}, {64, 1}, {25, 11}, {25, 13}}) {
                int cargados = 0, faltan = 0, primero = 0;
                for (int x = centro - 150; x <= centro + 150; x++) {
                    if (mundo.getChunkSource().getChunkNow(x >> 4, linea[1] >> 4) == null) continue;
                    cargados++;
                    if (!(mundo.getBlockState(new BlockPos(x, linea[0], linea[1])).getBlock() instanceof BaseRailBlock) && faltan++ == 0) primero = x;
                }
                texto += "z=" + linea[1] + " cargados=" + cargados + " sin_riel=" + faltan + (faltan > 0 ? " desde=" + primero : "") + "; ";
            }
            return texto;
        });
    }

    /** Revisa andén, escalera y túnel subterráneo bloque a bloque. */
    private String estacion(TestServerContext s, int base) {
        return s.computeOnServer(servidor -> {
            var mundo = servidor.overworld();
            int sinPiso = 0, tapado = 0, peldanos = 0, paso = 0, tunel = 0;
            for (int u = 2; u <= 61; u++) {
                for (int w = 15; w <= 22; w++) {
                    if (mundo.getBlockState(new BlockPos(base + u, 25, w)).isAir()) sinPiso++;
                    if (w != 19 && !mundo.getBlockState(new BlockPos(base + u, 27, w)).isAir()) tapado++;
                }
            }
            for (int u = 6; u <= 43; u++) {
                int alto = 63 - (u - 5);
                for (int w = 25; w <= 27; w++) {
                    if (!String.valueOf(mundo.getBlockState(new BlockPos(base + u, alto, w)).getBlock()).contains("stairs")) peldanos++;
                    for (int y = 1; y <= 3; y++) if (!mundo.getBlockState(new BlockPos(base + u, alto + y, w)).isAir()) paso++;
                }
            }
            for (int x = base - 30; x <= base + 90; x++) {
                for (int y = 40; y <= 42; y++) {
                    var bloque = mundo.getBlockState(new BlockPos(x, y, 35));
                    if (!bloque.isAir() && tunel++ < 3) System.out.println("PRUEBA TUNEL bloque en " + x + " " + y + " 35: " + bloque.getBlock());
                }
            }
            return "anden_sin_piso=" + sinPiso + " anden_tapado=" + tapado + " peldanos_rotos=" + peldanos
                    + " escalera_tapada=" + paso + " tunel_tapado=" + tunel;
        });
    }

    /** Cuántos trenes y piezas de tren hay, y cuánto tarda el servidor en cada tick. */
    private String cuenta(TestServerContext s) {
        return s.computeOnServer(servidor -> {
            int trenes = 0, piezas = 0;
            for (var mundo : servidor.getAllLevels()) {
                for (var e : mundo.getAllEntities()) {
                    String tipo = e.getType().toString();
                    if (tipo.contains("vagon")) trenes++;
                    else if (tipo.contains("block_display")) piezas++;
                }
            }
            return "trenes=" + trenes + " piezas=" + piezas + " ms_por_tick=" + servidor.getAverageTickTimeNanos() / 1000000.0;
        });
    }

    /** Menor distancia entre dos trenes de la misma línea. */
    private double hueco(TestServerContext s) {
        return s.computeOnServer(servidor -> {
            var mundo = servidor.overworld();
            java.util.List<net.minecraft.world.entity.Entity> trenes = new java.util.ArrayList<>();
            for (var e : mundo.getAllEntities()) if (e.getType().toString().contains("vagon")) trenes.add(e);
            double menor = 1000;
            for (var a : trenes) {
                for (var b : trenes) {
                    if (a != b && Math.abs(a.getZ() - b.getZ()) < 1 && Math.abs(a.getY() - b.getY()) < 1) {
                        menor = Math.min(menor, Math.abs(a.getX() - b.getX()));
                    }
                }
            }
            return menor;
        });
    }

    /** Espera a que un tren esté detenido en la estación y saca la foto. */
    private void esperarTren(ClientGameTestContext juego, int x, int y, String foto, TestServerContext s, String desde) {
        aqui(s, desde);
        for (int i = 0; i < 90; i++) {
            juego.waitTicks(20);
            boolean esta = juego.computeOnClient(c -> {
                for (var e : c.level.entitiesForRendering()) {
                    if (e.getType().toString().contains("vagon") && Math.abs(e.getX() - x) < 1.5 && Math.abs(e.getY() - y) < 1) return true;
                }
                return false;
            });
            if (esta) {
                juego.waitTicks(30);
                juego.takeScreenshot(foto);
                System.out.println("PRUEBA " + foto + " llego tras " + i + " s");
                return;
            }
        }
        juego.takeScreenshot(foto);
        System.out.println("PRUEBA " + foto + " NO LLEGO");
    }

    private void trenes(ClientGameTestContext juego, String momento) {
        System.out.println("PRUEBA " + momento + " " + juego.computeOnClient(c -> {
            String texto = "jugador=" + c.player.blockPosition().toShortString();
            for (var e : c.level.entitiesForRendering()) {
                if (e.getType().toString().contains("vagon")) {
                    texto += " | tren x=" + Math.round(e.getX()) + " y=" + Math.round(e.getY()) + " z=" + e.getZ() + " piezas=" + e.getPassengers().size();
                }
            }
            return texto;
        }));
    }

    /** Cuenta, en los trozos que el cliente tiene cargados, cuántos metros de vía faltan. */
    private void rieles(ClientGameTestContext juego, String momento) {
        System.out.println("PRUEBA RIELES " + momento + " " + juego.computeOnClient(c -> {
            String texto = "";
            int px = c.player.getBlockX(), fila = Math.floorDiv(c.player.getBlockZ() + 32, 64) * 64;
            for (int[] linea : new int[][]{{64, fila - 1}, {25, fila + 11}}) {
                int cargados = 0, faltan = 0, primero = 0;
                for (int x = px - 160; x <= px + 160; x++) {
                    if (!c.level.getChunkSource().hasChunk(x >> 4, linea[1] >> 4)) continue;
                    cargados++;
                    if (!(c.level.getBlockState(new BlockPos(x, linea[0], linea[1])).getBlock() instanceof BaseRailBlock)) {
                        if (faltan++ == 0) primero = x;
                    }
                }
                texto += "y=" + linea[0] + " cargados=" + cargados + " sin_riel=" + faltan + (faltan > 0 ? " desde_x=" + primero : "") + "; ";
            }
            return texto;
        }));
    }

    private String luces(ClientGameTestContext juego) {
        return juego.computeOnClient(c -> {
            int n = 0; String donde = "";
            for (BlockPos p : BlockPos.betweenClosed(c.player.blockPosition().offset(-18, -6, -18), c.player.blockPosition().offset(18, 8, 18))) {
                if (c.level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.LIGHT)) { n++; donde += " " + p.toShortString(); }
            }
            return n + donde + " jugador=" + c.player.blockPosition().toShortString();
        });
    }

    private void relativo(ClientGameTestContext juego, String momento) {
        System.out.println("PRUEBA " + momento + " " + juego.computeOnClient(c -> {
            String texto = "sentado=" + c.player.isPassenger() + " jugador=" + c.player.position();
            for (var e : c.level.entitiesForRendering()) {
                if (e.getType().toString().contains("vagon") && Math.abs(e.getX() - c.player.getX()) < 40 && Math.abs(e.getY() - c.player.getY()) < 6) {
                    texto += " respecto_al_tren=" + c.player.position().subtract(e.position()) + " tren_x=" + e.getX();
                }
            }
            return texto;
        }));
    }

    private void aqui(TestServerContext s, String orden) {
        s.runCommand("execute as @p at @s run " + orden);
    }
}
