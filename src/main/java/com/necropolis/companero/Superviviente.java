package com.necropolis.companero;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Superviviente extends PathfinderMob {
    private UUID dueno;

    public Superviviente(EntityType<? extends Superviviente> tipo, Level mundo) {
        super(tipo, mundo);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    public void setOwnerId(UUID id) {
        dueno = id;
    }

    private Player buscarDueno() {
        Player cercano = level().getNearestPlayer(this, 64.0);
        if (dueno == null) return cercano;
        Player jugador = level().getPlayerByUUID(dueno);
        return jugador != null ? jugador : cercano;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Seguir());
        goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0f));
    }

    private class Seguir extends Goal {
        private Player objetivo;
        private int espera;

        Seguir() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            objetivo = buscarDueno();
            return objetivo != null && distanceToSqr(objetivo) > 12.0;
        }

        @Override
        public boolean canContinueToUse() {
            return objetivo != null && objetivo.isAlive() && distanceToSqr(objetivo) > 6.0;
        }

        @Override
        public void stop() {
            getNavigation().stop();
            setSprinting(false);
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(objetivo, 30.0f, 30.0f);
            if (--espera > 0) return;
            espera = adjustedTickDelay(10);
            boolean lejos = distanceToSqr(objetivo) > 64.0;
            setSprinting(lejos);
            getNavigation().moveTo(objetivo, lejos ? 1.35 : 1.0);
        }
    }
}
