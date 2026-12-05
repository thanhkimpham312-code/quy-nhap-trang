package vn.truyendangian.quynhaptrang;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;

/**
 * Permanent inert villager body. Rendered horizontally by VillagerCorpseRenderer.
 * A nearby Linh Mieu must jump over this body before it becomes the ghost.
 */
public final class VillagerCorpseEntity extends Villager {
    public VillagerCorpseEntity(EntityType<? extends Villager> type, Level level) {
        super(type, level);
        setNoAi(true);
        setInvulnerable(true);
        setSilent(true);
        setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        // A corpse does not move, work, sleep or look for targets.
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
