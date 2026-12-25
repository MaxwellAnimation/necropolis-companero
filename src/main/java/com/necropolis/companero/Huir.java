package com.necropolis.companero;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;

/** Cuando va perdiendo, se aleja de los enemigos en vez de seguir pegando. */
class Huir extends Goal {
    private final Superviviente compa;
    private int reloj;

    Huir(Superviviente compa) {
        this.compa = compa;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return compa.enPeligro() && !compa.enemigos(12.0).isEmpty();
    }

    @Override
    public void tick() {
        compa.setSprinting(true);
        if (--reloj > 0 && !compa.getNavigation().isDone()) return;
        reloj = 15;
        var enemigos = compa.enemigos(12.0);
        if (enemigos.isEmpty()) return;
        Monster peor = enemigos.get(0);
        for (Monster m : enemigos) if (m.distanceToSqr(compa) < peor.distanceToSqr(compa)) peor = m;
        Vec3 lejos = DefaultRandomPos.getPosAway(compa, 14, 6, peor.position());
        if (lejos != null) compa.getNavigation().moveTo(lejos.x, lejos.y, lejos.z, 1.4);
    }

    @Override
    public void stop() {
        compa.setSprinting(false);
    }
}
