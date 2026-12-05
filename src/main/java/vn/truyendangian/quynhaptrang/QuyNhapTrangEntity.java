package vn.truyendangian.quynhaptrang;

import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Ghost with villager model and villager data. Four health, silent, passive,
 * normally slow and stationary, flees fires, has a 30-block Hunger I aura.
 * Killing it normally kills this host and transfers to at most ONE villager.
 * A Soul-Severing Talisman deletes it without a transfer.
 */
public class QuyNhapTrangEntity extends Villager {
    public static final int MAX_ROT_STAGE = 3;
    public static final int ROT_INTERVAL_TICKS = 6000;
    private static final double POSSESSION_RADIUS = 16.0;
    private static final double HUNGER_RADIUS = 30.0;
    private static final int FIRE_SCAN_RADIUS = 7;
    private static final EntityDataAccessor<Integer> ROT_STAGE =
            SynchedEntityData.defineId(QuyNhapTrangEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> BANISH_PROGRESS =
            SynchedEntityData.defineId(QuyNhapTrangEntity.class, EntityDataSerializers.INT);
    private int rotAgeTicks;
    private int wanderEndTick;

    public QuyNhapTrangEntity(EntityType<? extends Villager> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setSilent(true); // No ambient, hurt, death, or zombie sound effects.
    }

    // Monsters cannot hurt the ghost, even through stray arrows/projectiles.
    // Monster goal targeting is prevented independently by the Mob mixin.
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof Mob attacker
                && attacker.getType().getCategory() == MobCategory.MONSTER) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void registerGoals() {
        // No attacks, pursuits, sleep goals or ordinary villager wandering.
        // Rare wandering and fire escape are handled in tick().
    }

