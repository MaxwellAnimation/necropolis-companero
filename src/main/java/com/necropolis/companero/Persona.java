package com.necropolis.companero;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.scores.ScoreHolder;

/** Personalidad, ánimo, recuerdos, avisos de peligro, chistes y ropa según el clima. */
final class Persona {
    static final String[] TIPOS = {"valiente", "prudente", "gracioso", "serio"};
    static final String[] NOMBRES = {"", "Vale", "Nico", "Sofi"};
    private static final String[][] CHISTES = {
        {"Un zombi quiso morderme el brazo. Le dije que hiciera fila.", "Si duermo, despiértame solo para pelear."},
        {"¿Qué le dijo un zombi a otro? Mejor no te acerques a averiguarlo.", "Me reiré bajito, por si nos escuchan."},
        {"¿Por qué el zombi no fue a la fiesta? ¡No tenía cuerpo para eso!", "¿Qué come un zombi vegetariano? ¡Ceeereales!",
            "Un esqueleto entra a un bar y pide una cerveza... y un trapero.", "¿Cuál es el colmo de un zombi? Quedarse de piedra."},
        {"No tengo chistes. Vigila la puerta.", "Mi mejor chiste es que sigamos vivos."}};

    private Persona() {}

    static void decir(Superviviente c, String texto) {
        if (!(c.level() instanceof ServerLevel mundo)) return;
        c.gesto(Superviviente.HABLAR);
        Component linea = Component.literal("<" + c.apodo() + "> " + texto);
        for (ServerPlayer j : mundo.players()) if (j.distanceToSqr(c) < 48 * 48) j.sendSystemMessage(linea);
    }

    static void recordar(Superviviente c, String hecho) {
        if (c.recuerdos.contains(hecho)) return;
        c.recuerdos.add(hecho);
        while (c.recuerdos.size() > 12) c.recuerdos.remove(0);
    }

    static void animo(Superviviente c, int cambio) {
        c.animo = Math.max(0, Math.min(100, c.animo + cambio));
    }

    /** Nombre con la barra de ánimo encima de la cabeza. */
    private static void barra(Superviviente c) {
        int llenos = (c.animo + 10) / 20;
        String color = llenos >= 4 ? "\u00a7a" : llenos >= 2 ? "\u00a7e" : "\u00a7c";
        c.setCustomName(Component.literal(c.apodo() + " " + color + "\u25ae".repeat(llenos) + "\u00a78" + "\u25ae".repeat(5 - llenos)));
        c.setCustomNameVisible(true);
    }

    /** Una vez por segundo. */
    static void vivir(Superviviente c, ServerLevel mundo) {
        int t = c.tickCount;
        ServerPlayer j = c.buscarDueno() instanceof ServerPlayer s ? s : null;
        boolean noche = mundo.isDarkOutside();
        if (t % 600 == 0) animo(c, noche ? -4 : 3);
        barra(c);
        if (t % 40 == 0) ropa(c, mundo);
        if (j == null || c.distanceToSqr(j) > 32 * 32) return;
        if (j.getHealth() < 6) recordar(c, "cuando casi te mueres");
        if (!j.isAlive()) recordar(c, "cuando caíste y volviste");
        if (t % 60 == 0 && t >= c.proximoAviso) peligro(c, mundo, j);
        if (noche && t >= c.proximoChiste && c.enemigos(12.0).isEmpty()) {
            c.proximoChiste = t + (c.personalidad == 2 ? 1600 : c.personalidad == 3 ? 7200 : 3600);
            String[] lista = CHISTES[c.personalidad];
            decir(c, lista[c.getRandom().nextInt(lista.length)]);
            animo(c, 3);
        }
        if (t >= c.proximoRecuerdo && !c.recuerdos.isEmpty() && c.enemigos(12.0).isEmpty()) {
            if (c.proximoRecuerdo > 0) decir(c, "¿Te acuerdas de " + c.recuerdos.get(c.getRandom().nextInt(c.recuerdos.size())).replaceFirst("^cuando ", "cuando ") + "?");
            c.proximoRecuerdo = t + 6000 + c.getRandom().nextInt(4000);
        }
    }

