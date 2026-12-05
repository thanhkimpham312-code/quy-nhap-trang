package vn.truyendangian.quynhaptrang;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.npc.villager.Villager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class QuyNhapTrangMod implements ModInitializer {
    public static final String MOD_ID = "quynhaptrang";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModEntities.register();
        ModItems.register();

        // When an ordinary villager dies, a corpse remains for Linh Mieu to leap over.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof Villager villager)
                    || entity instanceof VillagerCorpseEntity
                    || entity instanceof QuyNhapTrangEntity
                    || !(entity.level() instanceof ServerLevel server)) return;

            VillagerCorpseEntity corpse = ModEntities.VILLAGER_CORPSE.spawn(
                    server, villager.blockPosition(), EntitySpawnReason.EVENT);
            if (corpse != null) {
                corpse.setPos(villager.getX(), villager.getY(), villager.getZ());
                corpse.setYRot(villager.getYRot());
                corpse.setVillagerData(villager.getVillagerData());
                corpse.setNoAi(true);
                corpse.setInvulnerable(true);
                corpse.setPersistenceRequired();
                server.sendParticles(ParticleTypes.SMOKE, corpse.getX(),
                        corpse.getY() + .35, corpse.getZ(),
                        8, .35, .18, .35, .02);
            }
        });

        // Only Bua Tach Hon completely banishes the ghost without transferring it.
        // Bua Tran Yeu banishes a spirit cat on right-click.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player.isSpectator()) return InteractionResult.PASS;
            boolean ghost = entity instanceof QuyNhapTrangEntity
                    && player.getItemInHand(hand).is(ModItems.BUA_TACH_HON);
            boolean cat = entity instanceof LinhMieuEntity
                    && player.getItemInHand(hand).is(ModItems.BUA_TRAN_YEU);
            if (!ghost && !cat) return InteractionResult.PASS;

            if (world instanceof ServerLevel server) {
                if (ghost) {
                    QuyNhapTrangEntity possessed = (QuyNhapTrangEntity) entity;
                    if (possessed.isBanishing()) return InteractionResult.SUCCESS;
                    possessed.banish(server);
                }
                if (cat) {
                    LinhMieuEntity spiritCat = (LinhMieuEntity) entity;
                    if (spiritCat.isReleasing()) return InteractionResult.SUCCESS;
                    spiritCat.releaseSoul(server);
                }
                if (!player.getAbilities().instabuild) player.getItemInHand(hand).shrink(1);
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.translatable(
                            ghost ? "message.quynhaptrang.banished"
                                    : "message.quynhaptrang.cat_banished"));
                }
            }
            return InteractionResult.SUCCESS;
        });

        LOGGER.info("Quy Nhap Trang v0.5.0 initialized");
    }
}