    @Override
    protected void customServerAiStep(ServerLevel server) {
        // Suppress villager's schedule/brain (including sleeping and working).
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ROT_STAGE, 0);
        builder.define(BANISH_PROGRESS, 0);
    }

    public int getRotStage() { return entityData.get(ROT_STAGE); }
    public int getBanishProgress() { return entityData.get(BANISH_PROGRESS); }
    public boolean isBanishing() { return getBanishProgress() > 0; }

    private void updateRotStage() {
        entityData.set(ROT_STAGE, Math.min(MAX_ROT_STAGE, rotAgeTicks / ROT_INTERVAL_TICKS));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("RotAgeTicks", rotAgeTicks);
        output.putInt("BanishProgress", getBanishProgress());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        rotAgeTicks = Math.max(0, input.getInt("RotAgeTicks").orElse(0));
        int progress = Math.max(0, input.getInt("BanishProgress").orElse(0));
        entityData.set(BANISH_PROGRESS, progress);
        if (progress > 0) { setInvulnerable(true); setNoAi(true); }
        updateRotStage();
        setSilent(true);
        setPersistenceRequired();
        if (progress >= 55) setInvisible(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        if (isBanishing()) {
            int progress = getBanishProgress() + 1;
            entityData.set(BANISH_PROGRESS, progress);
            getNavigation().stop();
            server.sendParticles(ParticleTypes.ASH, getX(), getY() + .65, getZ(),
                    3 + progress / 8, .35, .55, .35, .02);
            if (progress % 7 == 0) {
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1, getZ(),
                        4, .25, .45, .25, .03);
            }
            // Do not scale the model: ash progressively obscures it, then it fades out.
            if (progress >= 42) {
                server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0, getZ(),
                        14, .42, .78, .42, .035);
            }
            if (progress >= 55) setInvisible(true);
            if (progress >= 60) discard();
            return;
        }

        if (rotAgeTicks < MAX_ROT_STAGE * ROT_INTERVAL_TICKS) {
            ++rotAgeTicks;
            if (rotAgeTicks % ROT_INTERVAL_TICKS == 0) updateRotStage();
        }
        if (tickCount % 30 == 0) {
            server.sendParticles(getRotStage() >= 2 ? ParticleTypes.ASH : ParticleTypes.SMOKE,
                    getX(), getY() + 1.1, getZ(), 2 + getRotStage(),
                    0.25, 0.6, 0.25, 0.01);
        }

        // Hunger I (amplifier 0) for living creatures around the ghost.
        if (tickCount % 20 == 0) {
            List<LivingEntity> surrounding = server.getEntitiesOfClass(
                    LivingEntity.class, getBoundingBox().inflate(HUNGER_RADIUS),
                    mob -> mob != this && mob.isAlive() && !(mob instanceof VillagerCorpseEntity)
                            && distanceToSqr(mob) <= HUNGER_RADIUS * HUNGER_RADIUS);
            for (LivingEntity mob : surrounding) {
                mob.addEffect(new MobEffectInstance(MobEffects.HUNGER, 55, 0, true, true));
            }
        }

        // The only time it moves quickly is to escape nearby fire.
        if (tickCount % 10 == 0 && fleeFromFire(server)) {
            wanderEndTick = tickCount + 25;
            return;
        }

        if (tickCount >= wanderEndTick && tickCount % 480 == 0) {
            getNavigation().stop();
            if (random.nextInt(3) == 0 && findClosestFire(server) == null) {
                getNavigation().moveTo(
                        getX() + random.nextInt(9) - 4, getY(),
                        getZ() + random.nextInt(9) - 4, 0.45);
                wanderEndTick = tickCount + 85;
            } else {
                wanderEndTick = tickCount + 50;
            }
        } else if (tickCount == wanderEndTick) {
            getNavigation().stop();
        }
    }

    private BlockPos findClosestFire(ServerLevel level) {
        BlockPos origin = blockPosition();
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -FIRE_SCAN_RADIUS; dx <= FIRE_SCAN_RADIUS; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -FIRE_SCAN_RADIUS; dz <= FIRE_SCAN_RADIUS; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (!(state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)
                            || state.is(Blocks.LAVA) || state.is(Blocks.CAMPFIRE)
                            || state.is(Blocks.SOUL_CAMPFIRE) || state.is(Blocks.MAGMA_BLOCK))) continue;
                    double distance = distanceToSqr(cursor.getX() + .5, cursor.getY() + .5,
                            cursor.getZ() + .5);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = cursor.immutable();
                    }
                }
            }
        }
        return nearest;
    }

    private boolean fleeFromFire(ServerLevel level) {
        BlockPos fire = findClosestFire(level);
        if (fire == null && !isOnFire()) return false;

        Vec3 away = fire == null
                ? new Vec3(random.nextDouble() - .5, 0, random.nextDouble() - .5)
                : position().subtract(Vec3.atCenterOf(fire));
        away = new Vec3(away.x, 0, away.z);
        if (away.lengthSqr() < 0.01) away = new Vec3(1, 0, 0);
        away = away.normalize().scale(11);
        getNavigation().moveTo(getX() + away.x, getY(), getZ() + away.z, 3.25);
        return true;
    }

    @Override
    public void die(DamageSource source) {
        if (level() instanceof ServerLevel server) {
            if (source.getEntity() instanceof ServerPlayer attacker
                    && !hasSoulTalisman(attacker)) {
                // Bad reputation is villager gossip (higher prices) and golem anger.
                BadReputationSystem.punish(server, attacker);
            }

            // Exactly one nearest *ordinary* living villager, never a corpse or ghost.
            Villager victim = server.getEntitiesOfClass(Villager.class,
                    getBoundingBox().inflate(POSSESSION_RADIUS),
                    villager -> villager.isAlive()
                            && !(villager instanceof QuyNhapTrangEntity)
                            && !(villager instanceof VillagerCorpseEntity)
                            && distanceToSqr(villager) <= POSSESSION_RADIUS * POSSESSION_RADIUS)
                    .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (victim != null) {
                QuyNhapTrangEntity next = ModEntities.QUY_NHAP_TRANG.spawn(
                        server, victim.blockPosition(), EntitySpawnReason.EVENT);
                if (next != null) {
                    next.setPos(victim.getX(), victim.getY(), victim.getZ());
                    next.setYRot(victim.getYRot());
                    next.setVillagerData(victim.getVillagerData());
                    next.setHealth(next.getMaxHealth());
                    next.setPersistenceRequired();
                    victim.discard(); // Exactly one victim; no recursive death event.
                    server.sendParticles(ParticleTypes.SOUL,
                            next.getX(), next.getY() + 1, next.getZ(), 24,
                            .35, .7, .35, .04);
                }
            }
        }
        // The old host ALWAYS dies from ordinary weapons, even without villagers.
        super.die(source);
    }

    private static boolean hasSoulTalisman(ServerPlayer player) {
        if (player.getMainHandItem().is(ModItems.BUA_TACH_HON)
                || player.getOffhandItem().is(ModItems.BUA_TACH_HON)) return true;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.BUA_TACH_HON)) return true;
        }
        return false;
    }

    /** Starts a gradual soul-severing effect. No villager possession occurs. */
    public void banish(ServerLevel server) {
        if (isBanishing()) return;
        setInvisible(false);
        entityData.set(BANISH_PROGRESS, 1);
        setInvulnerable(true);
        setNoAi(true);
        getNavigation().stop();
        server.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1, getZ(),
                14, .3, .65, .3, .04);
    }
}
