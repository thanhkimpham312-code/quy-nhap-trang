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

        // Every ordinary villager death creates a body, day or night.
        // Ignore our own corpse subclass to avoid recursively creating more corpses.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof Villager villager)
                    || entity instanceof VillagerCorpseEntity
                    || !(entity.level() instanceof ServerLevel level)) {
                return;
            }
            VillagerCorpseEntity corpse = ModEntities.VILLAGER_CORPSE.spawn(
                    level, villager.blockPosition(), EntitySpawnReason.EVENT);
            if (corpse != null) {
                corpse.setPos(villager.getX(), villager.getY(), villager.getZ());
                corpse.setYRot(villager.getYRot());
                corpse.setVillagerData(villager.getVillagerData());
                corpse.setNoAi(true);
                corpse.setInvulnerable(true);
                corpse.setPersistenceRequired();
                level.sendParticles(ParticleTypes.SMOKE, corpse.getX(),
                        corpse.getY() + 0.35, corpse.getZ(),
                        8, 0.35, 0.18, 0.35, 0.02);
            }
        });

        // Bùa Tách Hồn remains the only way to permanently banish the ghost.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!(entity instanceof QuyNhapTrangEntity monster)
                    || !player.getItemInHand(hand).is(ModItems.BUA_TACH_HON)
                    || player.isSpectator()) return InteractionResult.PASS;
            if (world instanceof ServerLevel serverLevel) {
                monster.banish(serverLevel);
                if (!player.getAbilities().instabuild) {
                    player.getItemInHand(hand).shrink(1);
                }
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.translatable(
                            "message.quynhaptrang.banished"));
                }
            }
            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_WORLD_TICK.register(level -> {
            if (level.getGameTime() % 20L != 0L) return;
            for (ServerPlayer player : level.players()) {
                if (!hasTalisman(player.getInventory())) continue;
                if (!level.getEntitiesOfClass(QuyNhapTrangEntity.class,
                        player.getBoundingBox().inflate(12.0)).isEmpty()) {
                    player.addEffect(new MobEffectInstance(
                            MobEffects.RESISTANCE, 45, 1, true, false));
                }
            }
        });
        LOGGER.info("Quy Nhap Trang 0.3.0 - Linh Mieu and villager corpses loaded");
    }

    private static boolean hasTalisman(Inventory inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModItems.BUA_TRAN_THI)) return true;
        }
        return false;
    }
}