    private static void peligro(Superviviente c, ServerLevel mundo, ServerPlayer j) {
        String aviso = null;
        var atras = j.getLookAngle().multiply(1, 0, 1).normalize();
        for (var m : mundo.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, j.getBoundingBox().inflate(16, 6, 16))) {
            var hacia = m.position().subtract(j.position()).multiply(1, 0, 1);
            if (m.getCustomName() != null && (m.entityTags().contains("nz_alcalde") || m.entityTags().contains("nz_director"))) {
                aviso = "¡Cuidado! Ahí está " + m.getCustomName().getString() + ".";
                recordar(c, "cuando vimos a " + m.getCustomName().getString());
                break;
            }
            if (m instanceof net.minecraft.world.entity.monster.Creeper && hacia.lengthSqr() < 64) aviso = "¡Un creeper! ¡Aléjate!";
            else if (hacia.lengthSqr() < 100 && hacia.normalize().dot(atras) < -0.5) aviso = "¡Detrás de ti!";
        }
        if (aviso == null && c.enemigos(16.0).size() >= 6) aviso = "Son demasiados. Vámonos.";
        var pies = j.blockPosition();
        if (aviso == null) for (var p : net.minecraft.core.BlockPos.betweenClosed(pies.offset(-3, -2, -3), pies.offset(3, 0, 3))) {
            if (mundo.getFluidState(p).is(net.minecraft.tags.FluidTags.LAVA)) {
                aviso = "Ojo, hay lava cerca.";
                break;
            }
        }
        if (aviso == null) return;
        c.proximoAviso = c.tickCount + 300;
        decir(c, aviso);
        c.getLookControl().setLookAt(j, 40.0f, 40.0f);
    }

    /** Abrigo cuando hace frío y capucha cuando llueve; solo quita lo que él mismo se puso. */
    private static void ropa(Superviviente c, ServerLevel mundo) {
        var objetivo = mundo.getServer().getScoreboard().getObjective("nz_var");
        int estacion = 0;
        if (objetivo != null) {
            var v = mundo.getServer().getScoreboard().getPlayerScoreInfo(ScoreHolder.forNameOnly("#estacion"), objetivo);
            if (v != null) estacion = v.value() / 6000 % 4;
        }
        boolean frio = estacion == 3, lluvia = mundo.isRaining();
        vestir(c, EquipmentSlot.CHEST, Items.LEATHER_CHESTPLATE, frio);
        vestir(c, EquipmentSlot.FEET, Items.LEATHER_BOOTS, frio || lluvia);
        vestir(c, EquipmentSlot.HEAD, Items.LEATHER_HELMET, frio || lluvia);
    }

    private static void vestir(Superviviente c, EquipmentSlot hueco, net.minecraft.world.item.Item prenda, boolean si) {
        ItemStack puesto = c.getItemBySlot(hueco);
        if (si && puesto.isEmpty()) {
            ItemStack nueva = new ItemStack(prenda);
            CompoundTag marca = new CompoundTag();
            marca.putBoolean("nz_ropa", true);
            nueva.set(DataComponents.CUSTOM_DATA, CustomData.of(marca));
            c.setItemSlot(hueco, nueva);
            c.setDropChance(hueco, 0f);
        } else if (!si && esRopa(puesto)) {
            c.setItemSlot(hueco, ItemStack.EMPTY);
        }
        for (int i = 0; i < c.mochila.getContainerSize(); i++) {
            if (esRopa(c.mochila.getItem(i))) c.mochila.removeItemNoUpdate(i);
        }
    }

    static boolean esRopa(ItemStack pila) {
        CustomData datos = pila.get(DataComponents.CUSTOM_DATA);
        return datos != null && datos.copyTag().contains("nz_ropa");
    }

    static void preguntar(ServerPlayer j) {
        j.sendSystemMessage(Component.literal("Elige la personalidad de tu compañero:"));
        for (int i = 0; i < TIPOS.length; i++) {
            int numero = i + 1;
            j.sendSystemMessage(Component.literal("  [" + TIPOS[i] + "]").withStyle(s -> s.withColor(net.minecraft.ChatFormatting.AQUA)
                    .withClickEvent(new net.minecraft.network.chat.ClickEvent.RunCommand("/companero personalidad " + numero))));
        }
    }
}
