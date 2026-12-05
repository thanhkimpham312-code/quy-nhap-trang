package vn.truyendangian.quynhaptrang;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;

public final class ModEntities {
    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(
            String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(
                Registries.ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static final EntityType<QuyNhapTrangEntity> QUY_NHAP_TRANG = register(
            "quy_nhap_trang",
            EntityType.Builder.<QuyNhapTrangEntity>of(QuyNhapTrangEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8));

    public static final EntityType<LinhMieuEntity> LINH_MIEU = register(
            "linh_mieu",
            EntityType.Builder.<LinhMieuEntity>of(LinhMieuEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 0.7F).clientTrackingRange(8));

    public static final EntityType<VillagerCorpseEntity> VILLAGER_CORPSE = register(
            "villager_corpse",
            EntityType.Builder.<VillagerCorpseEntity>of(VillagerCorpseEntity::new, MobCategory.MISC)
                    .sized(0.6F, 0.35F).clientTrackingRange(8));

    public static void register() {
        FabricDefaultAttributeRegistry.register(QUY_NHAP_TRANG,
                Zombie.createAttributes()
                        .add(Attributes.MAX_HEALTH, 4.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.31)
                        .add(Attributes.ATTACK_DAMAGE, 0.0));

        FabricDefaultAttributeRegistry.register(LINH_MIEU,
                Cat.createCatAttributes()
                        .add(Attributes.MOVEMENT_SPEED, 0.36));

        FabricDefaultAttributeRegistry.register(VILLAGER_CORPSE,
                Villager.createAttributes());
    }

    private ModEntities() {}
}
