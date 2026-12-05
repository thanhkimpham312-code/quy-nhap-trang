package vn.truyendangian.quynhaptrang;

import java.util.Comparator;
import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A persistent villager corpse. Nearby survivors walk over to hold a burial.
 * A spirit cat can interrupt it by jumping over the body first.
 */
public final class VillagerCorpseEntity extends Villager {
    private static final double FUNERAL_SEARCH_RADIUS = 24.0;
    private static final double PRAYER_DISTANCE_SQUARED = 3.2 * 3.2;
    private static final int BURIAL_REQUIRED_TICKS = 120; // 6 seconds beside the corpse.
    private int burialProgress;

    public VillagerCorpseEntity(EntityType<? extends Villager> type, Level level) {
        super(type, level);
        setNoAi(true);
        setInvulnerable(true);
        setSilent(true);
        setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        // A body has no AI. It must remain on the ground for mourning or possession.
    }

    @Override
    public boolean isPushable() { return false; }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("BurialProgress", burialProgress);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        burialProgress = Math.max(0, input.getInt("BurialProgress").orElse(0));
        setNoAi(true);
        setInvulnerable(true);
        setSilent(true);
        setPersistenceRequired();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || isRemoved() || tickCount % 5 != 0)
            return;

        // Only real, living villagers can bury the body; possessed villagers and
        // other corpses must not perform this ceremony.
        List<Villager> survivors = server.getEntitiesOfClass(Villager.class,
                getBoundingBox().inflate(FUNERAL_SEARCH_RADIUS),
                villager -> villager.isAlive()
                        && villager != this
                        && !(villager instanceof VillagerCorpseEntity)
                        && !(villager instanceof QuyNhapTrangEntity));
        if (survivors.isEmpty()) {
            burialProgress = Math.max(0, burialProgress - 5);
            return;
        }

        // Up to four mourners gather around the body. The nearest available
        // survivor reaching the corpse is enough to start the burial timer.
        int praying = 0;
        for (Villager helper : survivors.stream()
                .sorted(Comparator.comparingDouble(this::distanceToSqr))
                .limit(4).toList()) {
            double dist = helper.distanceToSqr(this);
            if (dist > PRAYER_DISTANCE_SQUARED) {
                // Reassert this destination against vanilla work/sleep walking.
                helper.getNavigation().moveTo(getX(), getY(), getZ(), 1.30);
            } else {
                helper.getNavigation().stop();
                praying++;
            }
        }
        if (praying == 0) {
            burialProgress = Math.max(0, burialProgress - 1);
            if (tickCount % 20 == 0) {
                server.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(),
                        getY() + 0.5, getZ(), 2, 0.35, 0.15, 0.35, 0.01);
            }
            return;
        }
        burialProgress += 5;
        if (tickCount % 20 == 0) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    getX(), getY() + 0.65, getZ(), 5, 0.45, 0.25, 0.45, 0.01);
        }

        // The corpse disappears only if survivors finish before Linh Mieu's leap.
        if (burialProgress >= BURIAL_REQUIRED_TICKS) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    getX(), getY() + 0.4, getZ(), 25, 0.5, 0.35, 0.5, 0.035);
            discard();
        }
    }
}
