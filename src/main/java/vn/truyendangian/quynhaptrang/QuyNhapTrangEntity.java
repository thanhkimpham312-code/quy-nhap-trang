package vn.truyendangian.quynhaptrang;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * Quỷ Nhập Tràng: 4 HP, hoàn toàn không gây sát thương.
 * Giết thông thường làm linh hồn lan sang dân làng gần đó; không có vật chủ thì hồi sinh.
 * Chỉ Bùa Tách Hồn mới xóa thực thể vĩnh viễn mà không lan truyền.
 */
public class QuyNhapTrangEntity extends Zombie {
    public static final int MAX_ROT_STAGE = 3;
    public static final int ROT_INTERVAL_TICKS = 6000; // 5 phút mỗi giai đoạn
    private static final double POSSESSION_RADIUS = 16.0;
    private static final int FIRE_SCAN_RADIUS = 7;
    private static final EntityDataAccessor<Integer> ROT_STAGE =
            SynchedEntityData.defineId(QuyNhapTrangEntity.class, EntityDataSerializers.INT);

    private int rotAgeTicks;

    public QuyNhapTrangEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ROT_STAGE, 0);
    }

    public int getRotStage() {
        return entityData.get(ROT_STAGE);
    }

    private void updateRotStage() {
        int stage = Math.min(MAX_ROT_STAGE, rotAgeTicks / ROT_INTERVAL_TICKS);
        if (getRotStage() != stage) {
            entityData.set(ROT_STAGE, stage);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("RotAgeTicks", rotAgeTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        rotAgeTicks = Math.max(0, input.getInt("RotAgeTicks").orElse(0));
        updateRotStage();
    }

    // Không biến thành drowned và không bị mặt trời thiêu cháy.
    // Zombie không có AI đi ngủ: quỷ hoạt động suốt ngày đêm.
    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    // Không có đòn đánh, ngay cả khi AI của zombie đang đuổi mục tiêu.
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level) || !isAlive()) return;

        // Thời gian thối rữa không bao giờ làm quỷ tự chết, và được lưu trong thế giới.
        if (rotAgeTicks < MAX_ROT_STAGE * ROT_INTERVAL_TICKS) {
            rotAgeTicks++;
            if (rotAgeTicks % ROT_INTERVAL_TICKS == 0) updateRotStage();
        }

        if (tickCount % 22 == 0) {
            level.sendParticles(getRotStage() >= 2 ? ParticleTypes.ASH : ParticleTypes.SMOKE,
                    getX(), getY() + 0.9, getZ(), 3 + getRotStage(), 0.24, 0.6, 0.24, 0.015);
        }

        // Ưu tiên bỏ chạy khỏi lửa/lava hơn việc đuổi người chơi.
        if (tickCount % 5 == 0 && fleeFromFire(level)) {
            return;
        }

        // Giữ cú lao vồ cũ để tạo hiệu ứng hù dọa, nhưng không gây damage.
        if (tickCount % 90 == 0 && findClosestFire(level) == null) {
            LivingEntity target = getTarget();
            if (target != null && target.isAlive() && distanceToSqr(target) > 4.0
                    && distanceToSqr(target) < 64.0 && onGround()) {
                Vec3 delta = target.position().subtract(position()).normalize();
                setDeltaMovement(getDeltaMovement().add(delta.x * 0.65, 0.4, delta.z * 0.65));
                needsSync = true;
            }
        }
    }

    /** Returns the closest dangerous fire/lava block, or null if none is nearby. */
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
                            || state.is(Blocks.SOUL_CAMPFIRE) || state.is(Blocks.MAGMA_BLOCK))) {
                        continue;
                    }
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

        // Khi bản thân đang cháy mà không có nguồn lửa gần đó, vẫn bỏ chạy khỏi
        // mục tiêu hiện tại để không tiếp tục lao vào vùng nguy hiểm.
        Vec3 away;
        if (fire != null) {
            away = position().subtract(Vec3.atCenterOf(fire));
        } else if (getTarget() != null) {
            away = position().subtract(getTarget().position());
        } else {
            away = new Vec3(random.nextDouble() - 0.5, 0, random.nextDouble() - 0.5);
        }
        away = new Vec3(away.x, 0, away.z);
        if (away.lengthSqr() < 0.01) {
            away = new Vec3(random.nextDouble() - 0.5, 0, random.nextDouble() - 0.5);
        }
        away = away.normalize().scale(11.0);
        setTarget(null);
        getNavigation().moveTo(getX() + away.x, getY(), getZ() + away.z, 1.5);
        return true;
    }

    @Override
    public void die(DamageSource source) {
        if (!(level() instanceof ServerLevel level)) {
            super.die(source);
            return;
        }

        List<Villager> victims = level.getEntitiesOfClass(Villager.class,
                getBoundingBox().inflate(POSSESSION_RADIUS),
                villager -> villager.isAlive() && !(villager instanceof VillagerCorpseEntity));
        int possessed = 0;
        for (Villager villager : victims) {
            QuyNhapTrangEntity newHost = ModEntities.QUY_NHAP_TRANG.spawn(level,
                    villager.blockPosition(), EntitySpawnReason.EVENT);
            if (newHost != null) {
                newHost.setHealth(newHost.getMaxHealth());
                newHost.setPersistenceRequired();
                villager.discard(); // Không kích hoạt sự kiện 'dân làng chết cạnh mèo'.
                possessed++;
                level.sendParticles(ParticleTypes.SOUL, newHost.getX(), newHost.getY() + 1.0,
                        newHost.getZ(), 22, 0.45, 0.65, 0.45, 0.05);
            }
        }
        if (possessed > 0) {
            super.die(source); // Vật chủ cũ chết, linh hồn đã chuyển sang các vật chủ mới.
        } else {
            // Không có vật chủ mới: quỷ sống dậy, không thể tiêu diệt bằng sát thương thường.
            setHealth(getMaxHealth());
            level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.0,
                    getZ(), 16, 0.45, 0.6, 0.45, 0.03);
        }
    }

    /** Chỉ được gọi từ tương tác Bùa Tách Hồn trên server. Không gây lây nhập tràng. */
    public void banish(ServerLevel level) {
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.9,
                getZ(), 45, 0.6, 0.8, 0.6, 0.05);
        discard();
    }
}
