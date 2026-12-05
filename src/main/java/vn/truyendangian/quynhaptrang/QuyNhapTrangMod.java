package vn.truyendangian.quynhaptrang;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class QuyNhapTrangMod implements ModInitializer {
    public static final String MOD_ID = "quynhaptrang";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModEntities.register();
        ModItems.register();

        // Cơ chế lấy cảm hứng từ truyện dân gian: mèo đen ở gần thi thể.
        // Sự kiện là DÂN LÀNG chết trong đêm, không phải mọi mob.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(entity instanceof Villager villager) || !(entity.level() instanceof ServerLevel level)) {
                return;
            }
            long timeOfDay = level.getDayTime() % 24000L;
            if (timeOfDay < 13000L || timeOfDay > 23000L) {
                return;
            }
            if (level.getEntitiesOfClass(Cat.class, villager.getBoundingBox().inflate(4.0), cat -> cat.isAlive() && cat.getVariant().unwrapKey()
                    .map(key -> {
                        String name = key.identifier().getPath();
                        return name.equals("black") || name.equals("all_black");
                    }).orElse(false)).isEmpty()) {
                return;
            }

            QuyNhapTrangEntity monster = ModEntities.QUY_NHAP_TRANG.spawn(level, villager.blockPosition(), EntitySpawnReason.EVENT);
            if (monster != null) {
                monster.setPersistenceRequired();
                monster.setHealth(monster.getMaxHealth());
                level.sendParticles(ParticleTypes.SOUL, monster.getX(), monster.getY() + 1.0,
                        monster.getZ(), 45, 0.7, 0.8, 0.7, 0.08);
                for (ServerPlayer player : level.players()) {
                    if (player.distanceToSqr(monster) < 40.0 * 40.0) {
                        player.sendSystemMessage(Component.translatable("message.quynhaptrang.awakened"));
                    }
                }
            }
        });

        // Bùa Tách Hồn là cách DUY NHẤT xóa quỷ vĩnh viễn. Người chơi phải
        // cầm bùa rồi nhấp chuột phải trực tiếp lên quỷ (main hand hoặc offhand).
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!(entity instanceof QuyNhapTrangEntity monster)
                    || !player.getItemInHand(hand).is(ModItems.BUA_TACH_HON)
                    || player.isSpectator()) {
                return InteractionResult.PASS;
            }
            if (world instanceof ServerLevel serverLevel) {
                monster.banish(serverLevel);
                if (!player.getAbilities().instabuild) {
                    player.getItemInHand(hand).shrink(1);
                }
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.translatable("message.quynhaptrang.banished"));
                }
            }
            return InteractionResult.SUCCESS;
        });

        // Mang bùa trong hành trang giúp người chơi chống đỡ khi quỷ ở gần.
        ServerTickEvents.END_WORLD_TICK.register(level -> {
            if (level.getGameTime() % 20L != 0L) return;
            for (ServerPlayer player : level.players()) {
                if (!hasTalisman(player.getInventory())) continue;
                if (!level.getEntitiesOfClass(QuyNhapTrangEntity.class,
                        player.getBoundingBox().inflate(12.0)).isEmpty()) {
                    player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 45, 1, true, false));
                }
            }
        });

        LOGGER.info("Quy Nhap Trang 0.2.0 initialized");
    }

    private static boolean hasTalisman(Inventory inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModItems.BUA_TRAN_THI)) return true;
        }
        return false;
    }
}
