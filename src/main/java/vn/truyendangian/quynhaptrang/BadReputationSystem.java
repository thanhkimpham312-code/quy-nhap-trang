package vn.truyendangian.quynhaptrang;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.animal.iron_golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;

/** Apply actual gossip-based trade penalties and Iron Golem hostility, not Bad Omen. */
public final class BadReputationSystem {
    private static final double RADIUS = 48.0;

    public static void punish(ServerLevel server, ServerPlayer attacker) {
        for (Villager villager : server.getEntitiesOfClass(Villager.class,
                attacker.getBoundingBox().inflate(RADIUS),
                v -> v.isAlive() && !(v instanceof VillagerCorpseEntity)
                        && !(v instanceof QuyNhapTrangEntity)
                        && v.distanceToSqr(attacker) <= RADIUS * RADIUS)) {
            villager.getGossips().add(attacker.getUUID(), GossipType.MAJOR_NEGATIVE, 100);
            villager.getGossips().add(attacker.getUUID(), GossipType.MINOR_NEGATIVE, 100);
        }

        for (IronGolem golem : server.getEntitiesOfClass(IronGolem.class,
                attacker.getBoundingBox().inflate(RADIUS),
                iron -> iron.isAlive() && iron.distanceToSqr(attacker) <= RADIUS * RADIUS)) {
            golem.setTarget(attacker);
            golem.setLastHurtByMob(attacker);
        }
    }
    private BadReputationSystem() {}
}
