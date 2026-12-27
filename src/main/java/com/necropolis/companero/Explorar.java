package com.necropolis.companero;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.phys.Vec3;

/** Sus propios movimientos: revisa cofres cercanos y da vueltas sin alejarse del jugador. */
class Explorar extends Goal {
    private final Superviviente compa;
    private final Set<BlockPos> revisados = new HashSet<>();
    private BlockPos cofre;
    private int paciencia, descanso = 60, mirando;

    Explorar(Superviviente compa) {
        this.compa = compa;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (compa.estaQuieto() || compa.dirigido() && compa.modo() != Superviviente.Modo.EXPLORAR || compa.getTarget() != null || --descanso > 0) return false;
        descanso = 40 + compa.getRandom().nextInt(60);
        cofre = buscarCofre();
        if (cofre != null) return true;
        Vec3 meta = DefaultRandomPos.getPos(compa, 8, 4);
        return meta != null && compa.getNavigation().moveTo(meta.x, meta.y, meta.z, 0.8);
    }

    private BlockPos buscarCofre() {
        BlockPos yo = compa.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(yo.offset(-9, -3, -9), yo.offset(9, 3, 9))) {
            if (!revisados.contains(pos) && compa.level().getBlockEntity(pos) instanceof RandomizableContainerBlockEntity) return pos.immutable();
        }
        return null;
    }

    @Override
    public void start() {
        paciencia = 160;
    }

    @Override
    public boolean canContinueToUse() {
        return --paciencia > 0 && compa.getTarget() == null && (cofre != null || !compa.getNavigation().isDone());
    }

    @Override
    public void tick() {
        if (cofre == null) return;
        compa.getLookControl().setLookAt(cofre.getX() + 0.5, cofre.getY() + 0.5, cofre.getZ() + 0.5);
        if (cofre.distSqr(compa.blockPosition()) <= 6.0) {
            compa.setShiftKeyDown(true);
            if (paciencia % 10 == 0) compa.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
            if (++mirando < 20) return;
            mirando = 0;
            compa.setShiftKeyDown(false);
            revisados.add(cofre);
            if (compa.saquear(cofre)) compa.cerebro.suceso("Acabas de sacar cosas de un cofre: " + compa.inventario());
            cofre = null;
        } else if (paciencia % 20 == 0) {
            compa.getNavigation().moveTo(cofre.getX(), cofre.getY(), cofre.getZ(), 1.0);
        }
    }

    @Override
    public void stop() {
        compa.setShiftKeyDown(false);
        if (cofre != null) revisados.add(cofre);
        cofre = null;
    }
}
