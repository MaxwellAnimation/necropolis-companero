package com.necropolis.mundo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.scores.Objective;

/** Refugio propio, visitas que piden quedarse, granada de ruido, bengala, binoculares y walkie-talkie. */
final class Base {
    private Base() {}

    private record Ruido(ServerLevel mundo, BlockPos donde, int hasta) {}

    private static final java.util.List<Ruido> ruidos = new java.util.ArrayList<>();
    private static final Map<UUID, Integer> alarma = new HashMap<>();
    private static final Map<UUID, Long> ataque = new HashMap<>();

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(Base::tick);
        UseItemCallback.EVENT.register((jugador, mundo, mano) -> {
            ItemStack pila = jugador.getItemInHand(mano);
            boolean ruido = marcado(pila, "nz_ruido"), bengala = marcado(pila, "nz_bengala"), walkie = marcado(pila, "nz_walkie");
            if (!ruido && !bengala && !walkie) return InteractionResult.PASS;
            if (jugador instanceof ServerPlayer j) {
                if (walkie) walkie(j);
                else {
                    if (ruido) ruido(j);
                    else bengala(j);
                    if (!j.isCreative()) pila.shrink(1);
                }
            }
            return InteractionResult.SUCCESS;
        });
        UseBlockCallback.EVENT.register((jugador, mundo, mano, golpe) -> {
            ItemStack pila = jugador.getItemInHand(mano);
            boolean bandera = marcado(pila, "nz_bandera"), martillo = marcado(pila, "nz_martillo"), torre = marcado(pila, "nz_torre");
            if (!bandera && !martillo && !torre) return InteractionResult.PASS;
            if (jugador instanceof ServerPlayer j) {
                BlockPos p = golpe.getBlockPos();
                if (bandera) declarar(j, p.above());
                else if (martillo) mejorar(j, p);
                else {
                    torre(j, p.relative(golpe.getDirection()));
                    if (!j.isCreative()) pila.shrink(1);
                }
            }
            return InteractionResult.SUCCESS;
        });
    }

    // ---------- Refugio ----------
    private static void declarar(ServerPlayer j, BlockPos p) {
        poner(j, "nz_bx", p.getX());
        poner(j, "nz_by", p.getY());
        poner(j, "nz_bz", p.getZ());
        poner(j, "nz_base", 1);
        decir(j, "Este es tu refugio. Te avisará si se acercan y de noche lo atacarán.", "green");
        como(j, "particle minecraft:happy_villager " + p.getX() + " " + p.getY() + " " + p.getZ() + " 2 1 2 0 60 force");
    }

    static BlockPos base(ServerPlayer j) {
        return puntos(j, "nz_base") == 1 ? new BlockPos(puntos(j, "nz_bx"), puntos(j, "nz_by"), puntos(j, "nz_bz")) : null;
    }

    /** Madera, piedra, ladrillo y pizarra reforzada: cada golpe sube un nivel y gasta material. */
    private static void mejorar(ServerPlayer j, BlockPos p) {
        ServerLevel mundo = (ServerLevel) j.level();
        var estado = mundo.getBlockState(p);
        boolean madera = estado.is(net.minecraft.tags.BlockTags.PLANKS);
        var nuevo = madera ? Blocks.COBBLESTONE : estado.is(Blocks.COBBLESTONE) ? Blocks.STONE_BRICKS
                : estado.is(Blocks.STONE_BRICKS) ? Blocks.POLISHED_DEEPSLATE : null;
        if (nuevo == null) {
            decir(j, "Ese bloque no se puede reforzar (tablas, roca o ladrillo de piedra).", "gray");
            return;
        }
        var cuesta = madera || estado.is(Blocks.COBBLESTONE) ? Items.COBBLESTONE : Items.IRON_INGOT;
        if (!j.isCreative() && !quitar(j, cuesta, 1)) {
            decir(j, "Te falta " + (cuesta == Items.COBBLESTONE ? "roca" : "hierro") + ".", "red");
            return;
        }
        mundo.setBlockAndUpdate(p, nuevo.defaultBlockState());
        como(j, "playsound minecraft:block.anvil.use block @a ~ ~ ~ 0.5 1.4");
    }

    private static void torre(ServerPlayer j, BlockPos p) {
        int x = p.getX(), y = p.getY(), z = p.getZ();
        for (int dx : new int[]{-2, 2}) for (int dz : new int[]{-2, 2}) {
            como(j, "fill " + (x + dx) + " " + y + " " + (z + dz) + " " + (x + dx) + " " + (y + 6) + " " + (z + dz) + " minecraft:spruce_log keep");
        }
        como(j, "fill " + (x - 2) + " " + (y + 6) + " " + (z - 2) + " " + (x + 2) + " " + (y + 6) + " " + (z + 2) + " minecraft:spruce_planks keep");
        como(j, "fill " + (x - 2) + " " + (y + 7) + " " + (z - 2) + " " + (x + 2) + " " + (y + 7) + " " + (z + 2) + " minecraft:spruce_fence outline");
        como(j, "fill " + x + " " + y + " " + z + " " + x + " " + (y + 6) + " " + z + " minecraft:scaffolding");
        como(j, "setblock " + (x + 1) + " " + (y + 7) + " " + (z + 1) + " minecraft:lantern keep");
    }

    private static void vigilar(MinecraftServer s, ServerPlayer j, int t) {
        BlockPos base = base(j);
        if (base == null || !base.closerThan(j.blockPosition(), 128)) return;
        ServerLevel mundo = (ServerLevel) j.level();
        var caja = new net.minecraft.world.phys.AABB(base).inflate(16, 6, 16);
        if (!mundo.getEntitiesOfClass(Mob.class, caja, m -> m instanceof Enemy && m.isAlive()).isEmpty()
                && t - alarma.getOrDefault(j.getUUID(), -10000) > 600) {
            alarma.put(j.getUUID(), t);
            como(j, "playsound minecraft:block.bell.use block @s ~ ~ ~ 1 0.8");
            decir(j, "¡Alarma! Hay infectados en tu refugio.", "red");
        }
        // Lluvia: los calderos del refugio se llenan.
        if (t % 600 == 0 && mundo.isRaining()) {
            for (BlockPos q : BlockPos.betweenClosed(base.offset(-12, -2, -12), base.offset(12, 8, 12))) {
                var e = mundo.getBlockState(q);
                if (!mundo.canSeeSky(q.above())) continue;
                if (e.is(Blocks.CAULDRON)) mundo.setBlockAndUpdate(q.immutable(), Blocks.WATER_CAULDRON.defaultBlockState());
                else if (e.is(Blocks.WATER_CAULDRON) && e.getValue(LayeredCauldronBlock.LEVEL) < 3) {
                    mundo.setBlockAndUpdate(q.immutable(), e.setValue(LayeredCauldronBlock.LEVEL, e.getValue(LayeredCauldronBlock.LEVEL) + 1));
                }
            }
        }
        // Un ataque por noche.
        long noche = s.getTickCount() / 12000L;
        boolean forzado = Boolean.getBoolean("nz.ataque");
        if ((mundo.isDarkOutside() || forzado) && base.closerThan(j.blockPosition(), 48) && !j.isCreative()
                && (forzado || ataque.getOrDefault(j.getUUID(), -1L) != noche) && (forzado || ThreadLocalRandom.current().nextInt(30) == 0)) {
            ataque.put(j.getUUID(), noche);
            System.setProperty("nz.ataque", "false");
            decir(j, "¡Atacan tu refugio!", "dark_red");
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3;
                como(j, "summon minecraft:zombie " + (base.getX() + (int) (Math.cos(a) * 18)) + " " + base.getY() + " " + (base.getZ() + (int) (Math.sin(a) * 18))
                        + " {Tags:[\"nz_asalto\"]}");
            }
        }
    }

    // ---------- Visitas ----------
    private static void visitas(MinecraftServer s, ServerPlayer j, int t) {
        boolean rapido = Boolean.getBoolean("nz.visita");
        var cerca = j.level().getEntities(j, j.getBoundingBox().inflate(48), e -> e.entityTags().contains("nz_visita"));
        if (cerca.isEmpty()) {
            if (rapido || t % 6000 == 3000 && ThreadLocalRandom.current().nextBoolean()) llegar(j);
            System.setProperty("nz.visita", "false");
            return;
        }
        Entity v = cerca.get(0);
        if (v.distanceToSqr(j) < 25 && !v.entityTags().contains("nz_pregunto")) {
            v.addTag("nz_pregunto");
            decir(j, "Superviviente: Llevo días solo... ¿Puedo quedarme contigo?", "yellow");
            opcion(j, 21, "Sí, quédate", "green");
            opcion(j, 22, "No, sigue tu camino", "red");
        }
    }

    private static void llegar(ServerPlayer j) {
        int skin = 1 + ThreadLocalRandom.current().nextInt(10);
        como(j, "summon minecraft:mannequin ~3 ~ ~2 {Tags:[\"nz_visita\"],CustomName:\"Superviviente\",CustomNameVisible:1b,hide_description:1b,profile:{texture:\"necropolis_companero:entity/skin" + skin + "\"}}");
        decir(j, "Alguien se acerca...", "gray");
    }

    static void responder(ServerPlayer j, int numero) {
        var cerca = j.level().getEntities(j, j.getBoundingBox().inflate(12), e -> e.entityTags().contains("nz_visita"));
        if (cerca.isEmpty()) return;
        Entity v = cerca.get(0);
        if (numero == 22) {
            decir(j, "Superviviente: Entiendo... suerte.", "gray");
            v.discard();
            return;
        }
        v.removeTag("nz_visita");
        v.addTag("nz_refugiado");
        v.addTag("nz_vive");
        if (ThreadLocalRandom.current().nextInt(5) == 0) v.addTag("nz_traidor");
        BlockPos base = base(j);
        if (base != null) como(j, "tp " + v.getStringUUID() + " " + (base.getX() + 1.5) + " " + base.getY() + " " + (base.getZ() + 1.5));
        decir(j, "Superviviente: ¡Gracias! Toma, es lo que tengo." + (base != null ? " Te espero en el refugio." : ""), "green");
        como(j, "give @s minecraft:iron_ingot " + (2 + ThreadLocalRandom.current().nextInt(5)));
    }

    private static void convivir(MinecraftServer s, ServerPlayer j, int t) {
        if (t % 200 != 0 || !j.level().isDarkOutside() && !Boolean.getBoolean("nz.traicion")) return;
        for (Entity v : j.level().getEntities(j, j.getBoundingBox().inflate(32), e -> e.entityTags().contains("nz_traidor"))) {
            if (!Boolean.getBoolean("nz.traicion") && ThreadLocalRandom.current().nextInt(20) != 0) continue;
            quitar(j, Items.IRON_INGOT, 8);
            quitar(j, Items.BREAD, 6);
            decir(j, "¡Era un traidor! Se llevó parte de tu hierro y tu pan.", "dark_red");
            cmd(s, "execute at " + v.getStringUUID() + " run summon minecraft:pillager ~ ~ ~ {Tags:[\"nz_bandido\"],CustomName:\"Traidor\",equipment:{mainhand:{id:\"minecraft:crossbow\",count:1}}}");
            v.discard();
            System.setProperty("nz.traicion", "false");
        }
    }

    // ---------- Objetos ----------
    private static void ruido(ServerPlayer j) {
        ServerLevel mundo = (ServerLevel) j.level();
        var golpe = j.pick(20, 1.0f, false);
        BlockPos p = BlockPos.containing(golpe.getLocation());
        ruidos.add(new Ruido(mundo, p, mundo.getServer().getTickCount() + 200));
        como(j, "playsound minecraft:entity.firework_rocket.large_blast player @a " + p.getX() + " " + p.getY() + " " + p.getZ() + " 2 0.6");
        decir(j, "Los infectados van hacia el ruido.", "gray");
    }

    private static void bengala(ServerPlayer j) {
        como(j, "summon minecraft:firework_rocket ~ ~2 ~ {LifeTime:30,FireworksItem:{id:\"minecraft:firework_rocket\",count:1,components:{\"minecraft:fireworks\":{explosions:[{shape:\"large_ball\",colors:[16711680],has_trail:1b}],flight_duration:2}}}}");
        como(j, "effect give @e[type=#necropolis:zombis,distance=..48] minecraft:glowing 20 0 true");
        como(j, "effect give @s minecraft:night_vision 20 0 true");
    }

    private static void walkie(ServerPlayer j) {
        var compas = j.level().getEntities(j, j.getBoundingBox().inflate(128), e -> e.getType().toString().contains("superviviente"));
        como(j, "playsound minecraft:block.note_block.bit player @s ~ ~ ~ 1 1.2");
        if (compas.isEmpty()) {
            decir(j, "Walkie: solo se oye estática.", "gray");
            return;
        }
        boolean esperar = j.isShiftKeyDown();
        como(j, "companero orden [" + (esperar ? "QUEDARSE" : "SEGUIR") + "]");
        for (Entity c : compas) {
            if (!esperar && c.distanceToSqr(j) > 400) c.teleportTo(j.getX() + 1, j.getY(), j.getZ() + 1);
            decir(j, "Walkie: " + (esperar ? "Aquí me quedo." : "Voy contigo.") + " (vida " + (int) ((net.minecraft.world.entity.LivingEntity) c).getHealth() + ")", "aqua");
        }
    }

    private static void tick(MinecraftServer s) {
        int t = s.getTickCount();
        if (t % 10 != 0) return;
        ruidos.removeIf(r -> {
            var caja = new net.minecraft.world.phys.AABB(r.donde()).inflate(24, 8, 24);
            for (Mob m : r.mundo().getEntitiesOfClass(Mob.class, caja, x -> x instanceof Enemy)) {
                m.setTarget(null);
                m.getNavigation().moveTo(r.donde().getX(), r.donde().getY(), r.donde().getZ(), 1.2);
            }
            return t >= r.hasta();
        });
        if (s.getScoreboard().getObjective("nz_base") == null) {
            for (String o : new String[]{"nz_base", "nz_bx", "nz_by", "nz_bz"}) cmd(s, "scoreboard objectives add " + o + " dummy");
        }
        for (ServerPlayer j : s.getPlayerList().getPlayers()) {
            if (!j.isAlive() || j.isSpectator()) continue;
            // Binoculares: marcan lo que estás mirando a lo lejos.
            if (j.isUsingItem() && marcado(j.getUseItem(), "nz_binoculares")) {
                var mira = j.getLookAngle();
                for (Mob m : j.level().getEntitiesOfClass(Mob.class, j.getBoundingBox().inflate(64), x -> x instanceof Enemy)) {
                    if (m.position().subtract(j.position()).normalize().dot(mira) > 0.95) {
                        cmd(s, "effect give " + m.getStringUUID() + " minecraft:glowing 4 0 true");
                    }
                }
            }
            // Los del asalto van directo por ti.
            for (Mob m : j.level().getEntitiesOfClass(Mob.class, j.getBoundingBox().inflate(48), x -> x.entityTags().contains("nz_asalto"))) {
                if (m.getTarget() == null && !j.isCreative()) m.setTarget(j);
            }
            if (t % 20 == 0) {
                vigilar(s, j, t);
                visitas(s, j, t);
            }
            convivir(s, j, t);
        }
    }

    // ---------- Ayudas ----------
    private static boolean marcado(ItemStack pila, String clave) {
        CustomData datos = pila.get(DataComponents.CUSTOM_DATA);
        return datos != null && datos.copyTag().contains(clave);
    }

    private static boolean quitar(ServerPlayer j, net.minecraft.world.item.Item cosa, int cuantos) {
        var inventario = j.getInventory();
        for (int i = 0; i < inventario.getContainerSize() && cuantos > 0; i++) {
            ItemStack pila = inventario.getItem(i);
            if (!pila.is(cosa)) continue;
            int n = Math.min(cuantos, pila.getCount());
            pila.shrink(n);
            cuantos -= n;
        }
        return cuantos == 0;
    }

    private static void opcion(ServerPlayer j, int numero, String texto, String color) {
        como(j, "tellraw @s {text:\"  [" + texto + "]\",color:\"" + color + "\",click_event:{action:\"run_command\",command:\"/trigger nz_elegir set " + numero + "\"}}");
    }

    private static int puntos(ServerPlayer j, String objetivo) {
        var tablero = j.level().getServer().getScoreboard();
        Objective o = tablero.getObjective(objetivo);
        if (o == null) return 0;
        var v = tablero.getPlayerScoreInfo(j, o);
        return v == null ? 0 : v.value();
    }

    private static void poner(ServerPlayer j, String objetivo, int valor) {
        var tablero = j.level().getServer().getScoreboard();
        Objective o = tablero.getObjective(objetivo);
        if (o != null) tablero.getOrCreatePlayerScore(j, o).set(valor);
    }

    private static void decir(ServerPlayer j, String texto, String color) {
        como(j, "tellraw @s {text:\"" + texto + "\",color:\"" + color + "\"}");
    }

    private static void como(ServerPlayer j, String orden) {
        cmd(j.level().getServer(), "execute as " + j.getStringUUID() + " at @s run " + orden);
    }

    private static void cmd(MinecraftServer s, String orden) {
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), orden);
    }
}
