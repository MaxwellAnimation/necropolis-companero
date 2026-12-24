package com.necropolis.companero;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.state.BlockState;

/** Romper, talar y poner bloques. */
class Tareas extends Goal {
    private final Superviviente compa;
    private int progreso;
    private int paciencia;

    Tareas(Superviviente compa) {
        this.compa = compa;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return compa.destino != null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        progreso = 0;
        paciencia = 300;
    }

    @Override
    public void tick() {
        BlockPos pos = compa.destino;
        if (pos == null) return;
        compa.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        if (--paciencia <= 0) {
            compa.terminarTarea();
            return;
        }
        double dx = pos.getX() + 0.5 - compa.getX();
        double dz = pos.getZ() + 0.5 - compa.getZ();
        double dy = pos.getY() - compa.getY();
        if (dx * dx + dz * dz > 9.0 || Math.abs(dy) > 6.0) {
            if (paciencia % 10 == 0) compa.getNavigation().moveTo(pos.getX(), pos.getY(), pos.getZ(), 1.1);
            return;
        }
        compa.getNavigation().stop();
        if (compa.colocando) {
            poner(pos);
        } else {
            romper(pos);
        }
    }

    private void poner(BlockPos pos) {
        for (int i = 0; i < compa.mochila.getContainerSize(); i++) {
            ItemStack pila = compa.mochila.getItem(i);
            if (pila.getItem() instanceof BlockItem bloque && compa.level().getBlockState(pos).canBeReplaced()) {
                compa.level().setBlock(pos, bloque.getBlock().defaultBlockState(), 3);
                compa.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
                pila.shrink(1);
                break;
            }
        }
        compa.terminarTarea();
    }

    private void romper(BlockPos pos) {
        BlockState estado = compa.level().getBlockState(pos);
        if (estado.isAir() || estado.getDestroySpeed(compa.level(), pos) < 0) {
            compa.terminarTarea();
            return;
        }
        if (++progreso % 5 == 0) compa.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
        compa.level().destroyBlockProgress(compa.getId(), pos, Math.min(9, progreso / 3));
        if (progreso < 30) return;
        compa.level().destroyBlockProgress(compa.getId(), pos, -1);
        compa.level().destroyBlock(pos, true, compa);
        progreso = 0;
        paciencia = 300;
        BlockPos arriba = pos.above();
        if (estado.is(BlockTags.LOGS) && compa.level().getBlockState(arriba).is(BlockTags.LOGS)) {
            compa.destino = arriba;
        } else {
            compa.terminarTarea();
        }
    }
}
