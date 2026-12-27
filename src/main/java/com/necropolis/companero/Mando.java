package com.necropolis.companero;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** El cuerpo del compañero en manos de la IA: qué percibe y cómo cumple lo que ella decide. */
final class Mando {
    private Mando() {}

    static final String ACCIONES = "Controlas por completo tu cuerpo. En cada turno responde primero con una o varias etiquetas y, "
            + "solo si de verdad quieres hablar, una frase corta después. Etiquetas: "
            + "[SEGUIR] ir con el jugador; [QUEDARSE] no moverte; [EXPLORAR] recorrer y saquear cofres; [IR x y z] caminar a un punto; "
            + "[ATACAR] pelear con el enemigo más cercano; [HUIR] alejarte; [TALAR] cortar un árbol; [ROMPER x y z] romper un bloque cercano; "
            + "[PONER x y z] poner un bloque de tu mochila; [DAR] entregar tu mochila; [COMER]; [SALTAR]; [CORRER]; [CAMINAR]; "
            + "[AGACHARSE]; [LEVANTARSE]; [SALUDAR]; [CELEBRAR].";

    private static final Pattern ETIQUETA = Pattern.compile("\\[\\s*([A-ZÁÉÍÓÚ]+)((?:\\s+-?\\d+){0,3})\\s*\\]");

    /** Cumple las etiquetas y devuelve lo que quede para decir en voz alta. */
    static String cumplir(Superviviente compa, ServerPlayer jugador, String respuesta) {
        Matcher m = ETIQUETA.matcher(respuesta);
        while (m.find()) {
            String[] n = m.group(2).trim().split("\\s+");
            BlockPos punto = n.length == 3 ? new BlockPos(Integer.parseInt(n[0]), Integer.parseInt(n[1]), Integer.parseInt(n[2])) : null;
            switch (m.group(1)) {
                case "SEGUIR" -> compa.ordenar(Superviviente.Modo.SEGUIR);
                case "QUEDARSE" -> compa.ordenar(Superviviente.Modo.QUEDARSE);
                case "EXPLORAR" -> compa.ordenar(Superviviente.Modo.EXPLORAR);
                case "HUIR" -> compa.ordenar(Superviviente.Modo.HUIR);
                case "ATACAR" -> compa.atacarCercano();
                case "IR" -> { if (punto != null) compa.irA(punto); }
                case "TALAR" -> { compa.ordenar(Superviviente.Modo.EXPLORAR); compa.talar(); }
                case "ROMPER" -> {
                    BlockPos b = punto != null ? punto : mirado(jugador, false);
                    // Nunca rompe cofres ni nada que guarde cosas.
                    if (b != null && b.closerThan(compa.blockPosition(), 12) && compa.level().getBlockEntity(b) == null) compa.ordenarRomper(b);
                }
                case "PONER" -> {
                    BlockPos b = punto != null ? punto : mirado(jugador, true);
                    if (b != null && b.closerThan(compa.blockPosition(), 12)) compa.ordenarPoner(b);
                }
                case "DAR" -> compa.entregar();
                case "COMER" -> compa.comer();
                case "SALTAR" -> compa.getJumpControl().jump();
                case "CORRER" -> compa.correr(true);
                case "CAMINAR" -> compa.correr(false);
                case "AGACHARSE" -> compa.agacharse(true);
                case "LEVANTARSE" -> compa.agacharse(false);
                case "SALUDAR" -> compa.gesto(Superviviente.SALUDAR);
                case "CELEBRAR" -> compa.gesto(Superviviente.CELEBRAR);
                default -> { }
            }
        }
        return respuesta.replaceAll("\\[[^\\]]*\\]", "").trim();
    }

    private static BlockPos mirado(ServerPlayer jugador, boolean encima) {
        HitResult mira = jugador.pick(6.0, 1.0f, false);
        if (!(mira instanceof BlockHitResult b) || mira.getType() != HitResult.Type.BLOCK) return null;
        return encima ? b.getBlockPos().relative(b.getDirection()) : b.getBlockPos();
    }

    /** Lo que ve y siente, en texto. */
    static String percibir(Superviviente compa, ServerPlayer jugador) {
        StringBuilder s = new StringBuilder("Tú estás en ").append(compa.blockPosition().toShortString())
                .append(", vida ").append((int) compa.getHealth()).append("/20, modo ").append(compa.modo())
                .append(", ").append(compa.level().isDarkOutside() ? "de noche" : "de día")
                .append(". Jugador ").append(jugador.getName().getString()).append(" en ").append(jugador.blockPosition().toShortString())
                .append(" a ").append((int) compa.distanceTo(jugador)).append(" bloques, vida ").append((int) jugador.getHealth()).append("/20");
        BlockPos mira = mirado(jugador, false);
        if (mira != null) s.append(", mira ").append(compa.level().getBlockState(mira).getBlock().getName().getString()).append(" en ").append(mira.toShortString());
        s.append(". Enemigos: ");
        var enemigos = compa.enemigos(16.0);
        enemigos.sort(java.util.Comparator.comparingDouble(compa::distanceToSqr));
        int n = 0;
        for (Monster e : enemigos) {
            if (n++ == 5) break;
            s.append(e.getName().getString()).append(" a ").append((int) compa.distanceTo(e)).append("; ");
        }
        if (n == 0) s.append("ninguno");
        BlockPos yo = compa.blockPosition(), tronco = null;
        int cofres = 0;
        s.append(". Cofres: ");
        for (BlockPos p : BlockPos.betweenClosed(yo.offset(-10, -3, -10), yo.offset(10, 4, 10))) {
            if (cofres < 4 && compa.level().getBlockEntity(p) instanceof RandomizableContainerBlockEntity) {
                s.append(p.toShortString()).append("; ");
                cofres++;
            }
            if (tronco == null && compa.level().getBlockState(p).is(BlockTags.LOGS)) tronco = p.immutable();
        }
        if (cofres == 0) s.append("ninguno");
        if (tronco != null) s.append(". Árbol en ").append(tronco.toShortString());
        s.append(". En el suelo: ");
        var cosas = compa.level().getEntitiesOfClass(ItemEntity.class, compa.getBoundingBox().inflate(8.0));
        for (int i = 0; i < Math.min(4, cosas.size()); i++) s.append(cosas.get(i).getItem().getHoverName().getString()).append("; ");
        if (cosas.isEmpty()) s.append("nada");
        s.append(". En la mano: ").append(compa.getMainHandItem().isEmpty() ? "nada" : compa.getMainHandItem().getHoverName().getString())
                .append(". Mochila: ").append(compa.inventario()).append('.');
        return s.toString();
    }
}
