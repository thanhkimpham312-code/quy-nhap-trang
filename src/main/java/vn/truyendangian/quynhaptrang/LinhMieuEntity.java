package vn.truyendangian.quynhaptrang;

import java.util.Comparator;
import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Linh Mieu: black supernatural cat, drawn to villager corpses.
 * It must leap across a corpse before turning it into Quy Nhap Trang.
 */
public final class LinhMieuEntity extends Cat {
    private static final double CORPSE_SIGHT_RADIUS = 64.0;
    private static final EntityDataAccessor<Integer> RELEASE_PROGRESS =
            SynchedEntityData.defineId(LinhMieuEntity.class, EntityDataSerializers.INT);
    private VillagerCorpseEntity leapTarget;
    private Vec3 leapStart;
    private Vec3 leapDirection;
    private int leapTicks = -1;

    public LinhMieuEntity(EntityType<? extends Cat> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setInvulnerable(true); // The spirit cat can only be banished with Bua Tran Yeu.
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RELEASE_PROGRESS, 0);
    }

    public int getReleaseProgress() { return entityData.get(RELEASE_PROGRESS); }
    public boolean isReleasing() { return getReleaseProgress() > 0; }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("ReleaseProgress", getReleaseProgress());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        int progress = Math.max(0, input.getInt("ReleaseProgress").orElse(0));
        entityData.set(RELEASE_PROGRESS, progress);
        if (progress > 0) setNoGravity(true);
        setInvulnerable(true);
    }

    /** Bua Tran Yeu releases the spirit to the sky, rather than killing the cat. */
    public void releaseSoul(ServerLevel server) {
        if (isReleasing()) return;
        entityData.set(RELEASE_PROGRESS, 1);
        setNoGravity(true);
        setInvulnerable(true);
        getNavigation().stop();
        endLeap();
        server.sendParticles(ParticleTypes.SOUL, getX(), getY() + .5, getZ(),
                25, .4, .5, .4, .03);
    }

    // Vanilla cat sleeping/owner/wandering goals must never interrupt the ritual.
    @Override
    protected void registerGoals() {
        // Navigation is driven directly by tick() instead.
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;

        if (isReleasing()) {
            int progress = getReleaseProgress() + 1;
            entityData.set(RELEASE_PROGRESS, progress);
            getNavigation().stop();
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
            setPos(getX(), getY() + 0.035, getZ());
            server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + .35, getZ(),
                    5, .25, .3, .25, .015);
            server.sendParticles(ParticleTypes.SOUL, getX(), getY() + .45, getZ(),
                    3, .2, .3, .2, .05);
            if (progress >= 55) discard();
            return;
        }

        // Dark and purple spiritual haze: appears continuously around this cat.
        if (tickCount % 4 == 0) {
            server.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.35, getZ(),
                    3, 0.32, 0.23, 0.32, 0.012);
            server.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 0.32, getZ(),
                    5, 0.35, 0.26, 0.35, 0.04);
        }

        if (leapTicks >= 0) {
            leapTicks++;
            if (leapTarget == null || leapTarget.isRemoved()) {
                endLeap();
                return;
            }
            // Require the body to have actually crossed the corpse, not mere proximity.
            if (leapTicks >= 5) {
                double travelled = position().subtract(leapStart).dot(leapDirection);
                double crossing = leapTarget.position().subtract(leapStart).dot(leapDirection);
                if (travelled > crossing + 0.15 && distanceToSqr(leapTarget) < 25.0) {
                    transformCorpse(server, leapTarget);
                    endLeap();
                    return;
                }
            }
            if (leapTicks >= 24) endLeap(); // Retry pathfinding if physically blocked.
            return;
        }

        if (tickCount % 10 != 0) return;
        List<VillagerCorpseEntity> corpses = server.getEntitiesOfClass(
                VillagerCorpseEntity.class, getBoundingBox().inflate(CORPSE_SIGHT_RADIUS),
                corpse -> corpse.isAlive() && !corpse.isRemoved());
        VillagerCorpseEntity target = corpses.stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (target == null) {
            getNavigation().stop();
            return;
        }

        if (distanceToSqr(target) > 5.0) {
            getNavigation().moveTo(target, 1.55);
        } else if (onGround()) {
            beginLeap(target);
        }
    }

    private void beginLeap(VillagerCorpseEntity corpse) {
        leapTarget = corpse;
        leapStart = position();
        Vec3 direction = corpse.position().subtract(leapStart);
        direction = new Vec3(direction.x, 0, direction.z);
        if (direction.lengthSqr() < 0.01) {
            direction = new Vec3(Math.cos(getYRot() * Math.PI / 180.0),
                    0, Math.sin(getYRot() * Math.PI / 180.0));
        }
        leapDirection = direction.normalize();
        leapTicks = 0;
        getNavigation().stop();
        setDeltaMovement(leapDirection.x * 0.77, 0.62, leapDirection.z * 0.77);
        needsSync = true;
    }

    private void transformCorpse(ServerLevel server, VillagerCorpseEntity corpse) {
        if (corpse.isRemoved()) return;
        Vec3 at = corpse.position();
        QuyNhapTrangEntity monster = ModEntities.QUY_NHAP_TRANG.spawn(
                server, corpse.blockPosition(), EntitySpawnReason.EVENT);
        if (monster != null) {
            monster.setPos(at.x, at.y, at.z);
            monster.setYRot(corpse.getYRot());
            monster.setVillagerData(corpse.getVillagerData());
            monster.setHealth(monster.getMaxHealth());
            monster.setPersistenceRequired();
            corpse.discard();
            server.sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.9, at.z,
                    45, 0.55, 0.65, 0.55, 0.06);
            server.sendParticles(ParticleTypes.SMOKE, at.x, at.y + 0.7, at.z,
                    20, 0.55, 0.65, 0.55, 0.04);
        }
    }

    private void endLeap() {
        leapTicks = -1;
        leapTarget = null;
        leapStart = null;
        leapDirection = null;
    }
}
